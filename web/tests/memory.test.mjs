/** Drawn courses whose maps do not fit into the memory: the page says how many laps work, and they do. */
import {test} from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import {load} from '../race.js';

const wasm = readFileSync(new URL('../race.wasm', import.meta.url)), MEGABYTE = 2 ** 20;
/** Roads over nearly the whole of their boards. On the last two, part of the starting grid lies beside the road: there a race over
 *  fewer laps needs a table that the longer race does not have, and on the large one much room to work it out. */
const FIELD = ['99,69;97,99;67,99;43,99;4,99;1,63;1,27;28,1;64,1;99,8;99,45;99,64', '66,61;64,64;60,65;56,67;54,64;51,60;53,56;56,53;59,52;62,56;66,57'];
const GRID_BESIDE = ['1,10;29,1;56,1;93,1;99,36;99,67;89,99;55,99;29,99;1,92;1,62;1,40;1,15', '38,46;41,46;43,45;46,47;47,50;46,52;47,55;43,58;41,58;40,56;36,52;37,49'];
const LARGE = ['199,149;133,199;53,199;1,145;1,81;1,23;54,1;104,1;175,1;199,69;199,144', '93,84;89,89;82,87;77,82;76,77;72,69;79,63;86,67;94,68;98,75;96,80'];

/** An engine with so many megabytes left of the four gigabytes that it can have, as in a browser with little memory. */
async function engineWith(megabytes) {
  const instantiate = WebAssembly.instantiate;
  let exports;
  WebAssembly.instantiate = async (...args) => {
    const made = await instantiate(...args);
    exports = made.instance.exports;
    return made;
  };
  let engine;
  try { engine = await load(wasm); } finally { WebAssembly.instantiate = instantiate; }
  const take = length => exports.blood_alloc(length, 16) !== 0;
  for (let rest; (rest = 2 ** 32 - exports.memory.buffer.byteLength - megabytes * MEGABYTE) > 0;) assert.ok(take(Math.min(rest, 2 ** 30)), 'the memory could not be taken away');
  return {engine, take};
}

/** Two AI cars before a race over so many laps, all maps worked out. */
async function prepared(road, megabytes, laps) {
  const cells = road === LARGE ? 200 : 100;
  const {engine, take} = await engineWith(megabytes);
  let state = engine.call('create', '', `nPlayers=2\nlaps=${laps}\ngameX=${cells}\ngameY=${cells}\naiStartPlacement=informed\nplayer1Kind=AI2\nplayer2Kind=AI2`, '1');
  const call = (method, ...args) => { const answer = engine.call(method, ...args); state = {...state, ...answer, ...answer.set}; };
  call('ok');
  for (const border of road) {
    for (const point of border.split(';')) call('click', ...point.split(',').map(Number));
    call('ok');
  }
  while (!engine.prepare().ready);
  const race = () => {
    while (state.phase === 'PLACEPLAYERS' && !state.ok) call('tick');
    call('ok');
    while (state.phase === 'PLAY') call('tick');
    return state.phase;
  };
  return {race, take};
}

/** So many laps the page names for a race over 99 of them. */
async function named(road, megabytes) {
  const words = await prepared(road, megabytes, 99).then(() => '99 laps fit', error => error.message);
  const laps = Number(/^This course is too large for so many laps in this browser\. (\d+) laps still work\. Choose fewer laps, or a smaller course\.$/.exec(words)?.[1]);
  assert.ok(laps > 1 && laps < 50, words);
  return laps;
}

test('where the maps do not fit the page says how many laps work: so many do, with room for a long race, and no more', async t => {
  t.mock.method(console, 'error', () => {});
  const laps = await named(FIELD, 105), {take} = await prepared(FIELD, 105, laps);
  for (let i = 0; i < 8 + laps; i++) assert.ok(take(MEGABYTE), `no more than ${i} MB are left for a race over ${laps} laps`);
  await assert.rejects(prepared(FIELD, 105, laps + 1));
});

test('laps whose maps fit without room for the race do not count', async t => {
  t.mock.method(console, 'error', () => {});
  await prepared(FIELD, 150, await named(FIELD, 150)); // with the maps alone 99 fit
});

for (const [name, road, megabytes] of [['', GRID_BESIDE, 130], [' and much room to work it out', LARGE, 595]]) {
  test(`so many laps work where a race over them needs a table more${name}`, async t => {
    t.mock.method(console, 'error', () => {});
    const {race} = await prepared(road, megabytes, await named(road, megabytes));
    assert.equal(race(), 'FINISHED');
  });
}

test('where not even one lap fits the page says so', async t => {
  t.mock.method(console, 'error', () => {});
  await assert.rejects(prepared(FIELD, 60, 1), {message: 'The maps of this course could not be worked out, most likely for want of memory. Choose a smaller course, or draw a narrower road.'});
});
