import fs from 'node:fs/promises';
import path from 'node:path';
import crypto from 'node:crypto';

// The token stays in the process environment and is never written to logs.
const token = process.env.MODRINTH_TOKEN;
const publish = process.argv.includes('--publish');
const root = path.resolve(import.meta.dirname, '..');
const matrix = JSON.parse(await fs.readFile(path.join(root, 'versions.json'), 'utf8'));
const headers = { 'User-Agent': 'IconModifier/3.0.1 (github.com/ReversalMC/custom-icon-mcmod)' };
if (token) headers.Authorization = token;
async function api(route, init = {}) {
  const response = await fetch(`https://api.modrinth.com/v2/${route}`, { ...init, headers: { ...headers, ...init.headers } });
  if (!response.ok) throw new Error(`Modrinth ${response.status} on ${route}`);
  return response.status === 204 ? null : response.json();
}
if (publish && !token) throw new Error('Set MODRINTH_TOKEN locally before publishing.');
const project = await api('project/icon-modifier');
const existing = await api(`project/${project.id}/version`);
const changelog = await fs.readFile(path.join(root, 'CHANGELOG.md'), 'utf8');
// Preflight every artifact before publishing any version.
const verification = JSON.parse(await fs.readFile(path.join(root, 'verification.json'), 'utf8'));
const artifacts = [];
for (const entry of matrix) {
  const version = `3.0.1+mc${entry.minecraft}`;
  const name = `icon-modifier-${version}.jar`;
  const bytes = await fs.readFile(path.join(root, 'build', entry.minecraft, 'libs', name));
  const sha512 = crypto.createHash('sha512').update(bytes).digest('hex');
  const check = verification.find(v => v.minecraft === entry.minecraft);
  if (!check?.archive_verified || check.tests_passed !== 8 || check.sha512 !== sha512)
    throw new Error(`Artifact not verified or changed after verification: ${name}`);
  artifacts.push({ entry, version, name, bytes, sha512 });
}
for (const artifact of artifacts) {
  const { entry, version, name, bytes, sha512 } = artifact;
  const prior = existing.find(v => v.version_number === version);
  if (prior) {
    if (!prior.files.some(f => f.hashes.sha512 === sha512)) throw new Error(`Different file already published as ${version}`);
    console.log(`Already published and hash verified: ${version}`);
    continue;
  }
  if (!publish) { console.log(`Ready: ${name} (${bytes.length} bytes)`); continue; }
  const data = {
    name: `Icon Modifier 3.0.1 — Fabric ${entry.minecraft}`,
    version_number: version, project_id: project.id,
    changelog, game_versions: [entry.minecraft], loaders: ['fabric'],
    version_type: 'beta', featured: false,
    dependencies: [{ project_id: 'mOgUt4GM', dependency_type: 'optional' }],
    file_parts: ['file'], primary_file: 'file'
  };
  const form = new FormData();
  form.set('data', JSON.stringify(data));
  form.set('file', new Blob([bytes], { type: 'application/java-archive' }), name);
  const created = await api('version', { method: 'POST', body: form });
  const verified = await api(`version/${created.id}`);
  if (!verified.files.some(f => f.hashes.sha512 === sha512)) throw new Error(`Uploaded hash mismatch: ${version}`);
  console.log(`Published and verified: https://modrinth.com/mod/icon-modifier/version/${created.id}`);
}

if (publish) {
  const body = await fs.readFile(path.join(root, 'MODRINTH.md'), 'utf8');
  // This URL remains valid after a normal GitHub transfer via GitHub's redirect.
  await api(`project/${project.id}`, {
    method: 'PATCH', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ body, source_url: 'https://github.com/ReversalMC/custom-icon-mcmod', issues_url: 'https://github.com/ReversalMC/custom-icon-mcmod/issues' })
  });
  const verified = await api(`project/${project.id}`);
  if (verified.body !== body) throw new Error('Project description verification failed');
  console.log('Project description updated and verified.');
}
