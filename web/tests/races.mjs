/** Whole races on the page's engine, as the page would run them:   node races.mjs SITE CASES.json OUT
 *  A case is {name, track, seed, settings}; its log goes to OUT/name.page.log. */
import {readFileSync, writeFileSync} from 'node:fs';
import {join} from 'node:path';
import {gunzipSync} from 'node:zlib';
import {load} from '../race.js';

const [site, cases, out] = process.argv.slice(2);
// Engine and courses lie in the page (web/scripts/one_file.py).
const page = readFileSync(join(site, 'index.html'), 'utf8');
const part = id => page.match(new RegExp(`id="${id}">([^<]*)</script>`))[1];
const wasm = gunzipSync(Buffer.from(part('engine'), 'base64')), courses = JSON.parse(part('courses'));
for (const {name, track, seed, settings} of JSON.parse(readFileSync(cases, 'utf8'))) {
  const engine = await load(wasm);
  engine.call('create', courses.find(({id}) => id === track), settings, seed);
  while (!engine.call('prepare').ready);
  engine.call('tick'); // the AI cars take their places
  let {set} = engine.call('ok');
  while (set.phase === 'PLAY') ({set} = engine.call('tick'));
  if (set.phase !== 'FINISHED') throw new Error(`${name}: the race did not start (${set.status})`);
  writeFileSync(join(out, `${name}.page.log`), engine.call('log'));
}
