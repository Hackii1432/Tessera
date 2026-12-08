import {spawn} from 'node:child_process';
import {createHash} from 'node:crypto';
import {copyFileSync,existsSync,mkdirSync,readFileSync,writeFileSync} from 'node:fs';
import net from 'node:net';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {connectPlayer} from '../runtime-snapshot/client.mjs';
import {copyBootstrapCache} from '../runtime-snapshot/bootstrap-cache.mjs';

const repo=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'../..');
const [java,inputJar,version='26.4-snapshot-10']=process.argv.slice(2);
const formats=new Map([
 ['26.4-snapshot-10',128],['26.4-pre-1',[128,1]],['26.4-pre-2',[128,2]],['26.4-pre-3',[128,2]],
 ['26.4-rc-1',[129,0]],['26.4-rc-2',[129,0]],['26.4',[129,0]]
]);
if(!java||!inputJar||!formats.has(version)){
 throw Error(`Usage: node run.mjs <java25> <server.jar> [${[...formats.keys()].join('|')}]`);
}
const hasReleaseCandidateChanges=version.startsWith('26.4-rc-')||version==='26.4';
const hasPreReleaseThreeChanges=version==='26.4-pre-3'||hasReleaseCandidateChanges;
const hasPreReleaseChanges=version.startsWith('26.4-pre-')||hasReleaseCandidateChanges;
if(/-(?:javaagent|agentlib|agentpath)\b/i.test([process.env.JAVA_TOOL_OPTIONS,process.env.JDK_JAVA_OPTIONS,process.env._JAVA_OPTIONS].join(' ')))throw Error('Native acceptance must not load diagnostic agents');
const jar=path.resolve(inputJar),sha256=createHash('sha256').update(readFileSync(jar)).digest('hex');
const work=path.join(repo,'build','snapshot-ten-'+Date.now());
mkdirSync(path.join(work,'plugins'),{recursive:true});mkdirSync(path.join(work,'config'));
writeFileSync(path.join(work,'.tessera-disposable-fixture'),'Isolated Snapshot 9/10 regression fixture.\n');
writeFileSync(path.join(work,'eula.txt'),'eula=true\n');
const listener=net.createServer();await new Promise((resolve,reject)=>{listener.once('error',reject);listener.listen(0,'127.0.0.1',resolve);});
const port=listener.address().port;await new Promise(resolve=>listener.close(resolve));
const flat=JSON.stringify({biome:'minecraft:plains',lakes:false,features:false,structure_overrides:[],layers:[{block:'minecraft:bedrock',height:1},{block:'minecraft:dirt',height:2},{block:'minecraft:grass_block',height:1}]});
writeFileSync(path.join(work,'server.properties'),`server-ip=127.0.0.1\nserver-port=${port}\nonline-mode=false\nwhite-list=false\nenforce-whitelist=false\nenforce-secure-profile=false\ngamemode=creative\nnetwork-compression-threshold=-1\nview-distance=2\nsimulation-distance=2\nspawn-protection=0\nlevel-type=minecraft:flat\ngenerator-settings=${flat}\nallow-flight=true\n`);
writeFileSync(path.join(work,'config/paper-global.yml'),'_version: 31\nthreaded-regions:\n  threads: 4\n');
const pack=path.join(work,'world/datapacks/tessera_snapshot_10');mkdirSync(path.join(pack,'data/tessera_smoke/dispense_behavior'),{recursive:true});
const packFormat=formats.get(version);
writeFileSync(path.join(pack,'pack.mcmeta'),JSON.stringify({pack:{description:'26.4 native dispenser regression',min_format:packFormat,max_format:packFormat}}));
writeFileSync(path.join(pack,'data/tessera_smoke/dispense_behavior/fallback.json'),JSON.stringify([{type:'minecraft:fill_bucket'},{type:'minecraft:drop_item'}]));
if(hasReleaseCandidateChanges) {
 writeFileSync(path.join(pack,'data/tessera_smoke/dispense_behavior/arrow.json'),JSON.stringify([
  {type:'minecraft:shoot_projectile',offset:[0,0,0],scale:0.7,uncertainty:0,power:1.25}
 ]));
}
copyFileSync(path.join(repo,'test-plugin/build/libs/tessera-runtime-world-smoke.jar'),path.join(work,'plugins/smoke.jar'));
const bootstrap=copyBootstrapCache(repo,work);
const child=spawn(java,['-XX:ActiveProcessorCount=4','-Xms512M','-Xmx3G','-jar',jar,'--nogui'],{cwd:work,windowsHide:true,env:{...process.env,TESSERA_SMOKE_MODE:'snapshot-ten',TESSERA_SMOKE_MC_VERSION:version},stdio:['pipe','pipe','pipe']});
let log='',started=false,clientFailure=null,timedOut=false;const observations=[];
function output(chunk){
 log+=chunk.toString();process.stdout.write(chunk);
 if(!started&&log.includes('SNAPSHOT_TEN_READY_CLIENTS')&&log.includes('For help, type "help"')){
  started=true;connectPlayer(repo,port,'SnapshotTen',event=>{if(!log.includes('SNAPSHOT_TEN_PASS'))observations.push(event);}).catch(error=>{clientFailure=String(error);child.stdin.write('stop\n');});
 }
}
child.stdout.on('data',output);child.stderr.on('data',output);
const timeout=setTimeout(()=>{timedOut=true;child.stdin.write('stop\n');},240000);
const kill=setTimeout(()=>{if(child.exitCode===null)child.kill();},285000);
const code=await new Promise((resolve,reject)=>{child.once('exit',resolve);child.once('error',reject);});clearTimeout(timeout);clearTimeout(kill);
writeFileSync(path.join(work,'server-run.log'),log);
const checkPath=path.join(work,'snapshot-ten-checks.txt'),checks=existsSync(checkPath)?readFileSync(checkPath,'utf8'):'';
const expected=['metadata:','migration:','datapack:','fallback:','cancel:','replacement-amount:','replacement-chain:','dropper:','dropper-inventory:','bucket:','lava-bucket:','boat-data:','boat-entity-data:','minecart-entity-data:','ownership:','equipment-retirement:','retirement:','dragon-fireball:','particles:','snowball-unblocked:','snowball-block-result:','snowball-shield:'];
if(hasPreReleaseChanges)expected.push('invalid-projectile-fallback:','stackable-placement:','interaction-cooldown:','snowball-melee-shield:');
if(version==='26.4-pre-2'||hasPreReleaseThreeChanges)expected.push('wall-side-shape:','fireball-height:','sulfur-cube-shears:');
if(hasPreReleaseThreeChanges)expected.push('dispenser-hoe-face:','vehicle-container-drops:','wither-ice-ball:','ice-ball-thorns:','cushion-cooldown:');
if(hasReleaseCandidateChanges)expected.push('datapack-projectile:');
const startupRejected=hasPreReleaseChanges?log.includes("Rejecting command 'say EARLY_CONSOLE_PROBE', server has not started")
 && !log.includes('[Server] EARLY_CONSOLE_PROBE'):null;
const passed=code===0&&!timedOut&&!clientFailure&&log.includes('SNAPSHOT_TEN_PASS')&&expected.every(prefix=>checks.includes(prefix))
 && (!hasPreReleaseChanges||startupRejected)
 &&observations.filter(e=>e.type==='login').length===1&&!observations.some(e=>e.type==='kicked')
 &&!/SNAPSHOT_TEN_FAIL|has not responded in|failed to tick:|Thread failed main thread check/.test(log)
 &&createHash('sha256').update(readFileSync(jar)).digest('hex')===sha256;
const result={passed,jar,sha256,bootstrap,version,work,port,code,timedOut,clientFailure,checks,startupRejected,observations};
writeFileSync(path.join(work,'result.json'),JSON.stringify(result,null,2));console.log('SNAPSHOT_TEN_RESULT',passed,path.join(work,'result.json'));
if(!passed)throw Error('Native Snapshot 9/10 acceptance failed: '+work);
