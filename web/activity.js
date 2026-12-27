/** Live regions re-announce on every write, even of the same words: write only
 *  a change (review, 2026-09-29). */
export function setText(element, text) {
  if (element.textContent !== text) element.textContent = text;
}
// What the engine works out before a race, in the order of its reports (blood/field.blood). For people alone the first three will
// do; only a course with laps has the fifth.
const STAGES = [
  ['Engine', 'Load the race engine'],
  ['Course', 'Check the borders, the starting grid, the finish and the checkpoints'],
  ['Ways round', 'Every legal move from every cell of the road, and how far it is from there to the finish'],
  ['Road ahead', 'Where an AI car can still brake and keeps a way out'],
  ['Whole race', 'The fewest moves to the end of the race from everywhere: what the AI cars race by'],
  ['Starting cells', 'What every starting cell and every first move from it is worth'],
];
/** Most courses are ready before anyone could read a list of stages: only longer work shows one. */
const LIST_AFTER_MS = 400;
/** The slot that says what the engine is doing. It keeps its place and its size during the whole race. */
export class Activity {
  constructor(root) {
    this.root = root;
    this.label = root.querySelector('[data-work-label]');
    this.detail = root.querySelector('[data-work-detail]');
    this.elapsed = root.querySelector('[data-work-elapsed]');
    this.slow = root.querySelector('[data-work-slow]');
    this.bar = root.querySelector('[data-work-progress]');
    this.warning = root.querySelector('[data-work-stalled]');
    this.continueButton = root.querySelector('#keep-waiting');
    this.preparation = root.querySelector('[data-preparation]');
    this.stageBar = root.querySelector('[data-preparation-progress]');
    this.stageSummary = root.querySelector('[data-preparation-summary]');
    this.stageList = root.querySelector('[data-preparation-stages]');
    this.key = ''; this.stage = 0; this.stages = STAGES.length; this.reveal = 0;
  }
  /** `progress`: the engine's last report on the maps. Once shown, the list stays until the race begins. */
  setPreparation(visible, progress = null) {
    if (!visible || !progress) { clearTimeout(this.reveal); this.reveal = 0; this.preparation.hidden = true; return; }
    if (progress.stages <= STAGES.length) this.stages = progress.stages;
    if (Number.isInteger(progress.stage)) this.stage = Math.max(this.stage, Math.min(this.stages, progress.stage));
    if (progress.complete) this.stage = this.stages;
    const ready = this.stage === this.stages, plan = this.stages === STAGES.length - 1 ? STAGES.filter((_, i) => i !== 4) : STAGES.slice(0, this.stages);
    this.stageBar.max = this.stages;
    this.stageBar.value = this.stage;
    this.stageBar.setAttribute('aria-label', `Preparation: ${this.stage} of ${this.stages} stages done; not a time estimate`);
    setText(this.stageSummary, ready ? 'All preparation stages ready' : `${this.stage} / ${this.stages} stages complete`);
    if (this.stageList.children.length !== this.stages) {
      this.stageList.replaceChildren(...plan.map(([name, description]) => {
        const item = document.createElement('li'); item.textContent = name; item.title = description; return item;
      }));
    }
    for (const [i, item] of [...this.stageList.children].entries()) {
      const status = i < this.stage ? 'complete' : i === this.stage ? 'current' : 'pending';
      item.dataset.state = status;
      item.setAttribute('aria-label', `${plan[i][0]}: ${status}`);
    }
    if (ready) clearTimeout(this.reveal);
    else if (!this.reveal) this.reveal = setTimeout(() => { this.preparation.hidden = false; }, LIST_AFTER_MS);
  }
  show(key, label, detail) {
    if (this.key !== key || !this.active) {
      this.key = key;
      this.started = performance.now();
      clearInterval(this.timer);
      this.timer = setInterval(() => this.clock(), 250);
    }
    this.active = true;
    this.root.hidden = false;
    this.root.dataset.active = 'true';
    setText(this.label, label);
    this.label.title = label;
    // How much work is left is not known: the bar says only that something is going on.
    this.bar.removeAttribute('value');
    this.bar.setAttribute('aria-label', detail);
    setText(this.detail, detail);
    this.detail.title = detail;
    this.clock();
  }
  /** Keep the slot and controls mounted between operations: no display toggling. */
  idle(label, detail = '') {
    this.active = false; this.key = ''; clearInterval(this.timer);
    this.root.hidden = false; this.root.dataset.active = 'false';
    setText(this.label, label); this.label.title = label;
    setText(this.detail, detail); this.detail.title = detail;
    this.elapsed.textContent = ''; this.elapsed.removeAttribute('title');
    this.bar.value = 1; this.bar.setAttribute('aria-label', 'No calculation pending');
    this.slow.hidden = true;
    this.setStalled(false);
  }
  setStalled(stalled) {
    this.stalled = stalled;
    this.warning.hidden = !stalled;
    this.continueButton.hidden = !stalled;
    this.root.dataset.stalled = String(stalled);
    if (this.active) this.clock();
  }
  clock() {
    const seconds = Math.floor((performance.now() - this.started) / 1000);
    setText(this.elapsed, seconds < 1 ? '' : seconds < 60 ? `${seconds}s` : `${Math.floor(seconds / 60)}m ${seconds % 60}s`);
    this.elapsed.title = `${seconds} seconds elapsed`;
    this.slow.hidden = seconds < 15 || this.stalled;
  }
  hide() {
    this.active = false; this.setStalled(false);
    this.key = ''; this.stage = 0; this.stages = STAGES.length;
    this.setPreparation(false);
    clearInterval(this.timer);
    this.root.hidden = true;
  }
}
