/** Room for a race over so many laps besides its maps, for Undo, the log and every car's way: nine cars take about 79 MB over 99 laps of
 *  the Nordschleife, the longest lap of the bundled courses. A power of two: so the memory seldom grows when we ask for it after each lap. */
const rest = laps => 2 ** Math.ceil(Math.log2(8 + laps) + 20);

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
  /** Is that room free, in so many eighths, and one piece besides? */
  const isRoom = (laps, eighths, besides) => {
    const pieces = Array(eighths).fill(rest(laps) / 8);
    if (besides) pieces.unshift(besides);
    const taken = pieces.map(length => e.blood_alloc(length, 16));
    taken.forEach((at, i) => { if (at) e.blood_free(at, pieces[i]); });
    return !taken.includes(0);
  };
  let fitting = 0; // so many laps of the course work, as far as the maps are worked out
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
    },
    /** Does the next step of the work on the maps. They take nearly all the memory of a race: an engine that breaks down here has
     *  most likely run out of it. The race map gets one lap a step, so we can tell how many laps work: the last ones that left
     *  room for a race. Where a race over them would first need a list more, its memory lies otherwise in the end: so there we ask
     *  for half as much again. */
    prepare() {
      try {
        const answer = this.call('prepare'), {laps, toCome, besides} = answer.progress;
        if (toCome && laps && isRoom(laps, besides ? 12 : 8, besides)) fitting = laps;
        if (!toCome && laps && !isRoom(laps, 8, 0)) throw new WebAssembly.RuntimeError('No memory is left for the race.');
        return answer;
      } catch (error) {
        if (!(error instanceof WebAssembly.RuntimeError)) throw error;
        console.error(error);
        throw new Error(!fitting ? 'The maps of this course could not be worked out, most likely for want of memory. Choose a smaller course, or draw a narrower road.'
          : `This course is too large for so many laps in this browser. ${fitting === 1 ? 'One lap still works' : `${fitting} laps still work`}. Choose fewer laps, or a smaller course.`);
      }
    }
  };
}
