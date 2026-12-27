"""Which revision is the public page? An older one that works is not a passing deployment."""
import time

from site_artifact import check_identity, revision_link

# GitHub's cache has the page before for up to ten minutes after a release, whatever it is asked.
TEN_MINUTES_AND_SOME = 720


def wait_for_revision(shown, sha, repository, timeout=TEN_MINUTES_AND_SOME, clock=time.monotonic, sleep=time.sleep):
    """`shown` loads the page anew and returns its link to the commit it was built from."""
    check_identity(sha, repository)
    deadline = clock() + timeout
    while (link := shown()) != revision_link(sha, repository):
        if clock() >= deadline:
            raise AssertionError(f'The public site is not the expected revision {sha}: {link}')
        sleep(15)
