#!/bin/bash
set -e

cd "$(dirname "$0")/.."

python3 scripts/build-vpk.py scripts/vpk app/src/main/assets/extras_dir.vpk

VPKSHA=$(sha1sum app/src/main/assets/extras_dir.vpk | cut -d ' ' -f 1)
echo "VPK sha1sum = $VPKSHA"

sed -i "s|\(name=\"vpk_checksum\"[^>]*>\)[^<]*|\1$VPKSHA|" app/src/main/res/values/vpk.xml
