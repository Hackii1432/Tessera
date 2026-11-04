import {createHash} from 'node:crypto';
import {copyFileSync, existsSync, mkdirSync, readFileSync} from 'node:fs';
import path from 'node:path';

// Paperclip performs its own verification too. Reuse only the bundler belonging
// to this checkout, verified against Mojang's version manifest downloaded by Gradle.
export function copyBootstrapCache(repo, fixture) {
  const cache = path.join(repo, 'folia-server/.gradle/caches/paperweight');
  const manifestPath = path.join(cache, 'data/McVersion.json');
  const bundler = path.join(cache, 'taskCache/downloadServerJar.jar');
  if (!existsSync(manifestPath) || !existsSync(bundler)) return null;
  const manifest = JSON.parse(readFileSync(manifestPath, 'utf8'));
  const version = /^mcVersion=(.+)$/m.exec(readFileSync(path.join(repo, 'gradle.properties'), 'utf8'))?.[1].trim();
  if (!version || !/^[A-Za-z0-9_.-]+$/.test(version) || manifest.id !== version) {
    throw Error('Bootstrap cache does not match this checkout Minecraft version');
  }
  const bytes = readFileSync(bundler);
  if (bytes.length !== manifest.downloads.server.size
      || createHash('sha1').update(bytes).digest('hex') !== manifest.downloads.server.sha1) {
    throw Error('Mojang bootstrap cache failed manifest verification');
  }
  const destination = path.join(fixture, 'cache', `mojang_${version}.jar`);
  mkdirSync(path.dirname(destination), {recursive: true});
  copyFileSync(bundler, destination);
  return {version, sha256: createHash('sha256').update(bytes).digest('hex')};
}
