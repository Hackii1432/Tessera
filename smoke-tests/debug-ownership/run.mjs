import {spawn} from 'node:child_process';
import {createHash} from 'node:crypto';
import {copyFileSync, existsSync, mkdirSync, readFileSync, writeFileSync} from 'node:fs';
import net from 'node:net';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {connectPlayer} from '../runtime-snapshot/client.mjs';

const repo=path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../..');
const [java,input]=process.argv.slice(2);
if (!java || !input) throw Error('Usage: node run.mjs <java25> <server.jar>');
const jar=path.resolve(input), sha256=createHash('sha256').update(readFileSync(jar)).digest('hex');
const work=path.join(repo,'build', 'native-debug-'+Date.now());
mkdirSync(path.join(work,'plugins'),{recursive:true}); mkdirSync(path.join(work,'config'));
writeFileSync(path.join(work,'.tessera-disposable-fixture'),'Own isolated native debug fixture; not production data.\n');
writeFileSync(path.join(work,'eula.txt'),'eula=true\n');
const reservation=net.createServer(); await new Promise(resolve=>reservation.listen(0,'127.0.0.1',resolve));
const port=reservation.address().port; await new Promise(resolve=>reservation.close(resolve));
const flat=JSON.stringify({biome:'minecraft:plains',lakes:false,features:false,structure_overrides:[],
 layers:[{block:'minecraft:bedrock',height:1},{block:'minecraft:dirt',height:2},{block:'minecraft:grass_block',height:1}]});
writeFileSync(path.join(work,'server.properties'), 'server-ip=127.0.0.1\nserver-port='+port+'\nonline-mode=false\nenforce-secure-profile=false\nwhite-list=false\ngamemode=survival\nnetwork-compression-threshold=-1\nview-distance=2\nsimulation-distance=2\nspawn-protection=0\nlevel-type=minecraft:flat\ngenerator-settings='+flat+'\nallow-flight=true\n');
writeFileSync(path.join(work,'config/paper-global.yml'),'_version: 31\nthreaded-regions:\n  threads: 4\n');
writeFileSync(path.join(work,'config/paper-world-defaults.yml'),'_version: 31\nchunks:\n  delay-chunk-unloads-by: 0s\n');
function offlineUUID(name) {
 const b=createHash('md5').update('OfflinePlayer:'+name).digest(); b[6]=(b[6]&15)|48; b[8]=(b[8]&63)|128;
 const h=b.toString('hex'); return [h.slice(0,8),h.slice(8,12),h.slice(12,16),h.slice(16,20),h.slice(20)].join('-');
}
writeFileSync(path.join(work,'ops.json'),JSON.stringify(['DebugAlpha','DebugBeta'].map(name=>({name,uuid:offlineUUID(name),level:4,bypassesPlayerLimit:false}))));
copyFileSync(path.join(repo,'test-plugin/build/libs/tessera-runtime-world-smoke.jar'),path.join(work,'plugins/smoke.jar'));
const vanilla=path.join(repo,'folia-server/.gradle/caches/paperweight/taskCache/downloadServerJar.jar');
if (existsSync(vanilla) && createHash('sha256').update(readFileSync(vanilla)).digest('hex')==='d052f14d7a173734fba553711e5b570162e2f2a313267ee31a21b975a679be64') {
 mkdirSync(path.join(work,'cache')); copyFileSync(vanilla,path.join(work,'cache/mojang_26.3.jar'));
}
console.log('DEBUG_FIXTURE',work,'PORT',port,'SHA256',sha256);
const child=spawn(java,['-XX:ActiveProcessorCount=4','-Xms512M','-Xmx3G','-jar',jar,'--nogui'],
 {cwd:work,windowsHide:true,env:{...process.env,TESSERA_SMOKE_MODE:'debug-ownership'},stdio:['pipe','pipe','pipe']});
let log='',started=false,phase='startup',timedOut=false,clientFailure=null,ids=null;
const clients=new Map(), observations=[], debugPackets=new Map(), intervals=[];
function output(chunk) {
 log+=chunk.toString(); process.stdout.write(chunk);
 const matches=[...log.matchAll(/DEBUG_PHASE (\w+)/g)]; if (matches.length) phase=matches.at(-1)[1];
 const registry=log.match(/DEBUG_SUBSCRIPTION_IDS (\[[^\r\n]+\])/); if (registry) ids=JSON.parse(registry[1]);
 if (!started && ids && log.includes('DEBUG_READY_CLIENTS') && log.includes('For help, type "help"')) {
  started=true;
  Promise.all(['DebugAlpha','DebugBeta','DebugGuest'].map(name=>connectPlayer(repo,port,name,event=>{
   if (log.includes('DEBUG_PASS')) return;
   if (event.type!=='debug') { observations.push({...event,phase}); return; }
   // Count every received packet without committing tens of thousands of
   // identical metadata rows. All packet/permission/phase assertions below
   // use these exact, non-sampled per-client totals.
   const key=JSON.stringify([event.username,phase,event.kind]);
   const counts=debugPackets.get(key)??{type:'debug',username:event.username,phase,kind:event.kind,count:0,totalBytes:0,minBytes:event.bytes,maxBytes:0};
   counts.count++; counts.totalBytes+=event.bytes; counts.minBytes=Math.min(counts.minBytes,event.bytes); counts.maxBytes=Math.max(counts.maxBytes,event.bytes);
   debugPackets.set(key,counts);
  },{observeDebug:true,observeKeepAlive:true,onPlay:control=>{
   clients.set(name,control); control.debugSubscriptions(ids);
   let n=0;
   const timer=setInterval(()=>{
    if (!['startup','parallel','freeze'].includes(phase)) return;
    control.debugSubscriptions(phase==='parallel' && n++%5===0?[]:ids);
   },140);
   intervals.push(timer);
  }}))).catch(error=>{clientFailure=String(error);child.stdin.write('stop\n');});
 }
 if (log.includes('DEBUG_DISCONNECT_BETA') && clients.has('DebugBeta')) {
  clients.get('DebugBeta').disconnect(); clients.delete('DebugBeta');
 }
}
child.stdout.on('data',output); child.stderr.on('data',output);
const timer=setTimeout(()=>{timedOut=true;child.stdin.write('stop\n');},300000);
const killer=setTimeout(()=>{if(child.exitCode===null)child.kill();},340000);
const code=await new Promise((resolve,reject)=>{child.once('exit',resolve);child.once('error',reject);});
clearTimeout(timer); clearTimeout(killer); intervals.forEach(clearInterval);
const checks=existsSync(path.join(work,'debug-checks.txt'))?readFileSync(path.join(work,'debug-checks.txt'),'utf8'):'';
const joins=observations.filter(e=>e.type==='login').length, kicks=observations.filter(e=>e.type==='kicked').length;
const ends=observations.filter(e=>e.type==='end');
const debug=[...debugPackets.values()];
const required=['two native independent regions','real native source getters polled in both regions','non-OP debug subscriptions rejected',
 'foreign cached source getters never evaluated','debug sources continue during tick freeze','global snapshot drops cancelled subscriptions',
 'global snapshot republishes subscriptions','OP revocation removes effective subscriptions','native region merge','native region separation after merge',
 'debug state is rebuilt after region lifecycle change','dimension and region changes never evaluate old foreign sources',
 'removed cached entities are retired without evaluating getter','normal client disconnect observed','disconnected native player removed',
 'no stale subscriber or login after disconnect and cancellation','remaining clients stay connected'];
const packetChecks={
 alpha:debug.some(e=>e.username==='DebugAlpha'),beta:debug.some(e=>e.username==='DebugBeta'),
 guestDenied:!debug.some(e=>e.username==='DebugGuest'),
 frozen:debug.some(e=>e.phase==='freeze'),dimension:debug.some(e=>e.phase==='dimension'),returned:debug.some(e=>e.phase==='returned'),
 chunks:debug.some(e=>e.kind==='DEBUG_CHUNK_VALUE'),entities:debug.some(e=>e.kind==='DEBUG_ENTITY_VALUE'),
 blocks:debug.some(e=>e.kind==='DEBUG_BLOCK_VALUE'),samples:debug.some(e=>e.kind==='DEBUG_SAMPLE'),
 events:debug.some(e=>e.kind==='DEBUG_EVENT')
};
const passed=code===0&&!timedOut&&clientFailure===null&&log.includes('DEBUG_PASS')&&joins===3&&kicks===0
 &&ends.length===1&&ends[0].username==='DebugBeta'&&required.every(x=>checks.includes(x))&&Object.values(packetChecks).every(Boolean)
 &&!/DEBUG_FAIL|Thread failed main thread check|Entity threw exception|failed to tick:|ConcurrentModificationException|UnsupportedOperationException|Failed to snapshot native debug value/.test(log);
writeFileSync(path.join(work,'runner.log'),log);
writeFileSync(path.join(work,'result.json'),JSON.stringify({jar,sha256,work,port,code,passed,timedOut,clientFailure,joins,kicks,ends,packetChecks,checks,debugPacketCounts:debug,observations},null,2));
console.log('DEBUG_RESULT',passed,path.join(work,'result.json'));
if(!passed)process.exitCode=1;
