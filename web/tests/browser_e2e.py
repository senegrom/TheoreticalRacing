#!/usr/bin/env python3
"""Real-browser checks, including a full CheerpJ race against an existing golden.

The UI-only mode races nothing (opening the page starts to load Java); it is not a
substitute for runtime tests.
"""
import argparse
import functools
import hashlib
from http.server import ThreadingHTTPServer
import json
from pathlib import Path
import sys
import threading
import time

from playwright.sync_api import sync_playwright
from live_revision import wait_for_revision

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tests'))
from golden_races import normalized_log  # noqa: E402


sys.path.insert(0, str(ROOT / 'web'))
from serve import RangeHandler  # noqa: E402


class QuietHandler(RangeHandler):
    def log_message(self, fmt, *args):
        pass


def select_ai_start_policy(page, value):
    # The policy selector intentionally lives in the collapsed Advanced setup.
    # Open that disclosure before interacting with the real form control.
    page.locator('.advanced-setup').evaluate('(element) => { element.open = true; }')
    page.locator('#ai-start-policy').select_option(value)


def click_install(page):
    # Desktop exposes Install directly; phone layouts intentionally move it
    # into More. Exercise whichever real control is visible.
    if page.locator('#install').is_visible():
        page.locator('#install').click()
    else:
        page.locator('#header-more').evaluate('(element) => { element.open = true; }')
        page.locator('#more-install').click()


def click_export(page):
    # Save log follows the same responsive header path as Install.
    if page.locator('#export').is_visible():
        page.locator('#export').click()
    else:
        page.locator('#header-more').evaluate('(element) => { element.open = true; }')
        page.locator('#more-export').click()


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--browser', choices=['chromium', 'webkit'], default='chromium')
    parser.add_argument('--ui-only', action='store_true')
    parser.add_argument('--url', help='Test an already deployed site instead of the local build')
    parser.add_argument('--expected-sha', help='Required with --url: the tested commit')
    parser.add_argument('--expected-repository', default='senegrom/TheoreticalRacing')
    args = parser.parse_args()
    if args.url and not args.expected_sha:
        parser.error('--url requires --expected-sha; testing an unknown old deployment is not sufficient')
    out = ROOT / 'web/build/browser-tests' / args.browser
    out.mkdir(parents=True, exist_ok=True)
    server = None
    if args.url:
        url = args.url.rstrip('/') + '/'
    else:
        server = ThreadingHTTPServer(('127.0.0.1', 0), functools.partial(QuietHandler, directory=str(ROOT / 'web')))
        threading.Thread(target=server.serve_forever, daemon=True).start()
        url = f'http://127.0.0.1:{server.server_port}/dist/'
    mobile = args.browser == 'webkit'
    messages, errors = [], []
    with sync_playwright() as p:
        browser = getattr(p, args.browser).launch()
        context = browser.new_context(viewport={'width': 390 if mobile else 1440, 'height': 844 if mobile else 1000}, has_touch=mobile, is_mobile=mobile, accept_downloads=True)
        page = context.new_page()
        page.on('console', lambda m: messages.append(f'{m.type}: {m.text}'))
        page.on('pageerror', lambda e: errors.append(str(e)))
        page.on('requestfailed', lambda r: messages.append(f'FAILED {r.url}: {r.failure}'))
        tables = []
        context.on('response', lambda r: tables.append((r.status, r.url)) if '/tables/' in r.url else None)
        page.set_default_timeout(30_000)
        try:
            page.add_init_script("window.workReports=[]; new MutationObserver(()=>{const e=document.querySelector('[data-work-detail]');if(e && e.textContent) workReports.push(e.textContent)}).observe(document,{subtree:true,childList:true,characterData:true})")
            if args.url:
                marker = wait_for_revision(url, args.expected_sha, args.expected_repository)
                (out / 'verified-deployment.json').write_text(json.dumps(marker, indent=2))
                print(f'Public revision verified before gameplay: {marker["source"]}', flush=True)
            page.goto(url)
            if args.url:
                # Also check the browser's view, rather than only the HTTP client.
                marker = page.request.get(url + 'deployment.json?expected=' + args.expected_sha,
                                          headers={'Cache-Control': 'no-cache'}).json()
                assert marker == {'source': args.expected_sha, 'repository': args.expected_repository}
                # And the page itself, not only deployment.json: a stale HTML copy
                # would link another build (review, 2026-09-28). The CDN can serve
                # the old page for a while after deployment.json turned: poll it
                # with a deadline, as wait_for_revision does (review, 2026-09-29).
                deadline = time.monotonic() + 180
                while True:
                    revision = page.locator('#build-revision').get_attribute('href') or ''
                    if revision.endswith('/' + args.expected_sha) or time.monotonic() > deadline:
                        break
                    page.wait_for_timeout(3000)
                    page.goto(url + '?revision=' + args.expected_sha + '&probe=' + str(time.time_ns()))
                assert revision.endswith('/' + args.expected_sha), revision

            # Decode the real HTTP PNGs, including all Apple and manifest sizes.
            icons = page.evaluate("""async () => {
              const manifestLink = document.querySelector('link[rel=manifest]');
              const response = await fetch(manifestLink.href);
              if (!response.ok) throw new Error('Manifest is not served');
              const manifest = await response.json();
              if (manifest.id !== '/TheoreticalRacing/' || manifest.display !== 'standalone') throw new Error('Wrong installed-app identity');
              if (document.querySelector('meta[name=apple-mobile-web-app-capable]')?.content !== 'yes') throw new Error('Missing Apple standalone metadata');
              const links = [...document.querySelectorAll('link[rel=apple-touch-icon], link[rel=icon][type="image/png"]')].map(e => ({src:e.href, sizes:e.sizes.value}));
              for (const icon of manifest.icons) links.push({...icon, src:new URL(icon.src, manifestLink.href).href});
              return await Promise.all(links.map(async ({src,sizes}) => {
                if (!src.startsWith(new URL('./', location.href).href)) throw new Error('Icon escaped repository path');
                const image = new Image(); image.src=src; await image.decode();
                if (`${image.naturalWidth}x${image.naturalHeight}` !== sizes) throw new Error('Wrong image dimensions');
                return {src, sizes};
              }));
            }""")
            assert len(icons) == 8, 'Apple, browser or manifest icon missing'
            ico = page.request.get(page.locator('link[rel=icon][type="image/x-icon"]').evaluate('(e)=>e.href'))
            assert ico.ok and ico.body()[:6] == bytes([0, 0, 1, 0, 3, 0]), 'ICO fallback is not served'
            page.wait_for_function('document.querySelector("#setup").open')
            page.locator('#close-setup').click()
            click_install(page)
            assert page.locator('#installation').is_visible()
            page.locator('#close-install').click()
            page.locator('#new-race').click()
            page.wait_for_function('!document.querySelector("#track").disabled')
            assert page.locator('#track option').count() == 85, 'missing original tracks or custom drawing'
            assert page.locator('#setup').evaluate('(d) => d.open')
            assert page.evaluate('document.documentElement.scrollWidth <= innerWidth'), 'horizontal page overflow'
            page.locator('#track').select_option('')
            assert page.locator('#setup-form').evaluate('(f) => f.checkValidity()'), 'custom-track option invalidates setup'
            page.locator('#track').select_option('hairpin')
            page.locator('#player-count').fill('2')
            for i, row in enumerate(page.locator('.roster-row').all()):
                row.locator('select').select_option('AI2')
                row.locator('[data-name]').fill(chr(65 + i))
            page.locator('#seed').fill('1')
            assert page.locator('#ai-start-policy').input_value() == 'informed'
            select_ai_start_policy(page, 'legacy')
            page.screenshot(path=str(out / 'setup.png'), full_page=True)
            if not args.ui_only:
                page.locator('#speed').select_option('0')
                page.locator('#start').click()
                page.wait_for_function('document.body.dataset.phase === "PLACEPLAYERS" || document.querySelector("#status").textContent.includes("could not start")', timeout=300_000)
                assert page.locator('body').get_attribute('data-phase') == 'PLACEPLAYERS', page.locator('#notice').inner_text()
                page.wait_for_function('!document.querySelector("#ok").disabled', timeout=600_000)
                assert page.locator('[data-preparation-progress]').get_attribute('max') == '6'
                assert page.locator('[data-preparation-progress]').get_attribute('value') == '6'
                assert page.locator('[data-preparation-stages] li[data-state="complete"]').count() == 6
                page.screenshot(path=str(out / 'preparation-ready.png'), full_page=True)
                page.evaluate("""() => {
                  window.raceLayouts=[];
                  new MutationObserver(() => {
                    if (document.body.dataset.phase !== 'PLAY') return;
                    raceLayouts.push(Object.fromEntries(['#board','#moves','#confirm','#work-status'].map(k => {
                      const r=document.querySelector(k).getBoundingClientRect();
                      return [k,[r.x+scrollX,r.y+scrollY,r.width,r.height]];
                    })));
                  }).observe(document.body,{attributes:true,attributeFilter:['data-turn']});
                }""")
                page.locator('#ok').click()
                # A whole AI race in the browser JVM: round 303's aware forecasts cost
                # several times the CPU (accepted by the owner, 2026-10-11), so the
                # finish got 30 minutes (was 10). Rounds 305/309 (accepted 2026-10-15)
                # took this duel from about 15 to 25-30+ minutes on CI's runners, so it
                # gets 60.
                page.wait_for_function('document.body.dataset.phase === "FINISHED"', timeout=3_600_000)
                layouts = page.evaluate('raceLayouts')
                assert len(layouts) >= 10, 'insufficient actual AI turns to check layout'
                # The entry frame may precede the initial race resize observer.
                baseline = layouts[1]
                for frame in layouts[2:]:
                    for key in baseline:
                        assert all(abs(a-b)<0.6 for a,b in zip(baseline[key],frame[key])), ('AI layout jump',key,baseline[key],frame[key])
                (out / 'race-layouts.json').write_text(json.dumps(layouts))
                assert page.locator('body').get_attribute('data-turn') == '31', 'wrong golden race length'
                assert len(page.workers) == 1, f'one dedicated worker must run Java, the one loaded with the page: {len(page.workers)}'
                assert page.locator('iframe').count() == 0, 'Java still runs in an iframe'
                assert page.evaluate("workReports.some(s=>/Mapping track distances|Checking saved track maps|Scanning finish approaches/.test(s))"), 'no real Java progress telemetry received'
                with page.expect_download() as downloaded:
                    click_export(page)
                target = out / 'hairpin-s1-2p.log'
                downloaded.value.save_as(target)
                digest = hashlib.sha256(normalized_log(target.read_text()).encode()).hexdigest()
                fixture = next(c for c in json.loads((ROOT / 'tests/golden_races.json').read_text())['cases'] if c['name'] == 'hairpin-s1-2p')
                assert digest == fixture['sha256'], f'Browser JVM differs from original golden: {digest}'
                page.screenshot(path=str(out / 'finished.png'), full_page=True)
                # A first race loads its course's table of checked moves from the site, and the engine takes it.
                assert tables and tables[0][0] in (200, 206) and tables[0][1].endswith('.edges.gz'), f'the shipped table was not loaded: {tables}'
                taken = [m for m in messages if '[edges] took the shipped table' in m]
                assert len(taken) == 1, f'the engine did not take the shipped table: {taken}'
                fetched = len(tables)
                print(f'{args.browser}: real Java golden race matched {digest}', flush=True)
                # The default computed policy gets its own native-derived fixture;
                # the random-start golden is re-frozen with the corpus (round 345
                # changed seeded random starts and moved it from 33 to 31 turns).
                page.locator('#new-race').click()
                select_ai_start_policy(page, 'informed')
                page.locator('#start').click()
                page.wait_for_function('document.body.dataset.phase === "PLACEPLAYERS"', timeout=300_000)
                page.wait_for_function('!document.querySelector("#ok").disabled && !document.querySelector("#ok").hidden', timeout=600_000)
                # The race before saved this course's maps in the browser. Until
                # round 355 they never loaded: the browser's Java stores nothing on
                # ByteBuffer.putShort, and every race computed them again.
                assert page.locator('[data-preparation-stages] li[aria-label*="saved maps reused"]').count() > 0, 'the saved track maps were not reused'
                assert len(tables) == fetched, 'the saved table of checked moves was not used: the shipped one was asked for again'
                assert page.locator('#standings .result').all_text_contents() == ['On grid', 'On grid']
                page.screenshot(path=str(out / 'computed-starts.png'), full_page=True)
                page.locator('#ok').click()
                page.wait_for_function('document.body.dataset.phase === "FINISHED"', timeout=3_600_000)
                with page.expect_download() as computed_download:
                    click_export(page)
                computed_log = out / 'hairpin-informed-s1-2p.log'
                computed_download.value.save_as(computed_log)
                computed_fixture = json.loads((ROOT / 'web/tests/informed_races.json').read_text())['cases'][0]
                computed_digest = hashlib.sha256(normalized_log(computed_log.read_text()).encode()).hexdigest()
                assert computed_digest == computed_fixture['sha256'], 'Computed-start browser race diverged from native Java'
                assert '# start-placement informed' in computed_log.read_text()
                print(f'{args.browser}: computed-start full race matched native Java {computed_digest}', flush=True)
                # A new worker must not receive events or callbacks from the old race.
                page.locator('#new-race').click()
                for row in page.locator('.roster-row').all():
                    row.locator('select').select_option('HUMAN')
                page.locator('#start').click()
                page.wait_for_function('document.body.dataset.phase === "PLACEPLAYERS"', timeout=300_000)
                page.locator('#first-start').click()
                page.wait_for_function('document.querySelector("#driver").textContent === "B"')
                page.locator('#undo').click()
                page.wait_for_function('document.querySelector("#driver").textContent === "A"')
                assert page.locator('#standings .result').all_text_contents() == ['To place', 'To place']
                assert page.locator('#undo').is_disabled(), 'placement undo stayed enabled with no human placement'
                page.locator('#first-start').click()
                page.wait_for_function('document.querySelector("#driver").textContent === "B"')
                page.locator('#first-start').click()
                page.wait_for_function('document.querySelector("#placement").hidden')
                page.wait_for_function('!document.querySelector("#ok").disabled && !document.querySelector("#ok").hidden', timeout=600_000)
                page.locator('#ok').click()
                page.wait_for_function('document.body.dataset.phase === "PLAY"')
                if mobile:
                    page.evaluate('scrollTo(0, 0)')
                    box = page.locator('#confirm').bounding_box()
                    assert box and box['y'] + box['height'] <= page.evaluate('innerHeight'), 'phone driving controls fall below the first screen'
                legal = page.locator('#moves button[data-legal="true"]').first
                legal.click(); legal.click()
                assert page.locator('body').get_attribute('data-turn') == '0', 'preview committed move'
                page.wait_for_function('!document.querySelector("#confirm").disabled')
                if mobile:
                    page.locator('#confirm').tap()
                else:
                    page.keyboard.press('Enter')
                page.wait_for_function('document.body.dataset.turn === "1"')
                page.locator('#undo').click()
                page.wait_for_function('document.body.dataset.turn === "0"')
                page.screenshot(path=str(out / 'human.png'), full_page=True)
                print(f'{args.browser}: placement, repeated preview, confirmation, undo and session replacement OK', flush=True)
                # Human-first placement leaves the desktop centering callback
                # queued. One paused Step must still execute exactly one AI move.
                page.locator('#new-race').click()
                page.locator('#player-count').fill('3')
                for i, row in enumerate(page.locator('.roster-row').all()):
                    row.locator('select').select_option('HUMAN' if i == 0 else 'AI2')
                    row.locator('[data-name]').fill(chr(65 + i))
                select_ai_start_policy(page, 'legacy')
                page.once('dialog', lambda dialog: dialog.accept())
                page.locator('#start').click()
                page.wait_for_function('document.body.dataset.phase === "PLACEPLAYERS" && !document.body.classList.contains("loading")', timeout=600_000)
                page.locator('#first-start').click()
                page.wait_for_function('!document.querySelector("#ok").disabled && !document.querySelector("#ok").hidden')
                page.locator('#ok').click()
                page.wait_for_function('document.body.dataset.phase === "PLAY"')
                page.locator('#pause').click()
                page.locator('#moves button[data-legal="true"]').first.click()
                page.locator('#confirm').click()
                page.wait_for_function('document.body.dataset.turn === "1" && !document.querySelector("#step").disabled')
                for turn, driver in [(2, 'C'), (3, 'A')]:
                    page.locator('#step').click()
                    page.wait_for_function(f'document.body.dataset.turn === "{turn}" && document.querySelector("#driver").textContent === "{driver}"', timeout=120_000)
                assert page.locator('#step').is_disabled(), 'Step remained available on the human turn'
                page.screenshot(path=str(out / 'step-ai-once.png'), full_page=True)
                print(f'{args.browser}: first paused Step made one AI move; consecutive Step returned the human turn', flush=True)
                page.locator('#new-race').click()
                page.locator('#track').select_option('')
                page.locator('#player-count').fill('1')
                page.once('dialog', lambda dialog: dialog.accept())
                page.locator('#start').click()
                page.wait_for_function('document.body.dataset.phase === "START"', timeout=300_000)
                page.locator('#ok').click()
                page.wait_for_function('document.body.dataset.phase === "DRAWTRACK"')
                for x, y, points in [(5, 5, 1), (5, 5, 1), (30, 5, 2)]:
                    page.locator('#place-x').fill(str(x)); page.locator('#place-y').fill(str(y))
                    page.locator('#place').click()
                    page.wait_for_function('!document.querySelector("#place").disabled')
                    assert page.locator('#telemetry').inner_text() == f'{points} border points'
                page.locator('#ok').click()
                page.wait_for_function('document.querySelector("#ok").textContent.includes("Complete")')
                for x, y, points in [(5, 10, 1), (5, 10, 1), (30, 10, 2)]:
                    page.locator('#place-x').fill(str(x)); page.locator('#place-y').fill(str(y))
                    page.locator('#place').click()
                    page.wait_for_function('!document.querySelector("#place").disabled')
                    assert page.locator('#telemetry').inner_text() == f'{points} border points'
                page.locator('#ok').click()
                page.wait_for_function('document.body.dataset.phase === "PLACEPLAYERS"')
                page.screenshot(path=str(out / 'custom-track.png'), full_page=True)
                print(f'{args.browser}: duplicate first points rejected on both borders; corrected custom circuit completed', flush=True)
                # Occupy the only viable AI start on a valid tiny circuit, then
                # recover through the actual Undo control and choose another cell.
                page.locator('#new-race').click()
                page.locator('#player-count').fill('2')
                select_ai_start_policy(page, 'informed')
                page.locator('#cols').fill('20'); page.locator('#rows').fill('20')
                page.locator('#laps').fill('1'); page.locator('#seed').fill('1')
                for i, row in enumerate(page.locator('.roster-row').all()):
                    row.locator('select').select_option('HUMAN' if i == 0 else 'AI2')
                page.once('dialog', lambda dialog: dialog.accept())
                page.locator('#start').click()
                page.wait_for_function('document.body.dataset.phase === "START"', timeout=300_000)
                page.locator('#ok').click()
                page.wait_for_function('document.body.dataset.phase === "DRAWTRACK"')
                for border in [[(7, 10), (6, 6)], [(6, 8), (5, 7)]]:
                    for x, y in border:
                        page.locator('#place-x').fill(str(x)); page.locator('#place-y').fill(str(y))
                        page.locator('#place').click()
                        page.wait_for_function('!document.querySelector("#place").disabled')
                    page.locator('#ok').click()
                    page.wait_for_function('document.querySelector(".decision").getAttribute("aria-busy") === "false"')
                page.wait_for_function('document.body.dataset.phase === "PLACEPLAYERS" && !document.body.classList.contains("loading")', timeout=300_000)
                page.locator('#place-x').fill('6'); page.locator('#place-y').fill('8')
                page.locator('#place').click()
                page.wait_for_function('!document.querySelector("#undo").disabled && document.querySelector("#notice-text").textContent.includes("couldn\'t find a start position")')
                assert 'Undo' in page.locator('#notice').inner_text()
                assert page.locator('#work-status').get_attribute('data-active') == 'false'
                page.screenshot(path=str(out / 'placement-blocked.png'), full_page=True)
                page.locator('#undo').click()
                page.wait_for_function('!document.querySelector("#place").disabled')
                assert page.locator('#notice').is_hidden(), 'recoverable placement error stayed visible after Undo'
                page.locator('#place-x').fill('7'); page.locator('#place-y').fill('8')
                page.locator('#place').click()
                page.wait_for_function('!document.querySelector("#ok").disabled && !document.querySelector("#ok").hidden')
                assert page.locator('#standings .result').all_text_contents() == ['On grid', 'On grid']
                page.locator('#ok').click()
                page.wait_for_function('document.body.dataset.phase === "PLAY"')
                print(f'{args.browser}: blocked AI placement recovered through Undo and a replacement human start', flush=True)
                # A closed one-lap course still uses the exact checkpoint-aware
                # race potential. It must complete before the two AI cells appear.
                page.locator('#new-race').click()
                page.locator('#track').select_option('circle')
                page.locator('#laps').fill('1')
                page.locator('#player-count').fill('2')
                select_ai_start_policy(page, 'informed')
                for row in page.locator('.roster-row').all():
                    row.locator('select').select_option('AI2')
                page.once('dialog', lambda dialog: dialog.accept())
                page.locator('#start').click()
                page.wait_for_function('document.body.dataset.phase === "PLACEPLAYERS"', timeout=300_000)
                page.wait_for_function('!document.querySelector("#ok").disabled && !document.querySelector("#ok").hidden', timeout=900_000)
                assert page.locator('[data-preparation-progress]').get_attribute('max') == '11'
                assert page.locator('[data-preparation-progress]').get_attribute('value') == '11'
                assert page.locator('[data-preparation-stages] li[data-state="complete"]').count() == 11
                assert page.locator('#standings .result').all_text_contents() == ['On grid', 'On grid']
                page.screenshot(path=str(out / 'exact-map-before-starts.png'), full_page=True)
                print(f'{args.browser}: exact full-race potential completed before computed AI placement', flush=True)
                # A lap race to the end, compared with the desktop's: the lap maps of
                # rounds 355 and 357 are built in the browser here, not only on the desktop.
                page.locator('#ok').click()
                page.wait_for_function('document.body.dataset.phase === "FINISHED"', timeout=3_600_000)
                with page.expect_download() as lap_download:
                    click_export(page)
                lap_log = out / 'circle-informed-s1-2p.log'
                lap_download.value.save_as(lap_log)
                lap_fixture = next(c for c in json.loads((ROOT / 'web/tests/informed_races.json').read_text())['cases'] if c['name'] == 'circle-informed-s1-2p')
                lap_digest = hashlib.sha256(normalized_log(lap_log.read_text()).encode()).hexdigest()
                assert lap_digest == lap_fixture['sha256'], f'Lap race in the browser diverged from native Java: {lap_digest}'
                print(f'{args.browser}: lap race matched native Java {lap_digest}', flush=True)
                # A large course: until round 357 the browser's Java (1 GiB) refused
                # Monaco, whose maps then took 957 MiB by the engine's count.
                page.locator('#new-race').click()
                page.locator('#track').select_option('monaco')
                page.locator('#start').click()
                page.wait_for_function('!document.querySelector("#notice").hidden || !document.querySelector("#ok").disabled && !document.querySelector("#ok").hidden', timeout=900_000)
                assert page.locator('#notice').is_hidden(), page.locator('#notice').inner_text()
                assert page.locator('#standings .result').all_text_contents() == ['On grid', 'On grid']
                page.once('dialog', lambda dialog: dialog.accept())  # a dismissed confirm stops nothing
                page.locator('#stop-work').click()
                assert page.locator('body').get_attribute('data-phase') == 'STOPPED'
                print(f'{args.browser}: Monaco fits the browser and is ready to race', flush=True)
            assert not errors, errors
            (out / 'result.json').write_text(json.dumps({'browser': args.browser, 'ui_only': args.ui_only, 'passed': True}))
        finally:
            (out / 'console.log').write_text('\n'.join(messages))
            (out / 'errors.json').write_text(json.dumps(errors, indent=2))
            page.screenshot(path=str(out / 'last-state.png'), full_page=True)
            (out / 'last-state.html').write_text(page.content())
            browser.close()
            if server:
                server.shutdown()
                server.server_close()
    print(f'{args.browser}: passed', flush=True)


if __name__ == '__main__':
    main()
