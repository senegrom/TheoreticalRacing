/** The worker's script and the engine (race.wasm) lie in the page (web/scripts/one_file.py); every race takes them from there. */
const part = id => document.getElementById(id).textContent;
let script = '', module = null;
async function unpacked() {
  if (!globalThis.WebAssembly) throw new Error('The race engine needs WebAssembly, and it is switched off in this browser. On an iPhone or iPad Lockdown Mode does that; it can be turned off for single sites.');
  if (!globalThis.DecompressionStream || !WebAssembly.validate(new Uint8Array([0, 97, 115, 109, 1, 0, 0, 0, 1, 5, 1, 96, 0, 1, 123, 3, 2, 1, 0, 10, 10, 1, 8, 0, 65, 0, 253, 15, 253, 98, 11])))
    throw new Error('The race engine needs a newer browser: Safari 16.4, Chrome 92, Firefox 114 or later.');
  const packed = new Blob([Uint8Array.from(atob(part('engine')), letter => letter.charCodeAt(0))]);
  return new Response(packed.stream().pipeThrough(new DecompressionStream('gzip'))).arrayBuffer();
}
/** One worker with an engine of its own per race. Watchdogs warn about silence, never discard a race. */
export class Engine {
  constructor(onStatus = () => {}) {
    this.next = 1;
    this.pending = new Map();
    this.snapshotState = null;
    this.dead = false;
    this.booting = true;
    this.stalled = false;
    this.lastStatus = '';
    this.lastProgress = '';
    this.onStatus = onStatus;
    this.ready = new Promise((resolve, reject) => {
      this.resolveReady = resolve;
      this.rejectReady = reject;
    });
    this.prepared = new Promise((resolve, reject) => {
      this.resolvePrepared = resolve;
      this.rejectPrepared = reject;
    });
    for (const promise of [this.ready, this.prepared]) promise.catch(() => {});
    this.armBoot();
    try {
      script ||= URL.createObjectURL(new Blob([part('worker')], {type: 'text/javascript'}));
      this.worker = new Worker(script, {name: 'race-engine'});
      this.worker.onmessage = ({data: message}) => {
        if (this.dead || !message || message.scope !== 'theoretical-racing') return;
        if (message.fatal) { this.fail(new Error(message.fatal)); return; }
        // The same report once more is no evidence that the work advances.
        const signature = message.progress && JSON.stringify(message.progress);
        const changedStatus = typeof message.status === 'string' && message.status && message.status !== this.lastStatus;
        const changedProgress = signature && signature !== this.lastProgress;
        if (changedStatus) this.lastStatus = message.status;
        if (changedProgress) this.lastProgress = signature;
        if (changedStatus || changedProgress) this.noteActivity();
        if (message.progress?.complete) this.resolvePrepared(true);
        if (message.status || message.progress) this.onStatus(message.status, message.progress);
        if (message.ready) {
          this.booting = false;
          clearTimeout(this.bootTimer);
          this.setStalled(false);
          this.resolveReady();
        }
        const request = this.pending.get(message.id);
        if (request) {
          clearTimeout(request.timer);
          this.pending.delete(message.id);
          this.noteActivity();
          if (!this.booting && this.pending.size === 0) this.setStalled(false);
          if (message.error) request.reject(new Error(message.error));
          else {
            try { request.resolve(this.mergeSnapshot(message.result)); }
            catch (error) { request.reject(error); }
          }
        }
      };
      this.worker.onerror = event => {
        event.preventDefault();
        this.fail(new Error(event.message || 'The race engine could not be loaded or stopped unexpectedly.'));
      };
      this.worker.onmessageerror = () => this.fail(new Error('The race engine returned an unreadable response.'));
      // Not in the worker: WebKit 26.0 can crash when it ends a worker that is unpacking.
      (module ??= unpacked()).then(bytes => this.worker.postMessage({scope: 'theoretical-racing', engine: bytes}), error => this.fail(error));
    } catch (error) { this.fail(error); }
  }
  /** Give an engine that loaded ahead of its race that race's listener; null if it failed or hung meanwhile. */
  adopt(onStatus) {
    if (this.booting && this.stalled) this.destroy(); // three silent minutes: a new worker starts afresh
    if (this.dead) return null;
    this.onStatus = onStatus;
    this.noteActivity();
    if (this.booting && this.lastStatus) onStatus(this.lastStatus);
    return this;
  }
  /** Do the maps of the course get ready within so many milliseconds? Fails with the engine. */
  soon(ms) { return Promise.race([this.prepared, new Promise(resolve => setTimeout(() => resolve(false), ms))]); }
  armBoot() {
    clearTimeout(this.bootTimer);
    if (this.booting && !this.dead) this.bootTimer = setTimeout(() => this.setStalled(true), 180_000);
  }
  armRequest(request) {
    clearTimeout(request.timer);
    request.timer = setTimeout(() => this.setStalled(true), 300_000);
  }
  setStalled(value) {
    if (this.dead || this.stalled === value) return;
    this.stalled = value;
    this.onStatus('', {stalled: value});
  }
  noteActivity() {
    if (this.dead) return;
    this.setStalled(false);
    this.armBoot();
    for (const request of this.pending.values()) this.armRequest(request);
  }
  keepWaiting() {
    // User consent extends monitoring, not a search budget or the game rules.
    this.noteActivity();
  }
  async call(method, ...args) {
    await this.ready;
    if (this.dead) throw this.error ?? new DOMException('Race closed', 'AbortError');
    const id = this.next++;
    return new Promise((resolve, reject) => {
      const request = {resolve, reject, method};
      this.pending.set(id, request);
      this.armRequest(request);
      try { this.worker.postMessage({scope: 'theoretical-racing', id, method, args}); }
      catch (error) { this.fail(error); }
    });
  }
  mergeSnapshot(result) {
    if (!result || typeof result !== 'object' || !result._snapshot) return result;
    if (result._snapshot === 'full') {
      const next = {...result, __revision: result._revision};
      delete next._snapshot; delete next._revision;
      this.snapshotState = next;
      return next;
    }
    if (result._snapshot !== 'delta' || !this.snapshotState || result._base !== this.snapshotState.__revision)
      throw new Error('The state of the race lost synchronization. Start a new race to recover.');
    const next = {...this.snapshotState, ...(result.set || {}), __revision: result._revision};
    if (result.geometry) Object.assign(next, result.geometry);
    if (result.players) {
      next.players = this.snapshotState.players.slice();
      for (const patch of result.players) {
        const old = this.snapshotState.players[patch.index];
        if (!old) throw new Error('Invalid player state delta');
        const player = {...old, ...(patch.set || {})};
        if (patch.history) player.history = patch.history;
        else if (patch.historyAppend) player.history = [...old.history, ...patch.historyAppend];
        next.players[patch.index] = player;
      }
    }
    this.snapshotState = next;
    return next;
  }
  fail(error) {
    if (this.dead) return;
    this.error = error;
    this.close(error);
    this.onStatus('', {failure: error.message});
  }
  close(error) {
    this.dead = true;
    this.rejectReady(error);
    this.rejectPrepared(error);
    clearTimeout(this.bootTimer);
    for (const request of this.pending.values()) {
      clearTimeout(request.timer);
      request.reject(error);
    }
    this.pending.clear();
    this.worker?.terminate();
  }
  destroy() {
    if (!this.dead) this.close(new DOMException('Race closed', 'AbortError'));
  }
}
