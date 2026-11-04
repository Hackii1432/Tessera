// Offline, loopback-only protocol clients. Packet IDs come from this checkout,
// not an external protocol library. These clients do not render the world.
import net from 'node:net';
import {deflateSync, inflateSync} from 'node:zlib';
import {readFileSync} from 'node:fs';
import path from 'node:path';

const vi = n => { const a = []; do { let b = n & 127; n >>>= 7; if (n) b |= 128; a.push(b); } while (n); return Buffer.from(a); };
const str = s => Buffer.concat([vi(Buffer.byteLength(s)), Buffer.from(s)]);
function readVi(buf, offset = 0) {
  let value = 0;
  for (let i = 0; i < 5; i++) {
    if (offset + i >= buf.length) return null;
    const b = buf[offset + i]; value |= (b & 127) << (7 * i);
    if (!(b & 128)) return {value, end: offset + i + 1};
  }
  throw Error('Oversized varint');
}
function packetMap(repo, protocol, direction) {
  const source = readFileSync(path.join(repo, 'folia-server/src/minecraft/java/net/minecraft/network/protocol', protocol), 'utf8');
  const names = [...source.matchAll(/\.(?:addPacket|withBundlePacket)\(\s*\w+PacketTypes\.((?:CLIENTBOUND|SERVERBOUND)_\w+)/g)]
    .map(m => m[1]).filter(n => n.startsWith(direction));
  return Object.fromEntries(names.map((n, i) => [n.replace(direction + '_', ''), i]));
}

export async function connectPlayer(repo, port, username, observe = () => {}, controls = {}) {
  const protocol = await new Promise((resolve, reject) => {
    const probe = net.connect({host: '127.0.0.1', port});
    let response = Buffer.alloc(0);
    probe.setTimeout(10000, () => probe.destroy(Error('Server status probe timed out')));
    probe.on('error', reject);
    probe.on('close', () => reject(Error('Server closed status probe before a complete response')));
    probe.once('connect', () => {
      const p = Buffer.alloc(2); p.writeUInt16BE(port);
      const handshake = Buffer.concat([vi(0), vi(-1), str('127.0.0.1'), p, vi(1)]);
      probe.write(Buffer.concat([vi(handshake.length), handshake, Buffer.from([1, 0])]));
    });
    probe.on('data', chunk => {
      response = Buffer.concat([response, chunk]);
      const size = readVi(response);
      if (!size || response.length < size.end + size.value) return;
      const id = readVi(response, size.end), len = readVi(response, id.end);
      const status = JSON.parse(response.subarray(len.end, len.end + len.value));
      observe({type: 'status', username, version: status.version});
      resolve(status.version.protocol);
      probe.end();
    });
  });
  const gameIn = packetMap(repo, 'game/GameProtocols.java', 'CLIENTBOUND');
  const gameOut = packetMap(repo, 'game/GameProtocols.java', 'SERVERBOUND');
  const configIn = packetMap(repo, 'configuration/ConfigurationProtocols.java', 'CLIENTBOUND');
  const configOut = packetMap(repo, 'configuration/ConfigurationProtocols.java', 'SERVERBOUND');
  const loginIn = packetMap(repo, 'login/LoginProtocols.java', 'CLIENTBOUND');
  const loginOut = packetMap(repo, 'login/LoginProtocols.java', 'SERVERBOUND');
  const socket = net.connect({host: '127.0.0.1', port});
  let buffered = Buffer.alloc(0), state = 'login', compressed = false, compressionThreshold = -1;
  let position = [0, 0, 0], rotation = [0, 0];
  const extendedAck = readFileSync(path.join(repo, 'folia-server/src/minecraft/java/net/minecraft/network/protocol/game/ServerboundAcceptTeleportationPacket.java'), 'utf8').includes('double x, double y, double z');
  const send = (id, data = Buffer.alloc(0)) => {
    if (process.env.SNAPSHOT_PROTOCOL_DEBUG) console.log('SEND', username, state, id, data.length);
    let body = Buffer.concat([vi(id), data]);
    if (compressed) body = body.length >= compressionThreshold
      ? Buffer.concat([vi(body.length), deflateSync(body)])
      : Buffer.concat([vi(0), body]);
    socket.write(Buffer.concat([vi(body.length), body]));
  };
  const handshake = (version, intent) => {
    const p = Buffer.alloc(2); p.writeUInt16BE(port);
    send(0, Buffer.concat([vi(version), str('127.0.0.1'), p, vi(intent)]));
  };
  return new Promise((resolve, reject) => {
    socket.once('connect', () => {
      handshake(protocol, 2);
      send(loginOut.HELLO, Buffer.concat([str(username), Buffer.alloc(16)]));
    });
    socket.on('error', reject);
    socket.on('close', () => {
      console.log('CLIENT_CLOSED', username);
      observe({type: 'end', username});
      if (state !== 'play') reject(Error('Client closed in ' + state));
    });
    socket.on('data', chunk => {
      try {
        buffered = Buffer.concat([buffered, chunk]);
        while (true) {
          const len = readVi(buffered);
          if (!len || buffered.length < len.end + len.value) break;
          let packet = buffered.subarray(len.end, len.end + len.value);
          buffered = buffered.subarray(len.end + len.value);
          if (compressed) { const size = readVi(packet); packet = size.value ? inflateSync(packet.subarray(size.end)) : packet.subarray(size.end); }
          const id = readVi(packet), data = packet.subarray(id.end);
          if (process.env.SNAPSHOT_PROTOCOL_DEBUG && state !== 'play') console.log('PACKET', username, state, id.value, data.length);
          if (state === 'login') {
            if (id.value === loginIn.LOGIN_COMPRESSION) {
              compressionThreshold = readVi(data).value;
              compressed = true;
            } else if (id.value === loginIn.SETUP_COMPRESSION) {
              // 26.4 configures the threshold now and enables framing only after an options acknowledgement.
              compressionThreshold = readVi(data).value;
            } else if (id.value === loginIn.APPLY_OPTIONS) {
              if (data[0] & 1) throw Error('Offline smoke client cannot negotiate online-mode encryption');
              send(loginOut.OPTIONS_APPLIED);
              if (data[0] & 2) {
                if (compressionThreshold < 0) throw Error('Compression enabled without a threshold');
                compressed = true;
              }
            } else if (id.value === loginIn.LOGIN_FINISHED) {
              observe({type: 'login', username});
              // This acknowledgement itself still uses the previous framing.
              send(loginOut.LOGIN_ACKNOWLEDGED);
              if (loginIn.APPLY_OPTIONS !== undefined && (data.at(-1) & 2)) {
                if (compressionThreshold < 0) throw Error('Login enabled compression without a threshold');
                compressed = true;
              }
              state = 'config';
            }
            else if (id.value === loginIn.LOGIN_DISCONNECT) throw Error('Login rejected: ' + data.toString());
          } else if (state === 'config') {
            if (id.value === configIn.SELECT_KNOWN_PACKS) {
              if (controls.shouldSelectKnownPacks?.() !== false) send(configOut.SELECT_KNOWN_PACKS, vi(0));
            }
            else if (id.value === configIn.FINISH_CONFIGURATION) {
              if (controls.shouldFinishConfiguration?.() === false) { observe({type: 'configuration_held', username}); continue; }
              send(configOut.FINISH_CONFIGURATION); state = 'play'; console.log('CLIENT_PLAY', username);
              controls.onPlay?.({disconnect: () => socket.end(), debugSubscriptions: ids => {
                if (gameOut.DEBUG_SUBSCRIPTION_REQUEST === undefined) throw Error('Debug subscription packet is unavailable');
                send(gameOut.DEBUG_SUBSCRIPTION_REQUEST, Buffer.concat([vi(ids.length), ...ids.map(vi)]));
              }, command: command => {
                if (gameOut.CHAT_COMMAND === undefined) throw Error('Unsigned command packet is unavailable');
                send(gameOut.CHAT_COMMAND, str(command));
              }}); resolve(username);
            }
            else if (id.value === configIn.KEEP_ALIVE) {
              if (controls.observeKeepAlive) observe({type: 'keepalive', username, state});
              if (controls.shouldAnswerKeepAlive?.(state) !== false) send(configOut.KEEP_ALIVE, data);
            }
            else if (id.value === configIn.PING) send(configOut.PONG, data);
            else if (id.value === configIn.DISCONNECT) {
              observe({type: 'kicked', username, state}); throw Error('Configuration disconnected');
            }
          } else if (state === 'play') {
            if (controls.observeDebug && [gameIn.DEBUG_BLOCK_VALUE, gameIn.DEBUG_CHUNK_VALUE, gameIn.DEBUG_ENTITY_VALUE, gameIn.DEBUG_EVENT, gameIn.DEBUG_SAMPLE].includes(id.value)) {
              observe({type: 'debug', username, kind: Object.keys(gameIn).find(key => gameIn[key] === id.value), bytes: data.length});
            }
            if (id.value === gameIn.KEEP_ALIVE) {
              if (controls.observeKeepAlive) observe({type: 'keepalive', username, state});
              if (controls.shouldAnswerKeepAlive?.(state) !== false) send(gameOut.KEEP_ALIVE, data);
            }
            else if (id.value === gameIn.PING) send(gameOut.PONG, data);
            else if (id.value === gameIn.CHUNK_BATCH_FINISHED) {
              const batch = Buffer.alloc(4); batch.writeFloatBE(32);
              send(gameOut.CHUNK_BATCH_RECEIVED, batch);
            }
            else if (id.value === gameIn.PLAYER_POSITION) {
              const teleport = readVi(data), offset = teleport.end;
              const flags = data.readInt32BE(offset + 56);
              position = position.map((old, i) => data.readDoubleBE(offset + i * 8) + ((flags & (1 << i)) ? old : 0));
              rotation = rotation.map((old, i) => data.readFloatBE(offset + 48 + i * 4) + ((flags & (1 << (3 + i))) ? old : 0));
              const coordinates = Buffer.alloc(32);
              position.forEach((v, i) => coordinates.writeDoubleBE(v, i * 8));
              rotation.forEach((v, i) => coordinates.writeFloatBE(v, 24 + i * 4));
              const acknowledged = controls.shouldAck?.() !== false;
              if (acknowledged) {
                send(gameOut.ACCEPT_TELEPORTATION, Buffer.concat([vi(teleport.value), ...(extendedAck ? [coordinates] : [])]));
                if (gameOut.PLAYER_LOADED !== undefined) send(gameOut.PLAYER_LOADED);
              }
              observe({type: 'teleport', username, id: teleport.value, position, rotation, acknowledged});
            } else if (id.value === gameIn.DISCONNECT) {
              observe({type: 'kicked', username});
            } else if (id.value === gameIn.AWARD_STATS) {
              const size = readVi(data); let cursor = size.end, zeros = 0;
              for (let i = 0; i < size.value; i++) {
                const type = readVi(data, cursor), key = readVi(data, type.end), value = readVi(data, key.end);
                cursor = value.end;
                if (value.value === 0) zeros++;
              }
              observe({type: 'stats', username, entries: size.value, zeros});
            } else if (id.value === gameIn.UPDATE_ADVANCEMENTS) {
              observe({type: 'advancements', username, reset: data[0] === 1});
            } else if (controls.observeAPI && id.value === gameIn.UPDATE_RECIPES) {
              observe({type: 'recipes', username});
            } else if (controls.observeAPI && id.value === gameIn.RECIPE_BOOK_ADD) {
              observe({type: 'recipe_book', username, reset: data.at(-1) === 1});
            } else if (controls.observeAPI && id.value === gameIn.POST_EFFECTS) {
              observe({type: 'post_effects', username});
            } else if (controls.observeChat && id.value === gameIn.SYSTEM_CHAT) {
              observe({type: 'system_chat', username, raw: data.toString('utf8')});
            }
          }
        }
      } catch (error) { reject(error); console.error(error); }
    });
  });
}
