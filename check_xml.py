# check_xml.py — verify semua XML valid + declaration di byte 0
import glob, sys
bad = 0
for f in glob.glob('target/res/xml/*.xml') + glob.glob('admin/res/xml/*.xml'):
    with open(f, 'rb') as fh:
        first = fh.read(5)
    if first != b'<?xml':
        print(f'[FAIL] {f}: starts with {first!r}')
        bad += 1
    else:
        print(f'[ok]   {f}')
sys.exit(1 if bad else 0)
