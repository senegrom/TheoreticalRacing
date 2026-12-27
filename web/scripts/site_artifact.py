#!/usr/bin/env python3
"""Bind every published file to the tested build; reject missing or stale files."""
import argparse
import hashlib
import json
import os
from pathlib import Path, PurePosixPath
import re
import subprocess
import time

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = 'asset-manifest.json'
REVISION_LINK = re.compile(r'<a id="build-revision"[^>]*>[^<]*</a>')
VERSION = re.compile(r'<meta name="version" content="(\d+)">')
KEPT = re.compile(r'(?m)^const VERSION = \d+, FILES = \{.*?\};')
# The page and what it asks for in use: the service worker keeps it for use without a network.
PAGE = {
    'index.html', 'manifest.webmanifest', 'BLOOD-LICENSES.txt',
    'icons/racing-192.png', 'icons/racing-favicon-v3.ico',
    'icons/racing-tab-16-v3.png', 'icons/racing-tab-32-v3.png',
}
# What a system asks for once, when it installs the page.
INSTALLED = {
    'icons/racing-apple-152-v3.png', 'icons/racing-apple-167-v3.png',
    'icons/racing-apple-180-v3.png', 'icons/racing-app-192-v3.png',
    'icons/racing-app-512-v3.png', 'icons/racing-maskable-512-v3.png',
}
REQUIRED = PAGE | INSTALLED | {
    '.nojekyll', 'sw.js', 'deployment.json', 'icon-hashes.json', 'LICENSE.txt', 'favicon.ico',
}


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def files(directory):
    if directory.is_symlink() or not directory.is_dir():
        raise ValueError('Artifact directory must be a real directory')
    result = {}
    for path in sorted(directory.rglob('*')):
        if path.is_symlink():
            raise ValueError(f'Symlinks are not allowed in a Pages artifact: {path}')
        if path.is_file():
            name = path.relative_to(directory).as_posix()
            if name != MANIFEST:
                result[name] = digest(path)
        elif not path.is_dir():
            raise ValueError(f'Non-regular artifact entry: {path}')
    return result


def check_identity(source, repository):
    if not isinstance(source, str) or not re.fullmatch(r'[0-9a-f]{40}', source):
        raise ValueError('A complete expected commit SHA is required for publication')
    if not re.fullmatch(r'[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+', repository):
        raise ValueError('Invalid repository identity')


def write_json(path, value):
    path.write_text(json.dumps(value, indent=2, sort_keys=True) + '\n', encoding='utf-8')


def revision_link(source, repository):
    if source is None:
        return '<a id="build-revision" hidden target="_blank" rel="noopener"></a>'
    check_identity(source, repository)
    return (f'<a id="build-revision" href="https://github.com/{repository}/tree/{source}" '
            f'target="_blank" rel="noopener">Build {source[:7]}</a>')


def kept(version, hashes):
    """The service worker's line: which version it keeps, and which files with which hashes."""
    page = {name: hashes[name] for name in sorted(PAGE & hashes.keys())}
    return f'const VERSION = {version}, FILES = {json.dumps(page)};'


def stamp(path, place, words):
    text, count = place.subn(lambda _: words, path.read_text(encoding='utf-8'))
    if count != 1:
        raise ValueError(f'Expected exactly one place in {path.name} for: {words[:60]}')
    path.write_text(text, encoding='utf-8')


def seal(directory, source, repository, version):
    """`version` is the time of the commit: the browsers go to a later one, never back (web/sw.js)."""
    # Local source archives without .git may build, but cannot claim a revision.
    if source is not None:
        check_identity(source, repository)
    # Stamp before hashing/testing, never modify tested HTML during publication.
    stamp(directory / 'index.html', REVISION_LINK, revision_link(source, repository))
    stamp(directory / 'index.html', VERSION, f'<meta name="version" content="{version}">')
    stamp(directory / 'sw.js', KEPT, kept(version, files(directory)))
    write_json(directory / 'deployment.json', dict(source=source, repository=repository))
    write_json(directory / MANIFEST, dict(schema=1, source=source, repository=repository, files=files(directory)))


def verify(directory, source, repository):
    check_identity(source, repository)
    manifest = json.loads((directory / MANIFEST).read_text(encoding='utf-8'))
    if manifest.get('schema') != 1 or (manifest.get('source'), manifest.get('repository')) != (source, repository):
        raise ValueError('Artifact does not belong to the expected tested commit/repository')
    declared = manifest.get('files')
    if not isinstance(declared, dict) or not REQUIRED.issubset(declared):
        raise ValueError('Artifact manifest is incomplete')
    for name, sha in declared.items():
        if not isinstance(name, str) or '\\' in name or PurePosixPath(name).is_absolute() or '..' in PurePosixPath(name).parts:
            raise ValueError('Unsafe artifact path')
        if not isinstance(sha, str) or not re.fullmatch(r'[0-9a-f]{64}', sha):
            raise ValueError('Invalid artifact file digest')
    actual = files(directory)
    if actual != declared:
        missing = sorted(set(declared) - set(actual))
        extra = sorted(set(actual) - set(declared))
        changed = sorted(k for k in actual.keys() & declared.keys() if actual[k] != declared[k])
        raise ValueError(f'Artifact differs from tested files: missing={missing}, extra={extra}, changed={changed}')
    marker = json.loads((directory / 'deployment.json').read_text(encoding='utf-8'))
    if marker != dict(source=source, repository=repository):
        raise ValueError('Deployment marker does not identify the tested commit')
    page = (directory / 'index.html').read_text(encoding='utf-8')
    if REVISION_LINK.findall(page) != [revision_link(source, repository)]:
        raise ValueError('Build source link does not identify the tested commit')
    versions = VERSION.findall(page)
    if len(versions) != 1 or KEPT.findall((directory / 'sw.js').read_text(encoding='utf-8')) != [kept(versions[0], declared)]:
        raise ValueError('The service worker does not keep the files of this version')
    # All exported icons must be present, not just those the page asks for.
    icons = json.loads((directory / 'icon-hashes.json').read_text(encoding='utf-8'))['files']
    for name, sha in icons.items():
        if declared.get(name) != sha:
            raise ValueError(f'Missing or inconsistent icon: {name}')
    return manifest


def prepare(directory, source, repository):
    manifest = verify(directory, source, repository)
    head = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip()
    if head != source:
        raise ValueError('Source checkout does not match the tested artifact')
    archive = directory / 'source.tar.gz'
    if archive.exists():
        raise ValueError('Source archive must be created from the verified checkout, not reused')
    subprocess.run(['git', 'archive', '--format=tar.gz', f'--output={archive.resolve()}', source], cwd=ROOT, check=True)
    manifest['files']['source.tar.gz'] = digest(archive)
    write_json(directory / MANIFEST, manifest)
    verify(directory, source, repository)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('action', choices=['seal', 'verify', 'prepare'])
    parser.add_argument('directory', type=Path)
    parser.add_argument('--sha', default=os.environ.get('GITHUB_SHA'))
    parser.add_argument('--repository', default=os.environ.get('GITHUB_REPOSITORY', 'senegrom/TheoreticalRacing'))
    args = parser.parse_args()
    if args.action == 'seal':
        try:
            commit = subprocess.check_output(['git', 'show', '-s', '--format=%H %ct', args.sha or 'HEAD'], cwd=ROOT, text=True, stderr=subprocess.DEVNULL)
            args.sha, version = commit.split()
        except (OSError, subprocess.CalledProcessError):
            version = 0  # a source archive
        if int(version) > time.time():
            raise ValueError('The commit is dated in the future: until then no newer version could take the place of this one')
        seal(args.directory, args.sha, args.repository, version)
    else:
        {'verify': verify, 'prepare': prepare}[args.action](args.directory, args.sha, args.repository)
    print(f'{args.action}: {args.directory} ({args.sha or "local, unversioned"})')


if __name__ == '__main__':
    main()
