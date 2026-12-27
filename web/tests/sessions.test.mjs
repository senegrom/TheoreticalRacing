/** The page's module plays the sessions of blood/sessions: every answer is the one that Java gave (blood/java/record.py). */
import {test} from 'node:test';
import assert from 'node:assert/strict';
import {readdirSync, readFileSync} from 'node:fs';
import {gunzipSync} from 'node:zlib';
import {load} from '../race.js';

const FOLDER = new URL('../../blood/sessions/', import.meta.url), wasm = readFileSync(new URL('../race.wasm', import.meta.url));
/** What is told otherwise on purpose: the drawn shape has other points (blood/played.blood compares it as a region), the page
 *  hears of the preparation's progress, and it writes no log file. */
const comparable = value => JSON.parse(JSON.stringify(value, (key, part) => key === 'shape' || key === 'progress' ? undefined : typeof part === 'string' ? part.split('\n\nLog written to ')[0] : part));

for (const name of readdirSync(FOLDER).filter(name => name.endsWith('.txt.gz')).sort()) {
  test(name.replace('.txt.gz', ''), async () => {
    const engine = await load(wasm);
    let call = '', answer = null;
    for (const line of gunzipSync(readFileSync(new URL(name, FOLDER))).toString().split('\n')) {
      // Here the count of moves is set, for a race that takes too long. Only blood/played.blood can do that; it plays the rest.
      if (line.startsWith('= turns')) return;
      const rest = line.slice(2);
      if (line[0] === '>') {
        call = rest;
        try { answer = {result: engine.call(...JSON.parse(rest))}; }
        catch (error) {
          assert.ok(!(error instanceof WebAssembly.RuntimeError), `the engine broke down at ${call.slice(0, 200)}: ${error}`);
          answer = {error: error.message};
        }
      } else if (line === '= ready') { while (!engine.call('prepare').ready); }
      else if (line[0] === '<' || line[0] === '!') assert.deepEqual(comparable(answer), comparable({[line[0] === '!' ? 'error' : 'result']: JSON.parse(rest)}), call.slice(0, 200));
    }
  });
}
