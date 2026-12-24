#!/usr/bin/env python3
"""make.py SRCDIR: the two PNGs as a Java class"""
import os, sys
here = os.path.dirname(os.path.abspath(__file__))
png = lambda n: ','.join(str(b - 256 if b > 127 else b) for b in open(f'{here}/{n}.png', 'rb').read())
open(sys.argv[1] + '/de/audi/tghu/hmi/view/StatusLineIcons.java', 'w').write('package de.audi.tghu.hmi.view; final class StatusLineIcons { '
    + ' '.join('static byte[] %s() { return new byte[]{%s}; }' % (n, png(n)) for n in ('battery', 'fuel')) + ' }')
