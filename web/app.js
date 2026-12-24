import {Engine} from './engine.js?v=0';
import {Activity, setText} from './activity.js?v=0';
import {Board} from './board.js?v=0';

const $ = id => document.getElementById(id);
const names = ['North-west', 'North', 'North-east', 'West', 'No acceleration', 'East', 'South-west', 'South', 'South-east'];
const arrows = ['↖', '↑', '↗', '←', '·', '→', '↙', '↓', '↘'];
const colors = ['#0000ff', '#ff0000', '#00ff00', '#ffff00', '#00ffff', '#ffc800', '#808080', '#ff00ff', '#000000'];
// Java takes seconds to load: the first race's engine starts while that race is being set up.
let spare = null;
let catalog = [], engine = null, state = null, busy = false, polling = false, failed = false, paused = false, timer, generation = 0, raceName = '';
let operation = '', preparation = null, bootStatus = '';
const activity = new Activity($('work-status'));
let roster = Array.from({length: 9}, (_, i) => ({name: `Player ${i + 1}`, kind: i === 0 ? 'HUMAN' : 'AI2', color: colors[i]}));
const board = new Board($('board'), p => {
  if (!state || busy || failed) return;
  if (state.phase === 'PLAY') {
    const move = [...state.moves].sort((a, b) => distance(a.position, p) - distance(b.position, p))[0];
    if (move && distance(move.position, p) * board.scale <= Math.max(20, board.scale * .6)) act('preview', move.index);
  } else if (state.phase === 'DRAWTRACK' || (state.phase === 'PLACEPLAYERS' && state.players[state.current]?.kind === 'HUMAN')) {
    const [x, y] = p.map(Math.round);
    $('place-x').value = x; $('place-y').value = y;
    if (x >= 0 && y >= 0 && x <= state.cols && y <= state.rows) act('click', x, y);
  }
}, p => { $('coordinates').textContent = `X ${Math.round(p[0])} · Y ${Math.round(p[1])}   /   Drag to pan`; });
const preview = new Board($('track-preview'));
const distance = (a, b) => Math.hypot(a[0] - b[0], a[1] - b[1]);

function notice(text = '') { $('notice-text').textContent = text; $('notice').hidden = !text; }
$('keep-waiting').addEventListener('click', () => engine?.keepWaiting());
$('dismiss-notice').addEventListener('click', () => notice());
function human() { return state?.phase === 'PLAY' && state.players[state.current]?.kind === 'HUMAN'; }
function modalOpen() { return $('setup').open || $('instructions').open || $('installation').open; }
function schedule() {
  clearTimeout(timer);
  if (!engine || !state || busy || polling || failed || state.placementFailure || modalOpen() || document.hidden || state.phase === 'FINISHED') return;
  const ai = state.phase === 'PLAY' && !human();
  const placingAi = state.phase === 'PLACEPLAYERS' && state.players[state.current]?.kind !== 'HUMAN' && state.current < state.players.length;
  if (!state.ready || placingAi || (ai && !paused)) {
    timer = setTimeout(state.ready ? () => act('tick') : pollReadiness, !state.ready ? 400 : Number($('speed').value));
  }
}
async function pollReadiness() {
  if (!engine || busy || polling || failed) return;
  const current = engine, token = generation;
  polling = true;
  try {
    // A tiny readiness probe avoids repeatedly serializing the whole track,
    // rescanning start cells and redrawing histories while Java is computing.
    const ready = await current.call('readiness');
    if (token !== generation) return;
    if (ready.failure) throw new Error(ready.failure);
    if (ready.ready) {
      const next = await current.call('snapshot');
      if (token === generation) accept(next);
    }
  } catch (error) {
    if (token === generation && error.name !== 'AbortError') {
      failed = true; current.destroy(); notice(`${error.message} Start a new race to recover.`);
    }
  } finally {
    if (token === generation) { polling = false; render(); schedule(); }
  }
}
const warnBeforeLeave = event => { event.preventDefault(); event.returnValue = ''; };
function accept(next) {
  const old = state;
  state = next;
  window.removeEventListener('beforeunload', warnBeforeLeave);
  if (next.phase !== 'FINISHED' && !next.failure) window.addEventListener('beforeunload', warnBeforeLeave);
  // A failed engine is never called again (export and every action check
  // `failed`): stop its worker, as the other failure paths do, rather than
  // leave its threads running until the next race (review, 2026-09-28).
  if (next.failure) { failed = true; engine?.destroy(); notice(`Engine error: ${next.failure}. No replacement AI has been substituted. Start a new race to recover.`); }
  else if (next.placementFailure) notice(`${next.placementFailure} ${placementRecovery(next)}`);
  else if (next.phase === 'FINISHED') notice();
  else if (next.messages?.length) notice(next.messages.join(' '));
  else if (old?.placementFailure || old?.turn !== next.turn) notice();
  board.set(next);
  const driver = next.players[next.current];
  if (next.phase === 'FINISHED' && old?.phase !== 'FINISHED') board.fit();
  else if (!old && next.phase === 'PLACEPLAYERS' && driver?.kind === 'HUMAN') board.focus();
  else if (next.phase === 'PLAY' && driver?.kind === 'HUMAN') {
    const [x, y] = board.screen(driver.position);
    if (old?.phase !== 'PLAY' || (!board.fitMode && (x < 20 || y < 20 || x > board.width - 20 || y > board.height - 20))) board.focus();
  }
  render();
}
async function act(method, ...args) {
  if (!engine || busy || failed) return;
  const current = engine, token = generation;
  busy = true; operation = method;
  if (method === 'ok') preparation = null;
  clearTimeout(timer); render();
  try {
    const next = await current.call(method, ...args);
    if (token === generation) accept(next);
  } catch (error) {
    if (token === generation && error.name !== 'AbortError') {
      failed = true; current.destroy();
      notice(`${error.message} Start a new race to recover.`);
    }
  } finally {
    if (token === generation) { busy = false; render(); schedule(); }
  }
}
function placementRecovery(s) {
  return s.undo ? 'Undo the last placement and choose a different starting cell.' : 'Start a new race with fewer drivers or a different track.';
}
function renderWork() {
  if (!engine || state?.phase === 'FINISHED') { activity.hide(); return; }
  const preparing = !state || ['START', 'DRAWTRACK', 'PLACEPLAYERS'].includes(state.phase);
  const plan = ['START', 'DRAWTRACK'].includes(state?.phase) && !preparation?.stage ? {stage:1, stages:6} : preparation;
  activity.setPreparation(preparing, plan, state?.phase === 'PLACEPLAYERS' && state.ready && !failed);
  if (failed) { activity.idle('Engine stopped', 'Start a new race to recover.'); return; }
  if (!state) {
    activity.show(`startup-${generation}`, 'Preparing your race', preparation || {phase: bootStatus || 'Loading the Java runtime…'});
  } else if (!state.ready) {
    activity.show(`startup-${generation}`, 'Building shared track maps', preparation);
  } else if (busy) {
    const driver = state.players[state.current];
    const label = operation === 'tick' && !human() ? `${driver?.name || 'AI'} is thinking…` :
      ({preview:'Calculating move preview…', move:'Applying your move…', undo:'Restoring your turn…',
        ok:'Preparing the race…', click:'Updating the track…', log:'Preparing race log…'})[operation] || 'Engine working…';
    activity.show(`action-${generation}-${state.turn}-${operation}`, label,
      preparation && operation === 'ok' ? preparation : {phase: operation === 'tick' ? 'Evaluating the original AI search. Remaining work is unknown.' : 'Waiting for the original Java engine.'});
  } else if (state.placementFailure) {
    activity.idle('Starting grid blocked', placementRecovery(state));
  } else if (state.phase === 'PLACEPLAYERS' && state.players[state.current]?.kind !== 'HUMAN' && state.current < state.players.length) {
    activity.show(`placement-${generation}-${state.current}`, `${state.players[state.current].name} · choosing starting cell`,
      {phase: 'Scoring free cells using completed maps and cars already placed.'});
  } else if (state.phase === 'PLAY' && !human() && !paused) {
    // Include the pacing gap in the AI-turn slot rather than flashing it off.
    activity.show(`action-${generation}-${state.turn}-tick`, `${state.players[state.current].name} · AI turn`,
      {phase: 'Next move will begin after the selected pacing delay.'});
  } else {
    const label = state.phase === 'PLAY' ? (human() ? 'Ready' : 'AI paused') : state.phase === 'PLACEPLAYERS' ? 'Track maps ready' : 'Draw your circuit';
    const detail = state.phase === 'PLAY' ? (human() ? 'Engine ready.' : 'Choose Step or Resume AI.') : state.phase === 'PLACEPLAYERS' ? 'Maps are shared by all drivers. Finish placing cars, then start.' : 'Preparation starts when both borders are confirmed.';
    activity.idle(label, detail);
  }
}
// A control disabled while it has focus hands focus to the page body, and a
// keyboard user loses their place each time the engine works: give it back
// once the control is enabled again, unless focus has moved on meanwhile
// (review, 2026-09-29).
let refocus = null;
function setDisabled(element, disabled) {
  if (disabled && !element.disabled && document.activeElement === element) refocus = element;
  element.disabled = disabled;
}
function restoreFocus() {
  if (!refocus) return;
  if (document.activeElement && document.activeElement !== document.body) refocus = null;
  else if (!refocus.disabled && !refocus.hidden && refocus.isConnected) { refocus.focus({preventScroll: true}); refocus = null; }
}
function render() {
  const s = state;
  // A stopped engine has nothing left to lose by leaving (review, 2026-09-29).
  if (failed) window.removeEventListener('beforeunload', warnBeforeLeave);
  const exportDisabled = !s || busy || failed || s.turn === 0;
  setDisabled($('export'), exportDisabled);
  setDisabled($('more-export'), exportDisabled);
  renderWork();
  document.querySelector('.decision').setAttribute('aria-busy', String(busy));
  if (!s) return;
  document.body.dataset.phase = s.phase;
  document.body.dataset.turn = s.turn;
  document.body.classList.toggle('loading', !s.ready);
  const driver = s.players[s.current];
  const phaseNames = {START: 'Your blank canvas', DRAWTRACK: 'Draw the circuit', PLACEPLAYERS: 'On the starting grid', PLAY: 'Race in progress', FINISHED: 'Chequered flag'};
  $('phase').textContent = phaseNames[s.phase] ?? s.phase;
  $('race-meta').textContent = `${s.players.length} drivers · ${s.laps} ${s.laps === 1 ? 'lap' : 'laps'} · turn ${s.turn}`;
  $('grid-label').textContent = `${s.cols} × ${s.rows} grid`;
  $('decision-eyebrow').textContent = s.phase === 'FINISHED' ? 'Results' : 'At the wheel';
  $('driver').textContent = s.phase === 'FINISHED' ? 'Final classification' : s.phase === 'START' ? 'Draw your circuit' : s.phase === 'DRAWTRACK' ? (s.current === 0 ? 'Left border' : 'Right border') : driver?.name ?? 'Ready to race';
  setText($('status'), failed ? 'The engine stopped. Start a new race to recover.' : s.phase === 'FINISHED' ? 'Race complete. Save the log or start another race.' : !s.ready ? 'Building the original reachability maps…' : paused && s.phase === 'PLAY' && !human() ? (busy ? 'Pausing after the current AI move…' : 'AI paused. Choose Step or Resume AI.') : s.status);
  $('driver').title = $('driver').textContent;
  $('status').title = $('status').textContent;
  $('telemetry').textContent = s.phase === 'PLAY' && driver ? `Position ${driver.position.join(', ')}  ·  Velocity ${driver.velocity.join(', ')}` : s.phase === 'DRAWTRACK' ? `${(s.current === 0 ? s.left : s.right).length} border points` : '';
  $('placement').hidden = !['DRAWTRACK', 'PLACEPLAYERS'].includes(s.phase) || (s.phase === 'PLACEPLAYERS' && s.current >= s.players.length);
  $('place-x').max = s.cols; $('place-y').max = s.rows;
  const placingAi = s.phase === 'PLACEPLAYERS' && driver?.kind !== 'HUMAN';
  setDisabled($('place'), busy || failed || placingAi);
  $('first-start').hidden = s.phase !== 'PLACEPLAYERS';
  setDisabled($('first-start'), busy || failed || placingAi || !s.starts.length);
  const decision = document.querySelector('.decision');
  decision.classList.toggle('driving', s.phase === 'PLAY');
  decision.classList.toggle('finished', s.phase === 'FINISHED');
  $('finish-actions').hidden = s.phase !== 'FINISHED';
  setDisabled($('finish-export'), exportDisabled);
  setDisabled($('finish-new'), false);
  $('moves').hidden = s.phase !== 'PLAY';
  for (const button of $('moves').children) {
    const index = Number(button.dataset.index), move = s.moves.find(m => m.index === index);
    setDisabled(button, busy || failed || !human());
    button.dataset.legal = move ? String(move.legal) : '';
    button.setAttribute('aria-pressed', String(s.selected === index));
    button.setAttribute('aria-label', names[index] + (move ? `: to ${move.position.join(', ')}, ${move.legal ? move.finishes ? 'finish' : 'legal' : 'crash'}` : ''));
    button.lastElementChild.textContent = move && !move.legal ? '×' : '';
  }
  const chosen = s.moves.find(m => m.index === s.selected);
  $('move-detail').textContent = chosen ? `To (${chosen.position.join(', ')}) · velocity (${chosen.velocity.join(', ')}) · ${chosen.timeout ? 'race turn limit reached' : !chosen.legal ? 'crash' : chosen.finishes ? 'finish' : chosen.lap ? 'lap crossing' : 'legal move'}` : human() ? 'Select an acceleration, then confirm.' : 'Each move is decided by the original Java engine.';
  $('confirm').hidden = s.phase !== 'PLAY';
  setDisabled($('confirm'), busy || failed || !human() || !chosen);
  $('confirm').classList.toggle('danger', Boolean(chosen && !chosen.legal));
  $('confirm').textContent = !human() && s.phase === 'PLAY' ? 'AI driving' : chosen && !chosen.legal ? 'Confirm crash…' : 'Confirm move';
  $('ok').hidden = !s.ok || s.phase === 'PLAY' || s.phase === 'FINISHED';
  setDisabled($('ok'), busy || failed || (s.phase === 'PLACEPLAYERS' && !s.ready));
  $('ok').textContent = s.phase === 'START' ? 'Begin drawing' : s.phase === 'DRAWTRACK' ? (s.current === 0 ? 'Left border done →' : 'Complete track →') : 'Start race →';
  const compact = matchMedia('(max-width: 360px)').matches;
  setDisabled($('undo'), busy || failed || !s.undo);
  const undoLong = s.phase === 'DRAWTRACK' ? 'Undo point' : s.phase === 'PLACEPLAYERS' ? 'Undo placement' : 'Undo turn';
  $('undo').textContent = compact ? 'Undo' : undoLong;
  $('undo').setAttribute('aria-label', undoLong);
  setDisabled($('pause'), failed || s.phase !== 'PLAY');
  const pauseLong = paused ? 'Resume AI' : 'Pause AI';
  $('pause').textContent = compact ? (paused ? 'Resume' : 'Pause') : pauseLong;
  $('pause').setAttribute('aria-label', pauseLong);
  $('pause').title = paused && busy && operation === 'tick' ? 'Pauses after the current move completes' : pauseLong;
  setDisabled($('step'), busy || failed || !s.ready || !paused || s.phase !== 'PLAY' || human());
  $('step').setAttribute('aria-label', 'Step AI once');
  renderStandings(s);
  restoreFocus();
}
function renderStandings(s) {
  if ($('standings').children.length !== s.players.length) $('standings').replaceChildren(...s.players.map(() => {
    const row = document.createElement('li');
    row.innerHTML = '<span class="badge"></span><span class="name"><span></span><small></small></span><span class="result"></span>';
    return row;
  }));
  s.players.forEach((p, i) => {
    const li = $('standings').children[i];
    li.classList.toggle('current', s.phase === 'PLAY' && i === s.current);
    const badge = li.querySelector('.badge'); badge.style.backgroundColor = p.color;
    const label = li.querySelector('.name'); label.firstElementChild.textContent = p.name;
    const kind = label.querySelector('small'); kind.textContent = `${i + 1} · ${p.kind === 'HUMAN' ? 'Human' : p.kind}`;
    const result = li.querySelector('.result');
    result.textContent = p.place > 0 ? `P${p.place} · ${p.outcome === 'CRASH' ? 'Crashed' : p.outcome === 'TIMEOUT' ? 'Retired' : p.outcome === 'FINISH' ? 'Finished' : 'Classified'}` : p.position[0] < -1000 ? 'To place' : s.phase === 'PLACEPLAYERS' ? 'On grid' : s.laps > 1 ? `Lap ${Math.min(p.lap + 1, s.laps)}/${s.laps}` : 'Racing';
    label.title = p.name;
    li.dataset.outcome = p.outcome ?? '';
    result.title = result.textContent;
  });
}
for (let i = 0; i < 9; i++) {
  const b = document.createElement('button'); b.dataset.index = i; b.textContent = arrows[i]; b.disabled = true;
  b.append(document.createElement('small')); b.addEventListener('click', () => act('preview', i)); $('moves').append(b);
}
$('confirm').addEventListener('click', () => {
  const move = state?.moves.find(m => m.index === state.selected);
  if (!move || busy || failed || !human()) return;
  const confirmed = !move.legal && window.confirm('This move crashes your car. Take it anyway?');
  if (!move.legal && !confirmed) return;
  act('move', move.index, confirmed);
});
$('ok').addEventListener('click', () => act('ok'));
$('undo').addEventListener('click', () => act('undo'));
$('place').addEventListener('click', () => {
  const x = $('place-x').valueAsNumber, y = $('place-y').valueAsNumber;
  if (state && Number.isInteger(x) && Number.isInteger(y) && x >= 0 && y >= 0 && x <= state.cols && y <= state.rows) act('click', x, y);
  else notice('Enter grid coordinates within the track dimensions.');
});
$('first-start').addEventListener('click', () => { if (state?.starts.length) act('click', ...state.starts[0]); });
$('pause').addEventListener('click', () => { paused = !paused; render(); schedule(); });
$('step').addEventListener('click', () => act('tick'));
$('speed').addEventListener('change', schedule);
$('fit').addEventListener('click', () => board.fit());
$('focus-car').addEventListener('click', () => board.focus());
$('zoom-in').addEventListener('click', () => board.zoom(1.4));
$('zoom-out').addEventListener('click', () => board.zoom(1 / 1.4));
$('stop-work').addEventListener('click', () => {
  if (!engine || !window.confirm('Stop this race? Current race progress will be discarded.')) return;
  ++generation; clearTimeout(timer); engine.destroy(); engine = null;
  busy = false; polling = false; failed = false; state = null; preparation = null;
  activity.hide(); document.body.classList.remove('loading'); document.body.dataset.phase = 'STOPPED';
  document.querySelector('.decision').setAttribute('aria-busy', 'false');
  window.removeEventListener('beforeunload', warnBeforeLeave);
  for (const button of document.querySelectorAll('.pitwall button')) button.disabled = true;
  $('moves').hidden = true; $('placement').hidden = true; $('confirm').hidden = true; $('ok').hidden = true;
  $('phase').textContent = 'Race stopped'; $('race-meta').textContent = '';
  $('export').disabled = true; $('more-export').disabled = true; $('driver').textContent = 'Race stopped';
  $('status').textContent = 'Choose a new race to start again.';
  $('setup').showModal(); preview.fit();
});
$('new-race').addEventListener('click', () => { clearTimeout(timer); $('header-more').open = false; $('setup').showModal(); preview.fit(); });
$('finish-new').addEventListener('click', () => $('new-race').click());
$('close-setup').addEventListener('click', () => $('setup').close());
$('setup').addEventListener('close', schedule);
$('help').addEventListener('click', () => { clearTimeout(timer); $('instructions').showModal(); });
$('close-help').addEventListener('click', () => $('instructions').close());
$('instructions').addEventListener('close', schedule);
$('install').addEventListener('click', () => { clearTimeout(timer); $('header-more').open = false; $('installation').showModal(); });
$('more-install').addEventListener('click', () => $('install').click());
$('more-export').addEventListener('click', () => { $('header-more').open = false; $('export').click(); });
$('finish-export').addEventListener('click', () => $('export').click());
$('close-install').addEventListener('click', () => $('installation').close());
$('installation').addEventListener('close', schedule);
document.addEventListener('visibilitychange', schedule);
window.addEventListener('pagehide', () => { clearTimeout(timer); activity.hide(); engine?.destroy(); spare?.destroy(); spare = null; });
window.addEventListener('pageshow', event => { if (event.persisted) { engine = null; failed = true; notice('The engine was closed when you left this page. Start a new race.'); render(); } });
window.addEventListener('keydown', e => {
  if (e.repeat || e.ctrlKey || e.altKey || e.metaKey || modalOpen() || e.target.isContentEditable || /^(INPUT|SELECT|TEXTAREA)$/.test(e.target.tagName)) return;
  // Preserve native activation of focused buttons, links and menus (the More
  // menu's summary), not letter shortcuts.
  if ((e.key === 'Enter' || e.key === ' ') && e.target.closest('button, a, summary') && !e.target.closest('#moves')) return;
  // A focused direction takes Space and Enter as its own: they select it, and
  // Enter on the selected direction confirms. The shortcut map sent Space to
  // the coast and Enter to the old selection (review, 2026-09-28).
  const direction = e.target.closest('#moves button');
  if ((e.key === 'Enter' || e.key === ' ') && direction) {
    e.preventDefault();
    if (!human()) return;
    const index = Number(direction.dataset.index);
    if (e.key === 'Enter' && state?.selected === index) $('confirm').click();
    else act('preview', index);
    return;
  }
  const map = {q:0,w:1,e:2,a:3,s:4,d:5,z:6,x:7,c:8,ArrowUp:1,ArrowLeft:3,ArrowRight:5,ArrowDown:7,' ':4};
  const keypad = {Numpad7:0,Numpad8:1,Numpad9:2,Numpad4:3,Numpad5:4,Numpad6:5,Numpad1:6,Numpad2:7,Numpad3:8};
  const index = keypad[e.code] ?? map[e.key.length === 1 ? e.key.toLowerCase() : e.key];
  if (index !== undefined && human()) { e.preventDefault(); act('preview', index); }
  else if (e.key === 'Enter') { e.preventDefault(); if (human()) $('confirm').click(); else if (!$('ok').hidden) $('ok').click(); }
  else if (e.key.toLowerCase() === 'u') { e.preventDefault(); $('undo').click(); }
});
$('export').addEventListener('click', async () => {
  if (!engine || busy || failed) return;
  const current = engine, token = generation;
  busy = true; operation = 'log'; clearTimeout(timer); render();
  try {
    const text = await current.call('log');
    if (token !== generation) return;
    const url = URL.createObjectURL(new Blob([text], {type: 'text/plain;charset=utf-8'}));
    const a = document.createElement('a'); a.href = url; a.download = 'theoretical-racing.log'; document.body.append(a); a.click(); a.remove();
    setTimeout(() => URL.revokeObjectURL(url), 10_000);
  } catch (e) { if (token === generation && e.name !== 'AbortError') notice(e.message); }
  finally { if (current === engine) { busy = false; render(); schedule(); } }
});
function readRoster() {
  for (const [i, row] of [...$('roster').children].entries()) {
    roster[i] = {name: row.querySelector('[data-name]').value, kind: row.querySelector('select').value, color: row.querySelector('[type=color]').value};
  }
}
function drawRoster() {
  readRoster();
  const count = Math.max(1, Math.min(9, Number($('player-count').value) || 1));
  $('roster').replaceChildren(...roster.slice(0, count).map((p, i) => {
    const row = document.createElement('div'); row.className = 'roster-row';
    const n = document.createElement('span'); n.textContent = String(i + 1).padStart(2, '0');
    const name = document.createElement('input'); name.value = p.name; name.maxLength = 40; name.dataset.name = ''; name.setAttribute('aria-label', `Driver ${i + 1} name`);
    const kind = document.createElement('select'); kind.setAttribute('aria-label', `Driver ${i + 1} type`);
    for (const [value, label] of [['HUMAN', 'Human'], ['AI1', 'AI1'], ['AI2', 'AI2']]) kind.add(new Option(label, value));
    kind.value = p.kind;
    const color = document.createElement('input'); color.type = 'color'; color.value = p.color; color.setAttribute('aria-label', `Driver ${i + 1} colour`);
    row.append(n, name, kind, color); return row;
  }));
}
$('player-count').addEventListener('input', drawRoster);
function validDimension(id, fallback) {
  const value = $(id).valueAsNumber;
  return Number.isInteger(value) && value >= 2 && value <= 500 ? value : fallback;
}
function updateTrack() {
  const t = catalog.find(t => t.id === $('track').value);
  $('custom-size').hidden = Boolean(t);
  $('cols').disabled = Boolean(t); $('rows').disabled = Boolean(t);
  const drawing = {cols: validDimension('cols', 86), rows: validDimension('rows', 48)};
  preview.set(t ?? drawing); preview.fit();
  $('track-info').textContent = t ? `${t.cols} × ${t.rows} grid · ${t.left.length + t.right.length} original border points${t.lapClosable ? ' · loop circuit' : ''}` : 'Draw both borders on the grid after starting.';
}
$('track').addEventListener('change', updateTrack);
$('cols').addEventListener('input', updateTrack); $('rows').addEventListener('input', updateTrack);
const property = value => String(value).replace(/\\/g, '\\\\').replace(/\n/g, '\\n').replace(/\r/g, '\\r').replace(/\t/g, '\\t').replace(/ /g, '\\ ');
$('setup-form').addEventListener('submit', async e => {
  e.preventDefault();
  if (!$('setup-form').reportValidity()) return;
  const seed = $('seed').value.trim();
  try { if (seed && (!/^-?\d+$/.test(seed) || BigInt(seed) < -(2n ** 63n) || BigInt(seed) > 2n ** 63n - 1n)) throw new Error(); }
  catch { $('setup-error').textContent = 'The seed must be a signed 64-bit integer, or left blank.'; return; }
  readRoster();
  const count = Number($('player-count').value), track = $('track').value;
  const config = {aiStartPlacement: $('ai-start-policy').value, nPlayers: count, laps: Number($('laps').value), gameX: validDimension('cols', 86), gameY: validDimension('rows', 48)};
  if (state && state.phase !== 'FINISHED' && !window.confirm('Replace the current race? Its progress is not saved.')) return;
  roster.slice(0, count).forEach((p, i) => {
    config[`player${i + 1}Name`] = p.name || `Player ${i + 1}`;
    config[`player${i + 1}Kind`] = p.kind;
    config[`player${i + 1}Color`] = [1, 3, 5].map(j => parseInt(p.color.slice(j, j + 2), 16)).join(' ');
  });
  try { localStorage.setItem('theoretical-racing-setup-v1', JSON.stringify({aiStartPlacement: config.aiStartPlacement, track, count, laps: config.laps, cols: config.gameX, rows: config.gameY, seed, roster})); } catch { /* Private browsing must not prevent play. */ }
  clearTimeout(timer); engine?.destroy();
  const token = ++generation;
  $('moves').hidden = true; $('placement').hidden = true; $('ok').hidden = true; $('confirm').hidden = true;
  $('telemetry').textContent = ''; $('standings').replaceChildren(); $('move-detail').textContent = 'Preparing the original engine…';
  document.body.classList.remove('loading');
  document.querySelector('.decision').classList.remove('driving', 'finished');
  busy = true; polling = false; failed = false; state = null; paused = false;
  operation = 'create'; preparation = null; bootStatus = 'Loading the Java runtime…'; activity.hide();
  $('setup-error').textContent = ''; $('setup').close(); notice();
  raceName = catalog.find(t => t.id === track)?.name ?? 'Your circuit'; $('track-title').textContent = raceName;
  board.set(catalog.find(t => t.id === track) ?? {cols: config.gameX, rows: config.gameY}); board.fit();
  $('driver').textContent = 'Preparing your race'; $('status').textContent = 'Loading the Java runtime…';
  $('phase').textContent = 'Preparing the engine'; document.body.dataset.phase = 'LOADING';
  for (const button of document.querySelectorAll('.pitwall button')) button.disabled = true;
  $('export').disabled = true; $('more-export').disabled = true; document.body.dataset.turn = '0';
  const listener = (text, progress) => {
    if (token !== generation) return;
    if (typeof progress?.stalled === 'boolean') { activity.setStalled(progress.stalled); return; }
    if (progress?.failure) { failed = true; notice(progress.failure); render(); return; }
    if (text) { bootStatus = text; $('status').textContent = text; }
    if (progress) preparation = progress;
    renderWork();
  };
  const current = spare?.adopt(listener) ?? new Engine(listener);
  spare = null;
  engine = current;
  renderWork();
  try {
    const properties = Object.entries(config).map(([k, v]) => `${k}=${property(v)}`).join('\n');
    const next = await current.call('create', track, properties, seed);
    if (token !== generation) return;
    accept(next);
  } catch (error) {
    if (token === generation && error.name !== 'AbortError') {
      failed = true; $('status').textContent = 'The engine could not start.'; notice(error.message); current.destroy();
    }
  } finally { if (token === generation) { busy = false; render(); schedule(); } }
});
async function init() {
  if (!/^https?:$/.test(location.protocol)) throw new Error('Serve this app over HTTP or HTTPS, not by opening index.html as a file.');
  const response = await fetch(new URL('./tracks.json?v=0', import.meta.url));
  if (!response.ok) throw new Error('Track catalogue is missing. Run web/build.sh and serve web/dist.');
  catalog = await response.json();
  $('track').replaceChildren(...catalog.map(t => new Option(t.name, t.id)), new Option('Draw a custom circuit', ''));
  $('track').value = 'silverstone';
  try {
    const saved = JSON.parse(localStorage.getItem('theoretical-racing-setup-v1'));
    if (saved && Array.isArray(saved.roster) && saved.roster.length === 9) {
      roster = roster.map((p, i) => {
        const r = saved.roster[i];
        return r && typeof r.name === 'string' && ['HUMAN', 'AI1', 'AI2'].includes(r.kind) && /^#[0-9a-f]{6}$/i.test(r.color) ? {...r, name: r.name.slice(0, 40)} : p;
      });
      if (catalog.some(t => t.id === saved.track) || saved.track === '') $('track').value = saved.track;
      if (Number.isInteger(saved.count) && saved.count >= 1 && saved.count <= 9) $('player-count').value = saved.count;
      if (Number.isInteger(saved.laps) && saved.laps >= 1 && saved.laps <= 99) $('laps').value = saved.laps;
      for (const id of ['cols', 'rows']) {
        if (Number.isInteger(saved[id]) && saved[id] >= 2 && saved[id] <= 500) $(id).value = saved[id];
      }
      if (typeof saved.seed === 'string') $('seed').value = saved.seed.slice(0, 20);
      if (['informed', 'legacy'].includes(saved.aiStartPlacement)) $('ai-start-policy').value = saved.aiStartPlacement;
      if ($('ai-start-policy').value === 'legacy') document.querySelector('.advanced-setup').open = true;
    }
  } catch { /* Invalid or inaccessible settings are ignored. */ }
  $('track').disabled = false; $('start').disabled = false;
  drawRoster(); updateTrack();
  board.set(catalog.find(t => t.id === $('track').value) ?? {cols: 86, rows: 48});
  $('setup').showModal();
  if (!navigator.connection?.saveData) spare = new Engine();
}
init().catch(error => { notice(error.message); $('setup-error').textContent = error.message; });
