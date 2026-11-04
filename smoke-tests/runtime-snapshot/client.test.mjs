import assert from 'node:assert/strict';
import {test} from 'node:test';
import net from 'node:net';
import {mkdtempSync, mkdirSync, writeFileSync, rmSync} from 'node:fs';
import {tmpdir} from 'node:os';
import path from 'node:path';
import {deflateSync, inflateSync} from 'node:zlib';
import {connectPlayer} from './client.mjs';

const vi = n => { const bytes=[]; do { let b=n&127; n>>>=7; if(n)b|=128; bytes.push(b); } while(n); return Buffer.from(bytes); };
const string = s => Buffer.concat([vi(Buffer.byteLength(s)),Buffer.from(s)]);
function readVi(data, offset=0) {
  let value=0;
  for(let i=0;i<5;i++) {
    if(offset+i>=data.length)return null;
    value|=(data[offset+i]&127)<<(i*7);
    if(!(data[offset+i]&128))return {value,end:offset+i+1};
  }
  throw Error('Invalid varint');
}

for(const mode of ['legacy', 'login-options', 'explicit-options']) {
  test(`client negotiates ${mode} compression without framing its acknowledgement early`, {timeout:15000}, async t => {
    const repo=mkdtempSync(path.join(tmpdir(),'tessera-protocol-'));
    t.after(()=>{
      assert.equal(path.dirname(repo),path.resolve(tmpdir()));
      rmSync(repo,{recursive:true});
    });
    const protocols=path.join(repo,'folia-server/src/minecraft/java/net/minecraft/network/protocol');
    for(const directory of ['login','configuration','game'])mkdirSync(path.join(protocols,directory),{recursive:true});
    const declarations=(direction,names)=>names.map(n=>`.addPacket(TestPacketTypes.${direction}_${n}, codec)`).join('\n');
    writeFileSync(path.join(protocols,'login/LoginProtocols.java'),
      declarations('CLIENTBOUND',['LOGIN_FINISHED', mode==='legacy'?'LOGIN_COMPRESSION':'SETUP_COMPRESSION', ...(mode==='legacy'?[]:['APPLY_OPTIONS'])])+'\n'+
      declarations('SERVERBOUND',['HELLO','LOGIN_ACKNOWLEDGED','OPTIONS_APPLIED']));
    writeFileSync(path.join(protocols,'configuration/ConfigurationProtocols.java'),
      declarations('CLIENTBOUND',['FINISH_CONFIGURATION'])+'\n'+declarations('SERVERBOUND',['FINISH_CONFIGURATION']));
    writeFileSync(path.join(protocols,'game/GameProtocols.java'),declarations('SERVERBOUND',['CHAT_COMMAND']));
    writeFileSync(path.join(protocols,'game/ServerboundAcceptTeleportationPacket.java'),'double x, double y, double z');
    const sockets=new Set();
    let connectionCount=0;
    let doneResolve,doneReject;
    const done=new Promise((resolve,reject)=>{doneResolve=resolve;doneReject=reject;});
    const server=net.createServer(socket=>{
      sockets.add(socket);socket.on('close',()=>sockets.delete(socket));socket.on('error',doneReject);
      const probe=connectionCount++===0;
      let buffer=Buffer.alloc(0),received=0,compressed=false,phase='login';
      const send=(id,data=Buffer.alloc(0))=>{
        let body=Buffer.concat([vi(id),data]);
        if(compressed)body=Buffer.concat([vi(body.length),deflateSync(body)]);
        socket.write(Buffer.concat([vi(body.length),body]));
      };
      socket.on('data',part=>{
        try {
          buffer=Buffer.concat([buffer,part]);
          while(true) {
            const length=readVi(buffer);
            if(!length||buffer.length<length.end+length.value)break;
            let packet=buffer.subarray(length.end,length.end+length.value);
            buffer=buffer.subarray(length.end+length.value);
            if(compressed) {
              const original=readVi(packet);
              assert.ok(original.value>0,'threshold=1 requires compressed client packets');
              packet=inflateSync(packet.subarray(original.end));
              assert.equal(packet.length,original.value);
            }
            const id=readVi(packet);
            if(probe) {
              if(++received===2)send(0,string(JSON.stringify({version:{protocol:1073742169}})));
              continue;
            }
            if(++received===1)continue; // handshake
            if(received===2) {
              assert.equal(id.value,0); // hello
              send(1,vi(1)); // threshold only
              if(mode==='explicit-options')send(2,Buffer.from([2]));
              else {
                if(mode==='legacy')compressed=true;
                send(0,Buffer.from([mode==='login-options'?2:0]));
              }
            } else if(phase==='login'&&mode==='explicit-options'&&received===3) {
              assert.equal(id.value,2);
              assert.equal(packet.length,1,'options acknowledgement must use the old framing');
              compressed=true;
              send(0,Buffer.from([0]));
            } else if(phase==='login') {
              assert.equal(id.value,1);
              assert.equal(packet.length,1);
              compressed=true;phase='configuration';send(0);
            } else if(phase==='configuration') {
              assert.equal(id.value,0);phase='play';
            } else {
              assert.equal(id.value,0);
              const size=readVi(packet,id.end);
              assert.equal(packet.subarray(size.end).toString(),'say '+ 'x'.repeat(100));
              socket.end();doneResolve();
            }
          }
        } catch(error) {doneReject(error);socket.destroy();}
      });
    });
    await new Promise(resolve=>server.listen(0,'127.0.0.1',resolve));
    t.after(async()=>{for(const socket of sockets)socket.destroy();await new Promise(resolve=>server.close(resolve));});
    await Promise.all([
      connectPlayer(repo,server.address().port,'ProtocolProbe',()=>{}, {onPlay:client=>client.command('say '+'x'.repeat(100))}),
      done
    ]);
  });
}
