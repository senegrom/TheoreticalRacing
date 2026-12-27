/** The page without a network, and its way to a newer version. The service worker (sw.js) keeps one version of the page. A page
 *  changes over to it as its next race starts (app.js): no race in progress is touched, and none waits for the network. Without a
 *  service worker a page stays what it is until it is loaded again. */
export class Offline {
  /** `version`: this page's own. `onStored` hears which version is stored whole, 0 for none; `newer` says whether that one is newer than
   *  the page. */
  constructor(version, onStored) {
    this.newer = false;
    this.workers = navigator.serviceWorker; // none where it is switched off or the page came over plain HTTP
    if (!this.workers) return;
    this.workers.onmessage = ({data: stored}) => { this.newer = stored > version; onStored(stored); };
    this.look();
  }
  /** Asks the service worker which version it keeps, and to look for a newer one. The browser does that by itself only now and then,
   *  and a page can stay open for days. */
  async look() {
    if (!this.workers) return;
    const registering = this.workers.register('./sw.js', {updateViaCache: 'none'}).catch(() => {}); // It could not be installed? Another time.
    // When the browser has thrown everything away meanwhile, `ready` still gives what was there before, without a worker.
    const worker = (await this.workers.ready).active ?? (await registering)?.active;
    if (worker?.state === 'activated') worker.postMessage('look'); // Another one is just taking over: it will say so.
  }
}

/** Until the page had this engine, a Java runtime kept files in the browser: maps and the last race's log. They go.
 *  Other pages of this origin can have files in the same database: those stay. */
export async function forgetJava() {
  const name = 'cjFS_/files/', ours = ['/theoretical-racing', '/.theoreticRacing'];
  if (!(await indexedDB.databases()).some(database => database.name === name)) return; // Opening it would make it.
  const opening = indexedDB.open(name);
  opening.onsuccess = () => {
    const database = opening.result;
    if (!database.objectStoreNames.contains('files')) { database.close(); return; }
    const files = database.transaction('files', 'readwrite').objectStore('files');
    for (const folder of ours) {
      files.delete(folder);
      files.delete(IDBKeyRange.bound(`${folder}/`, `${folder}0`, false, true)); // 0 follows / in the alphabet: all that the folder holds
    }
    files.get('').onsuccess = ({target: {result: root}}) => { if (root) files.put({...root, contents: root.contents.filter(name => !ours.includes(name))}, ''); };
    database.close(); // once this is done
  };
}
