"""An older site that works cannot pass the deployment gate, and ten minutes of old copies cannot fail it."""
from pathlib import Path
import sys
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'scripts'))
from live_revision import wait_for_revision  # noqa: E402
from site_artifact import revision_link  # noqa: E402

SHA = 'a' * 40
REPO = 'senegrom/TheoreticalRacing'
WANTED, BEFORE = revision_link(SHA, REPO), revision_link('b' * 40, REPO)


class RevisionTests(unittest.TestCase):
    def wait(self, shown):
        """`shown` says what the page's link is so many seconds after the release. Returns how long it took."""
        now = [0]

        def sleep(seconds):
            now[0] += seconds
        wait_for_revision(lambda: shown(now[0]), SHA, REPO, clock=lambda: now[0], sleep=sleep)
        return now[0]

    def test_the_page_before_may_come_for_ten_minutes(self):
        self.assertEqual(self.wait(lambda now: WANTED), 0)
        self.assertLess(self.wait(lambda now: BEFORE if now < 600 else WANTED), 620)

    def test_a_failed_visit_is_made_again(self):
        self.assertEqual(self.wait(lambda now: WANTED if now else 'net::ERR_CONNECTION_RESET'), 15)

    def test_another_revision_or_repository_or_none_fails(self):
        for link in [BEFORE, revision_link(SHA, 'other/app'), revision_link(None, REPO), '']:
            with self.assertRaisesRegex(AssertionError, 'expected revision'):
                self.wait(lambda now: link)

    def test_the_whole_commit_is_required(self):
        for sha in ['', 'a10d72', None]:
            with self.assertRaises(ValueError):
                wait_for_revision(lambda: WANTED, sha, REPO)


if __name__ == '__main__':
    unittest.main()
