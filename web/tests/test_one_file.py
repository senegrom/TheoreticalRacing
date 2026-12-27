"""The page holds all that a race needs, and the service worker keeps the rest that it asks for."""
import base64
import gzip
from pathlib import Path
import re
import sys
import unittest

WEB = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(WEB / 'scripts'))
from catalogue import catalogue  # noqa: E402
import one_file  # noqa: E402
import site_artifact  # noqa: E402

REFERENCE = re.compile(r"""['"(]\./([\w./-]+\.\w+)['")]""")


class OneFileTests(unittest.TestCase):
    page = (WEB / 'dist/index.html').read_text(encoding='utf-8')

    def test_what_is_not_in_the_page_is_kept_beside_it(self):
        asked = set(REFERENCE.findall(self.page)) | set(REFERENCE.findall((WEB / 'manifest.webmanifest').read_text(encoding='utf-8')))
        # The service worker itself, and the archive of the sources, for which one needs a network.
        self.assertEqual(asked - {'sw.js', 'source.tar.gz'}, (site_artifact.PAGE | site_artifact.INSTALLED) - {'index.html'})

    def test_engine_and_courses_are_the_checked_in_ones(self):
        engine = re.findall('id="engine">([^<]+)</script>', self.page)
        self.assertEqual([gzip.decompress(base64.b64decode(text)) for text in engine], [(WEB / 'race.wasm').read_bytes()])
        self.assertEqual(self.page.count(catalogue()), 1)

    def test_every_script_is_in_the_page_once_and_asks_for_no_other(self):
        for name in ('app.js', 'activity.js', 'board.js', 'engine.js', 'offline.js', 'race.js', 'runtime.js'):
            line = max(one_file.read(name).splitlines(), key=len)
            self.assertEqual(self.page.count(line), 1, name)
        self.assertNotRegex(self.page, r'(?m)^(import|export) ')

    def test_a_part_that_would_end_its_element_is_refused(self):
        real = one_file.read
        self.addCleanup(setattr, one_file, 'read', real)
        for text in ("'</script>'", "'</SCRIPT '", '<!-- a remark', '</style>'):
            one_file.read = lambda name: text
            with self.assertRaisesRegex(ValueError, 'would end'):
                one_file.content('board.js')


if __name__ == '__main__':
    unittest.main()
