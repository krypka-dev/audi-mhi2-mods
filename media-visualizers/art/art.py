#!/usr/bin/env python3
"""Sprites -> media-visualizers/png. Needs playwright and Chrome; the PNGs are in git, so the JAR builds without this."""
import base64, os, sys
from pathlib import Path
from playwright.sync_api import sync_playwright
H=Path(__file__).resolve().parent; O=H.parent/'png'; O.mkdir(exist_ok=True)
with sync_playwright() as p:
    b=p.chromium.launch(executable_path=os.environ.get('CHROME') or None, args=['--no-sandbox']); g=b.new_page(); g.goto((H/'art.html').as_uri())
    for n in g.evaluate('names'):
        d=base64.b64decode(g.evaluate('n=>make(n)',n).split(',')[1]); (O/(n+'.png')).write_bytes(d); print(n,len(d))
    b.close()
