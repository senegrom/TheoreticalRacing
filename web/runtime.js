import {load} from './race.js';
// Dedicated worker: the race engine with one race. First {engine} in and {ready} out, then {id, method, args} in, {id, result} or
// {id, error} out; {status}, {progress} and {fatal} on the way (engine.js).
const send = message => self.postMessage({scope: 'theoretical-racing', ...message});
const describe = error => error instanceof WebAssembly.RuntimeError ? 'The race engine failed or ran out of memory.' : String(error?.message ?? error);
const METHODS = new Set(['create', 'tick', 'click', 'ok', 'undo', 'preview', 'move', 'snapshot', 'log']);

let engine = null, preparing = false;

/** The maps of a course are worked out one step after the other, each announced, with room for messages in between. */
const turn = new MessageChannel();
function report({ready, progress}) {
  send({progress: {...progress, kind: 'preparation'}});
  preparing = !ready;
  if (preparing) turn.port2.postMessage(0);
}
turn.port1.onmessage = () => {
  try { report(engine.prepare()); } catch (error) { send({fatal: describe(error)}); }
};

function answer({id, method, args}) {
  try {
    if (!METHODS.has(method) || !Array.isArray(args)) throw new Error('Invalid engine request');
    const result = engine.call(method, ...args);
    send({id, result});
    // A finished course needs its maps: a given one at once, a drawn one after its second border.
    if (!preparing && (result.ready ?? result.set?.ready) === false) report(engine.call('readiness'));
  } catch (error) { send({id, error: describe(error)}); }
}

send({status: 'Loading the race engine…'});
self.addEventListener('message', ({data: message}) => {
  if (message?.scope !== 'theoretical-racing') return;
  if (message.engine) load(message.engine).then(loaded => { engine = loaded; send({ready: true}); }, error => send({fatal: describe(error)}));
  else if (Number.isSafeInteger(message.id) && message.id > 0) answer(message);
});
