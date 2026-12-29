# Script manual fix — jalankan di repo lokal sebelum push
#!/bin/bash
# fix-xml.sh
for f in target/res/xml/*.xml admin/res/xml/*.xml; do
  [ -f "$f" ] || continue
  python3 - "$f" <<'PY'
import sys
p = sys.argv[1]
d = open(p, 'rb').read()
if d.startswith(b'\xef\xbb\xbf'): d = d[3:]
i = d.find(b'<?xml')
if i > 0: d = d[i:]
elif i == -1:
    d = b'<?xml version="1.0" encoding="utf-8"?>\n' + d
open(p, 'wb').write(d)
PY
  echo "[fixed] $f"
done
