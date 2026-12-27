#!/usr/bin/env python3
"""Serves the built site on this computer: python3 web/serve.py [--port 8080]. Any static web host will do as well."""
import argparse
import functools
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path


class SiteHandler(SimpleHTTPRequestHandler):
    # The system's own table can be wrong about these (Windows), and no browser runs a script that is called plain text.
    extensions_map = {**SimpleHTTPRequestHandler.extensions_map, '.js': 'text/javascript', '.webmanifest': 'application/manifest+json'}


class SiteServer(ThreadingHTTPServer):
    # The service worker of a first visit opens more connections at once than the five that may wait by default.
    request_queue_size = 64


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--port', type=int, default=8080)
    parser.add_argument('--bind', default='127.0.0.1')
    parser.add_argument('--directory', type=Path, default=Path(__file__).resolve().parent / 'dist')
    args = parser.parse_args()
    if not (args.directory / 'index.html').is_file():
        parser.error('Build the site first: sh web/build.sh')
    handler = functools.partial(SiteHandler, directory=str(args.directory.resolve()))
    with SiteServer((args.bind, args.port), handler) as server:
        print(f'Theoretical Racing: http://{args.bind}:{server.server_port}/', flush=True)
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass


if __name__ == '__main__':
    main()
