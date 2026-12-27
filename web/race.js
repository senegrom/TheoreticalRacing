/** The race engine: one WebAssembly file built from blood/ (web/scripts/engine_module.py). It asks its host for nothing and
 *  holds one race; the next race gets a new one. */
export async function load(bytes) {
  const {instance} = await WebAssembly.instantiate(bytes), e = instance.exports;
  e.__wasm_call_ctors?.();
  // The module's memory grows by small steps, and Safari copies the whole of it each time. So it grows once, by what nearly every
  // course needs, and the module has it back. (0: this device has less. Then it goes by steps after all.)
  const most = 128 << 20, start = e.blood_alloc(most, 16);
  if (start) e.blood_free(start, most);
  const engine = e.engine_new(); // the race lives in the module's memory; this number names it
  const encoder = new TextEncoder(), decoder = new TextDecoder();
  const room = length => {
    const at = e.blood_alloc(length, 16) >>> 0;
    if (!at) throw new Error('The race engine ran out of memory.');
    return at;
  };
  // Views on the memory are made anew each time: they die when it grows.
  const view = (at, length) => new Uint8Array(e.memory.buffer, at, length);
  return {
    /** A method of blood/bridge.blood with its arguments. Throws what the engine refuses; after a WebAssembly.RuntimeError the race is lost. */
    call(method, ...args) {
      const request = encoder.encode(JSON.stringify([method, ...args]));
      const at = room(request.length);
      view(at, request.length).set(request);
      const length = e.engine_call(engine, at, request.length) >>> 0;
      e.blood_free(at, request.length);
      const out = room(length);
      e.engine_answer(engine, out, length);
      const answer = JSON.parse(decoder.decode(view(out, length)));
      e.blood_free(out, length);
      if ('error' in answer) throw new Error(answer.error);
      return answer.result;
    }
  };
}
