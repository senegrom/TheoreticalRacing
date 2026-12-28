#!/usr/bin/env python3
"""The page without a network, and its way from one version to the next, in a real browser.

The host here is as GitHub Pages is: a cache on the way keeps one copy of each file for ten minutes, whatever the query or the
request says, and each has a clock of its own. The test says which copies outlive a release. Whatever they are, the page races at
once and on one version, never on an older one than before, and no race in progress is lost.
"""
import argparse
import hashlib
from http.server import BaseHTTPRequestHandler
import json
from pathlib import Path
import re
import shutil
import sys
import tempfile
import threading
import time
from urllib.parse import urlsplit

from playwright.sync_api import sync_playwright

WEB = Path(__file__).resolve().parents[1]
sys.path[:0] = [str(WEB), str(WEB / 'scripts')]
from serve import SiteHandler, SiteServer  # noqa: E402
import site_artifact  # noqa: E402

READY = 'document.body.dataset.phase === "PLACEPLAYERS" && !document.querySelector("#ok").disabled && !document.querySelector("#ok").hidden'
NOTICE = 'document.querySelector("#notice-text").textContent'


class Host:
    """The public site for one browser, under /TheoreticalRacing/."""

    def __init__(self):
        self.folder, self.server, self.port = None, None, 0
        self.copies = {}  # what the cache on the way has: name -> content, None for a file that was not there
        self.broken = set()  # files that the site cannot send
        self.cut = 0  # The page stops half way, and after so many seconds the connection ends.
        self.asked = []  # every request; for the message when a test fails, too

    def read(self, name):
        return (self.folder / name).read_bytes() if (self.folder / name).is_file() else None

    def release(self, folder, still_old=()):
        """A new version. Of the copies on the way only these have not reached their ten minutes."""
        self.copies = {name: self.read(name) for name in still_old}
        self.folder = folder

    def answer(self, handler):
        name = urlsplit(handler.path).path.removeprefix('/TheoreticalRacing/') or 'index.html'
        self.asked.append(name)
        body = b'<!doctype html><title>Another app</title>' if name == '/elsewhere' else self.copies.setdefault(name, self.read(name))
        if body is None or name in self.broken:
            handler.send_error(404 if body is None else 503)
            return
        tag = f'"{hashlib.sha256(body).hexdigest()[:20]}"'
        fresh = handler.headers.get('If-None-Match') == tag
        handler.send_response(304 if fresh else 200)
        kind = SiteHandler.extensions_map.get(Path(name).suffix, 'text/html' if name in ('index.html', '/elsewhere') else 'text/plain')
        for header, value in [('ETag', tag), ('Cache-Control', 'max-age=600'), ('Content-Type', kind), ('Content-Length', '0' if fresh else str(len(body)))]:
            handler.send_header(header, value)
        handler.end_headers()
        if not fresh:
            handler.wfile.write(body[:len(body) // 2] if self.cut else body)
        if self.cut:
            time.sleep(self.cut)

    def up(self):
        host = self

        class Handler(BaseHTTPRequestHandler):
            def do_GET(self):
                try:
                    host.answer(self)
                except ConnectionError:
                    pass  # the page has gone

            def log_message(self, *args):
                pass
        self.server = SiteServer(('127.0.0.1', self.port), Handler)
        self.port = self.server.server_port
        threading.Thread(target=self.server.serve_forever, daemon=True).start()

    def down(self):
        self.server.shutdown()
        self.server.server_close()

    @property
    def url(self):
        return f'http://127.0.0.1:{self.port}/TheoreticalRacing/'


def version(folder, number):
    """The built site as a later commit would build it. It says its number on the grid."""
    shutil.copytree(WEB / 'dist', folder)
    page = folder / 'index.html'
    text = page.read_text(encoding='utf-8')
    assert text.count("'Track maps ready'") == 1
    page.write_text(text.replace("'Track maps ready'", f"'Track maps ready, version {number}'"), encoding='utf-8')
    site_artifact.seal(folder, hashlib.sha1(bytes([number])).hexdigest(), 'senegrom/TheoreticalRacing', number)
    return folder


def runs(page):
    """The version that a page is."""
    return int(page.locator('meta[name=version]').get_attribute('content'))


def stores(page):
    return page.evaluate("caches.keys().then(names => names.filter(name => name.startsWith('theoretical-racing')))")


def stored(page, host, number):
    """Waits until the service worker keeps this version, and it alone, and the page knows it."""
    words = 'A newer version is stored' if number > runs(page) else 'everything it needs'
    deadline = time.monotonic() + 30
    while stores(page) != [f'theoretical-racing {number}'] or words not in page.locator('#offline-state').text_content():
        assert time.monotonic() < deadline, f'version {number} was not stored: {stores(page)}, {host.asked[-14:]}'
        page.wait_for_timeout(100)


def opened(context, host, errors):
    page = context.new_page()
    page.set_default_timeout(30_000)
    page.on('pageerror', lambda error: errors.append(str(error)))
    page.on('dialog', lambda dialog: dialog.accept())
    page.goto(host.url)
    page.wait_for_function('document.body.dataset.started')
    return page


def think_of_a_race(page):
    """Now the page asks for a newer version."""
    if page.locator('#setup').evaluate('(dialog) => dialog.open'):
        page.locator('#close-setup').click()
    page.locator('#new-race').click()


def ask_in_vain(page, host):
    """The same, while the site has nothing better to give."""
    asked, deadline = host.asked.count('sw.js'), time.monotonic() + 30
    think_of_a_race(page)
    while host.asked.count('sw.js') == asked:
        assert time.monotonic() < deadline, 'nobody asked for a newer version'
        page.wait_for_timeout(50)
    page.wait_for_timeout(500)  # The answer has time to do something wrong.


def grid(page, course, laps='1', people=0):
    """A race of two on this course, up to the finished grid."""
    if not page.locator('#setup').evaluate('(dialog) => dialog.open'):
        page.locator('#new-race').click()
    page.locator('#track').select_option(course)
    page.locator('#laps').fill(laps)
    page.locator('#player-count').fill('2')
    for i, row in enumerate(page.locator('.roster-row').all()):
        row.locator('select').select_option('HUMAN' if i < people else 'AI2')
    title = page.evaluate('document.querySelector("#track").selectedOptions[0].text')
    page.evaluate('document.body.dataset.phase = "waiting"')
    page.locator('#start').click()
    page.wait_for_function(f'document.body.dataset.phase === "PLACEPLAYERS" && document.querySelector("#track-title").textContent === "{title}"')
    if people:
        page.locator('#first-start').click()
    page.wait_for_function(READY)


def raced(page):
    page.locator('#speed').select_option('0')
    page.locator('#ok').click()
    page.wait_for_function('document.body.dataset.phase === "FINISHED"', timeout=120_000)


def own_move(page):
    """A person's move and the AI's answer."""
    turn = int(page.locator('body').get_attribute('data-turn'))
    page.locator('#moves button[data-legal="true"]').first.click()
    page.locator('#confirm').click()
    page.wait_for_function(f'document.body.dataset.turn === "{turn + 2}"')


def check_offline(context, host, one, errors, told):
    # The Java runtime of earlier versions kept its files in a database that it shares with other pages of this origin.
    before = context.new_page()
    before.goto(host.url.replace('/TheoreticalRacing/', '/elsewhere'))
    before.evaluate("""async () => {
      const opening = indexedDB.open('cjFS_/files/', 2), folder = (...contents) => ({type: 'dir', contents}), file = {type: 'file', contents: new Uint8Array(9)};
      opening.onupgradeneeded = () => {
        const files = opening.result.createObjectStore('files');
        for (const [name, value] of [
          ['', folder('/downloads', '/theoretical-racing', '/.theoreticRacing', '/another-app')], ['/downloads', folder()],
          ['/theoretical-racing', folder('/last_game.log')], ['/theoretical-racing/last_game.log', file],
          ['/.theoreticRacing', folder('/reach_cache')], ['/.theoreticRacing/reach_cache', folder('/a.bin')], ['/.theoreticRacing/reach_cache/a.bin', file],
          ['/another-app', folder('/saved')], ['/another-app/saved', file]]) files.put(value, name);
      };
      await new Promise(done => { opening.onsuccess = done; });
      opening.result.close();
      await (await caches.open('another-app')).put('/elsewhere', new Response('kept'));
    }""")
    before.close()
    page = opened(context, host, errors)
    stored(page, host, one)
    assert page.evaluate("""new Promise(done => {
      const opening = indexedDB.open('cjFS_/files/');
      opening.onsuccess = () => {
        const files = opening.result.transaction('files').objectStore('files'), names = files.getAllKeys(), root = files.get('');
        files.transaction.oncomplete = () => { opening.result.close(); done([names.result, root.result.contents]); };
      };
    })""") == [['', '/another-app', '/another-app/saved', '/downloads'], ['/downloads', '/another-app']]
    assert 'another-app' in page.evaluate('caches.keys()')
    # The browser throws the stored files away, or the service worker too, while the page is open: they come again as soon as somebody
    # thinks of a race.
    for throw_away in ('caches.delete(name)', 'navigator.serviceWorker.getRegistration().then(worker => worker.unregister()).then(() => caches.delete(name))'):
        page.evaluate(f'name => {throw_away}', f'theoretical-racing {one}')
        think_of_a_race(page)
        deadline = time.monotonic() + 30
        while not page.evaluate("caches.match('./').then(Boolean)"):
            assert time.monotonic() < deadline, f'the files did not come again after {throw_away}'
            page.wait_for_timeout(100)
        page.wait_for_timeout(500)
    host.down()
    page.reload()
    grid(page, 'hairpin')
    raced(page)
    for course, laps in [('monaco', '1'), ('nordschleife', '3'), ('dspiral2', '3')]:
        grid(page, course, laps)
    with context.expect_page() as beside:
        page.locator('a[href="./BLOOD-LICENSES.txt"]').click()
    beside.value.wait_for_load_state()
    assert 'MIT' in beside.value.locator('body').inner_text() and page.evaluate(READY), 'the licence did not open beside the game'
    beside.value.close()
    page.close(run_before_unload=False)
    page = opened(context, host, errors)  # as an installed app starts
    grid(page, 'silverstone', '3')
    assert page.evaluate("document.querySelector('.brand img').naturalWidth") == 192, 'the picture is missing without a network'
    page.close(run_before_unload=False)
    host.up()
    told('without a network: reload, new page, five courses, the licence; files thrown away came again; the Java files are gone, other pages keep theirs')


def check_update(context, host, builds, errors, told):
    page = opened(context, host, errors)
    assert runs(page) == 1
    grid(page, 'hairpin', people=1)
    page.locator('#ok').click()
    page.wait_for_function('document.body.dataset.phase === "PLAY"')
    own_move(page)
    host.release(builds[2])
    think_of_a_race(page)
    page.locator('#close-setup').click()
    stored(page, host, 2)
    own_move(page)
    assert runs(page) == 1 and page.locator('body').get_attribute('data-turn') == '4', 'the update touched a race in progress'
    second = opened(context, host, errors)
    assert runs(second) == 2, 'the next visit still had the old version'
    grid(second, 'circle')
    assert second.locator('[data-work-label]').inner_text() == 'Track maps ready, version 2'
    second.close(run_before_unload=False)
    own_move(page)
    # The old page changes over with its next race, which starts by itself as it was set up.
    page.locator('#speed').select_option('500')
    page.locator('#new-race').click()
    page.locator('#track').select_option('zigzag')
    page.locator('#seed').fill('7')
    page.locator('#player-count').fill('3')
    page.locator('.roster-row select').first.select_option('AI1')
    page.locator('#start').click()
    page.wait_for_function(READY + ' && document.querySelector("[data-work-label]").textContent === "Track maps ready, version 2"')
    assert runs(page) == 2 and page.locator('#track-title').inner_text() == page.evaluate('document.querySelector("#track").selectedOptions[0].text')
    assert page.locator('#track').input_value() == 'zigzag' and page.locator('#seed').input_value() == '7' and page.locator('#speed').input_value() == '500'
    assert page.locator('#standings li').count() == 3 and not page.locator('#setup').evaluate('(dialog) => dialog.open')
    raced(page)
    page.close()
    told('an update left the race in progress alone, reached the next visit at once and the open page with its next race')


def check_old_copies(browser, context, host, builds, errors, told):
    """After a release the site answers with old files for a while. Then the new version waits, and every race starts at once."""
    page = opened(context, host, errors)
    for number, old in [(3, 'index.html'), (4, 'sw.js')]:
        host.release(builds[number], still_old=[old])
        fresh = browser.new_context()
        visitor = opened(fresh, host, errors)
        shown = number - 1 if old == 'index.html' else number
        for who, now in [(page, number - 1), (visitor, shown)]:
            ask_in_vain(who, host)
            grid(who, 'hairpin')
            assert runs(who) == now, f'{old} was old: the race started on version {runs(who)}, not on {now}'
        assert stores(page) == [f'theoretical-racing {number - 1}'] and stores(visitor) == []
        host.copies.clear()  # ten minutes later
        for who in (page, visitor):
            think_of_a_race(who)
            stored(who, host, number)
            grid(who, 'circle')
            assert runs(who) == number
        fresh.close()
    # Another machine of the cache can have the version before for longer.
    host.copies = {name: (builds[3] / name).read_bytes() for name in ('index.html', 'sw.js')}
    ask_in_vain(page, host)
    page.reload()
    page.wait_for_function('document.body.dataset.started')
    assert runs(page) == 4 and stores(page) == ['theoretical-racing 4'], 'the page went back to an older version'
    page.close()
    told('old files after a release: every race started at once, the new version came when the site had it whole, and no older one after it')


def check_broken_site(context, host, builds, errors, told):
    """A new version that does not come leaves the stored one at work, with a network and without."""
    page = opened(context, host, errors)
    host.release(builds[5])
    host.broken = {'index.html'}
    ask_in_vain(page, host)
    grid(page, 'hairpin')
    assert runs(page) == 4
    host.down()
    grid(page, 'circle')
    page.close(run_before_unload=False)
    page = opened(context, host, errors)
    assert runs(page) == 4
    host.up()
    host.broken = set()
    page.evaluate("document.dispatchEvent(new Event('visibilitychange'))")  # The page comes back into view.
    stored(page, host, 5)
    grid(page, 'hairpin')
    assert runs(page) == 5
    page.close()
    told('a version that did not come left the stored one at work, and came later')


def check_thrown_away(browser, host, builds, errors, told):
    """A newer version is stored, and the browser throws it away before the page has changed over, while there is no network."""
    host.release(builds[1])
    context = browser.new_context()
    page = opened(context, host, errors)
    stored(page, host, 1)
    host.release(builds[2])
    think_of_a_race(page)
    stored(page, host, 2)
    host.down()
    page.evaluate("caches.delete('theoretical-racing 2')")
    think_of_a_race(page)
    page.wait_for_function('document.querySelector("#offline-state").textContent.includes("not stored")')
    grid(page, 'hairpin')
    assert runs(page) == 1
    host.up()
    think_of_a_race(page)
    stored(page, host, 2)
    grid(page, 'circle')
    assert runs(page) == 2
    context.close()
    told('a version thrown away before the page had changed to it: the page raced on, and changed when it had come again')


def check_without_worker(browser, host, builds, errors, told):
    """A browser without service workers, or a private window, has nothing stored: a page stays what it is until it is loaded again."""
    host.release(builds[1])
    context = browser.new_context(service_workers='block')
    page = opened(context, host, errors)
    assert page.evaluate('indexedDB.databases()') == [], 'looking for files of the Java runtime made a database'
    host.release(builds[2])
    think_of_a_race(page)
    grid(page, 'hairpin')
    host.down()
    grid(page, 'circle')
    assert runs(page) == 1
    host.up()
    page.reload()
    page.wait_for_function('document.body.dataset.started')
    assert runs(page) == 2
    context.close()
    told('without a service worker the page kept its version, with a network and without, until it was loaded again')


def check_words(browser, host, builds, errors, told):
    """What a page says that cannot race."""
    host.release(builds[1])
    for seconds in (1, 100):  # It breaks off; it halts.
        context, host.cut = browser.new_context(service_workers='block'), seconds
        page = context.new_page()
        page.goto(host.url, wait_until='commit')
        page.wait_for_function(NOTICE + '.match(/Reload it|close the page and open it again/)')  # WebKit takes what broke off for the whole page.
        host.cut = 0
        page.close()
        opened(context, host, errors)
        context.close()
    # A browser that cannot read the scripts hears so, and nothing else later.
    whole = (builds[1] / 'index.html').read_text(encoding='utf-8')
    assert whole.count('<script type="module"') == 1
    host.copies['index.html'] = whole.replace('<script type="module"', '<script type="module">syntax error</script>\n<script type="module-too-new"').encode()
    context = browser.new_context(service_workers='block')
    page = context.new_page()
    page.goto(host.url)
    page.wait_for_timeout(4000)
    assert 'needs a newer browser' in page.locator('#notice').inner_text(), 'an old browser is told something else'
    host.copies.clear()
    page.reload()
    page.wait_for_function('document.body.dataset.started')
    # WebAssembly switched off, as Lockdown Mode does; an engine that runs out of memory over the maps; one that does so over the second lap.
    head, prepare = '<head>\n', "this.call('prepare')"
    text = (builds[1] / 'index.html').read_text(encoding='utf-8')
    for place, fault, words in [(head, head + '<script>delete window.WebAssembly;</script>\n', 'switched off'),
                                (prepare, "(() => { throw new WebAssembly.RuntimeError('unreachable'); })()", 'for want of memory'),
                                (prepare, f"(() => {{ if (fitting) throw new WebAssembly.RuntimeError('unreachable'); return {prepare}; }})()", 'One lap still works.')]:
        assert text.count(place) == 1
        host.copies['index.html'] = text.replace(place, fault).encode()
        page.reload()
        page.locator('#laps').fill('3')
        page.locator('#start').click()
        page.wait_for_function(NOTICE + f'.includes("{words}")')
        page.wait_for_timeout(500)
        assert words in page.locator('#notice').inner_text(), 'the page took its words back'
    context.close()
    told('pages that cannot race said why')


def check_java_page(browser, host, builds, told):
    """Copies of the page with the Java engine, of which the site has only what web/java-page says, with which this goes."""
    old = {'index.html': '<!doctype html><p id="notice" hidden><span id="notice-text"></span></p><script type="module" src="./app.js?v=1"></script>',
           'app.js': "import {Engine} from './engine.js?v=1'; import {Activity, setText} from './activity.js?v=1'; import {Board} from './board.js?v=1';"}
    for copies in (['index.html'], ['index.html', 'app.js']):
        host.release(builds[1])
        host.copies = {name: old[name].encode() for name in copies}
        context = browser.new_context()
        page = context.new_page()
        page.goto(host.url)
        page.wait_for_function(NOTICE + '.includes("Reload it") && !document.querySelector("#notice").hidden')
        context.close()
    host.release(builds[1])
    context = browser.new_context()
    page = context.new_page()
    page.goto(host.url)
    assert 'Reload it' in page.evaluate("new Promise(told => { new Worker('./runtime.js', {name: 'racing-java'}).onmessage = ({data}) => told(data.fatal); })")
    assert (builds[1] / 'tracks/silverstone.track').is_file()
    context.close()
    told('a copy of the page with the Java engine said that it has to be reloaded')


def check_way_back(browser, host, builds, temporary, errors, told):
    """web/README.md, "Taking the page back": another page takes this one's place, with the service worker that stands there."""
    script = re.search(r'```js\n(.*?)```', (WEB / 'README.md').read_text(encoding='utf-8'), re.S)[1]
    other = temporary / 'other'
    other.mkdir()
    (other / 'index.html').write_text('<!doctype html><title>The page before</title>')
    (other / 'sw.js').write_text(script)
    host.release(builds[1])
    context = browser.new_context()
    page = opened(context, host, errors)
    stored(page, host, 1)
    grid(page, 'hairpin')
    host.release(other)
    think_of_a_race(page)
    deadline = time.monotonic() + 30
    while stores(page) or page.evaluate('navigator.serviceWorker.getRegistration().then(Boolean)'):
        assert time.monotonic() < deadline, 'the service worker did not remove itself'
        page.wait_for_timeout(100)
    grid(page, 'circle')  # the open page goes on
    page.reload()
    assert page.title() == 'The page before'
    context.close()
    told('another page took the place of this one, and nothing of it stayed')


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--browser', choices=['chromium', 'webkit'], default='chromium')
    args = parser.parse_args()
    out = WEB / 'build/browser-tests' / ('offline-' + args.browser)
    out.mkdir(parents=True, exist_ok=True)
    errors, host, steps = [], Host(), []

    def told(step):
        steps.append(step)
        print(f'{args.browser}: {step}', flush=True)
    with tempfile.TemporaryDirectory() as folder, sync_playwright() as p:
        temporary = Path(folder)
        builds = {number: version(temporary / str(number), number) for number in range(1, 6)}
        host.release(builds[1])
        host.up()
        browser = getattr(p, args.browser).launch()
        context = browser.new_context()
        try:
            check_offline(context, host, 1, errors, told)
            check_update(context, host, builds, errors, told)
            check_old_copies(browser, context, host, builds, errors, told)
            check_broken_site(context, host, builds, errors, told)
            check_thrown_away(browser, host, builds, errors, told)
            check_without_worker(browser, host, builds, errors, told)
            check_words(browser, host, builds, errors, told)
            check_java_page(browser, host, builds, told)
            check_way_back(browser, host, builds, temporary, errors, told)
            assert not errors, errors
        finally:
            left = [page.evaluate(f"[location.href, document.body.dataset.phase, {NOTICE}]") for context in browser.contexts for page in context.pages]
            (out / 'result.json').write_text(json.dumps({'browser': args.browser, 'steps': steps, 'errors': errors, 'left open': left, 'last requests': host.asked[-30:]}, indent=2))
            browser.close()
            host.down()
    print(f'{args.browser}: passed', flush=True)


if __name__ == '__main__':
    main()
