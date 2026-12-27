/** Deterministic watchdog regressions: no sleeps, no stand-ins for the engine. */
import {test} from 'node:test';
import assert from 'node:assert/strict';
import {gzipSync} from 'node:zlib';
import {Engine} from '../engine.js';

function harness(t) {
  const originals = {Worker: globalThis.Worker, setTimeout, clearTimeout};
  let time = 0, next = 1;
  const timers = new Map(), reports = [];
  globalThis.setTimeout = (fn, delay) => { const id = next++; timers.set(id, {fn, at: time + delay}); return id; };
  globalThis.clearTimeout = id => timers.delete(id);
  class Worker {
    constructor() { this.messages = []; this.terminated = false; }
    postMessage(message) { this.messages.push(message); }
    terminate() { this.terminated = true; }
    send(message) { this.onmessage({data: {scope: 'theoretical-racing', ...message}}); }
  }
  globalThis.Worker = Worker;
  globalThis.document = {getElementById: () => ({textContent: gzipSync('').toString('base64')})}; // The page's parts: an empty engine will do.
  const e = new Engine((s, p) => reports.push(p));
  t.after(() => { e.destroy(); Object.assign(globalThis, originals); });
  function tick(ms) {
    const target = time + ms;
    while (true) {
      const due = [...timers].filter(([, v]) => v.at <= target).sort((a, b) => a[1].at - b[1].at)[0];
      if (!due) break;
      time = due[1].at; timers.delete(due[0]); due[1].fn();
    }
    time = target;
  }
  return {e, reports, tick, worker: e.worker, timers};
}

async function pending(e, method = 'tick') {
  const result = e.call(method);
  await Promise.resolve();
  return {result, id: e.next - 1};
}

test('boot silence warns, Keep waiting preserves startup, and late readiness succeeds', async t => {
  const {e, worker, tick} = harness(t);
  tick(180000); assert.equal(e.stalled, true); assert.equal(e.dead, false);
  e.keepWaiting(); assert.equal(e.stalled, false);
  tick(179999); assert.equal(e.dead, false); assert.equal(e.stalled, false);
  worker.send({ready: true}); await e.ready;
  tick(999999); assert.equal(e.dead, false); assert.equal(e.stalled, false);
});

test('an engine loaded ahead of its race reports to that race once it is adopted', async t => {
  const {e, reports, tick, worker} = harness(t);
  worker.send({status: 'Loading the race engine…'});
  tick(179999); assert.equal(e.stalled, false);
  const heard = [], before = reports.length;
  assert.equal(e.adopt((text, progress) => heard.push([text, progress])), e);
  tick(179999); assert.equal(e.stalled, false, 'the time before the race must not count against it');
  assert.equal(heard.at(-1)[0], 'Loading the race engine…');
  worker.send({status: 'Nearly there…'});
  assert.equal(heard.at(-1)[0], 'Nearly there…');
  assert.equal(reports.length, before, 'the first listener was still called');
  worker.send({ready: true}); await e.ready;
  tick(999999); assert.equal(e.dead, false); assert.equal(e.stalled, false);
});

test('an engine that failed before its race is not adopted', async t => {
  const {e, worker} = harness(t);
  worker.send({fatal: 'The race engine could not be downloaded'});
  assert.equal(e.adopt(() => assert.fail('a dead engine must stay silent')), null);
});

test('an engine that hung before its race is replaced, not adopted', async t => {
  const {e, worker, tick} = harness(t);
  worker.send({status: 'Loading the race engine…'});
  tick(180000); assert.equal(e.stalled, true);
  assert.equal(e.adopt(() => assert.fail('a hung engine must stay silent')), null);
  assert.equal(e.dead, true); assert.equal(worker.terminated, true);
});

test('real progress at 299999ms extends monitoring; the old deadline cannot kill work', async t => {
  const {e, worker, tick} = harness(t);
  worker.send({ready: true});
  const {result, id} = await pending(e);
  tick(299999);
  worker.send({progress: {phase: 'Mapping', done: 50, total: 100}});
  tick(1); assert.equal(e.dead, false); assert.equal(e.stalled, false);
  assert.equal(e.pending.size, 1);
  tick(299999); assert.equal(e.stalled, true); assert.equal(e.dead, false);
  worker.send({id, result: 'complete'});
  assert.equal(await result, 'complete'); assert.equal(e.stalled, false);
});

test('repeated progress is not advancement; silent AI may continue and finish', async t => {
  const {e, worker, tick} = harness(t);
  worker.send({ready: true});
  const {result, id} = await pending(e);
  worker.send({progress: {phase: 'Mapping', done: 50, total: 100}});
  tick(299999); worker.send({progress: {phase: 'Mapping', done: 50, total: 100}});
  tick(1); assert.equal(e.stalled, true); assert.equal(e.dead, false);
  e.keepWaiting(); tick(300000); assert.equal(e.stalled, true);
  tick(900000); assert.equal(e.pending.size, 1); assert.equal(worker.terminated, false);
  worker.send({id, result: 'finished later'}); assert.equal(await result, 'finished later');
});

test('progress automatically dismisses warning and Stop still rejects every pending call', async t => {
  const {e, worker, tick, timers} = harness(t);
  worker.send({ready: true});
  const a = await pending(e), b = await pending(e, 'snapshot');
  const rejects = [assert.rejects(a.result, {name: 'AbortError'}), assert.rejects(b.result, {name: 'AbortError'})];
  tick(300000); assert.equal(e.stalled, true);
  worker.send({progress: {phase: 'Mapping', done: 51, total: 100}});
  assert.equal(e.stalled, false);
  e.destroy(); await Promise.all(rejects);
  assert.equal(worker.terminated, true); assert.equal(e.pending.size, 0); assert.equal(timers.size, 0);
  worker.send({id: a.id, result: 'stale'}); assert.equal(e.dead, true);
});

test('the maps are awaited for as long as asked, and at once when they are there', async t => {
  const {e, worker, tick} = harness(t);
  worker.send({ready: true});
  const slow = e.soon(300);
  worker.send({progress: {phase: 'Finding every way round the track', stage: 2, stages: 6}});
  tick(300); assert.equal(await slow, false);
  const soon = e.soon(300);
  worker.send({progress: {phase: 'The track is ready', stage: 6, stages: 6, complete: true}});
  assert.equal(await soon, true); assert.equal(await e.soon(300), true);
});

test('an engine that breaks down over the maps lets nobody wait for them, nor take the race for ready', async t => {
  const {e, worker} = harness(t);
  worker.send({ready: true});
  const maps = assert.rejects(e.soon(300), /not enough memory/);
  worker.send({fatal: 'There is not enough memory'});
  await maps;
});

test('fatal worker errors still terminate and reject all queued requests', async t => {
  const {e, worker, timers} = harness(t);
  worker.send({ready: true}); const a = await pending(e), b = await pending(e, 'log');
  const errors = [assert.rejects(a.result, /broken/), assert.rejects(b.result, /broken/)];
  worker.send({fatal: 'broken'}); await Promise.all(errors);
  assert.equal(e.dead, true); assert.equal(worker.terminated, true); assert.equal(timers.size, 0);
});

test('snapshot deltas reconstruct exact state with structural sharing and full resync', async t => {
  const {e, worker} = harness(t);
  worker.send({ready: true});
  const first = await pending(e, 'create');
  worker.send({id: first.id, result: {
    _snapshot: 'full', _revision: 1, phase: 'PLAY', turn: 0,
    left: [[0,0]], shape: [[0,1,2]], messages: [], moves: [], starts: [], startZone: [[0,1,1,0],[0,0,1,1]],
    players: [
      {name: 'A', position: [1,1], velocity: [0,0], history: [[1,1]], outcome: ''},
      {name: 'B', position: [2,2], velocity: [0,0], history: [[2,2]], outcome: ''}
    ]
  }});
  const s1 = await first.result;
  assert.equal(s1.__revision, 1);
  const oldGeometry = s1.shape, oldSecond = s1.players[1], oldFirstHistory = s1.players[0].history;

  const step = await pending(e, 'tick');
  worker.send({id: step.id, result: {
    _snapshot: 'delta', _base: 1, _revision: 2,
    set: {turn: 1, messages: ['moved'], moves: [], starts: [], startZone: null},
    players: [{index: 0, set: {position: [2,1], velocity: [1,0]}, historyAppend: [[2,1]]}]
  }});
  const s2 = await step.result;
  assert.equal(s2.turn, 1);
  assert.equal(s2.startZone, null, 'departed starting zone remains visible');
  assert.deepEqual(s1.startZone, [[0,1,1,0],[0,0,1,1]], 'hiding the zone mutated an earlier snapshot');
  assert.deepEqual(s2.players[0].history, [[1,1],[2,1]]);
  assert.equal(s2.shape, oldGeometry, 'unchanged geometry should be shared');
  assert.equal(s2.players[1], oldSecond, 'unchanged player should be shared');
  assert.notEqual(s2.players[0].history, oldFirstHistory, 'changed history must not mutate the old snapshot');
  assert.deepEqual(s1.players[0].history, [[1,1]], 'prior state was mutated');

  const undo = await pending(e, 'undo');
  worker.send({id: undo.id, result: {
    _snapshot: 'delta', _base: 2, _revision: 3,
    set: {turn: 0, messages: [], moves: [], starts: [], startZone: s1.startZone},
    players: [{index: 0, set: {position: [1,1], velocity: [0,0]}, history: [[1,1]]}]
  }});
  const restored = await undo.result;
  assert.deepEqual(restored.players[0].history, [[1,1]]);
  assert.deepEqual(restored.startZone, s1.startZone, 'undo failed to restore the starting zone');

  const resync = await pending(e, 'snapshot');
  worker.send({id: resync.id, result: {
    _snapshot: 'full', _revision: 4, phase: 'FINISHED', turn: 9, messages: [], moves: [], starts: [],
    left: [[9,9]], shape: [[4,5,6]], players: [{name:'A', history:[[9,9]]}]
  }});
  const s4 = await resync.result;
  assert.equal(s4.phase, 'FINISHED'); assert.equal(s4.__revision, 4);

  const bad = await pending(e, 'tick');
  worker.send({id: bad.id, result: {_snapshot:'delta', _base: 1, _revision:5, set:{turn:10}}});
  await assert.rejects(bad.result, /lost synchronization/);
});

test('placement failure arrives and clears through deltas without advancing the race turn', async t => {
  const {e, worker} = harness(t);
  worker.send({ready: true});
  const created = await pending(e, 'create');
  worker.send({id: created.id, result: {
    _snapshot: 'full', _revision: 1, phase: 'PLACEPLAYERS', turn: 0,
    placementFailure: null, current: 0, undo: false, players: []
  }});
  await created.result;
  const click = await pending(e, 'click');
  worker.send({id: click.id, result: {
    _snapshot: 'delta', _base: 1, _revision: 2,
    set: {placementFailure: 'No free AI start', failure: null, current: 1, undo: true}
  }});
  const blocked = await click.result;
  assert.equal(blocked.placementFailure, 'No free AI start');
  assert.equal(blocked.failure, null);
  assert.equal(blocked.undo, true);
  const undo = await pending(e, 'undo');
  worker.send({id: undo.id, result: {
    _snapshot: 'delta', _base: 2, _revision: 3,
    set: {placementFailure: null, current: 0, undo: false}
  }});
  const recovered = await undo.result;
  assert.equal(recovered.turn, 0);
  assert.equal(recovered.placementFailure, null);
  assert.equal(recovered.current, 0);
  assert.equal(blocked.placementFailure, 'No free AI start', 'undo mutated the earlier snapshot');
});
