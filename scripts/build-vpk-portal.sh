#!/bin/bash
# Portal flavor VPK: the shared extras (scripts/vpk) with Portal's own GamepadUI (scripts/vpk-portal,
# from misyltoad/HL2-GamepadUI game/mod_portal) laid over it. Output goes into the portal flavor's own assets.
set -e
cd "$(dirname "$0")/.."

TMP=$(mktemp -d)
cp -r scripts/vpk/. "$TMP/"
rm -rf "$TMP/gamepadui"
cp -r scripts/vpk-portal/gamepadui scripts/vpk-portal/materials "$TMP/"
[ -d scripts/vpk-portal/resource ] && cp -r scripts/vpk-portal/resource/. "$TMP/resource/"

mkdir -p app/src/portal/assets
python3 scripts/build-vpk.py "$TMP" app/src/portal/assets/extras_dir.vpk
rm -rf "$TMP"

VPKSHA=$(sha1sum app/src/portal/assets/extras_dir.vpk | cut -d ' ' -f 1)
echo "Portal VPK sha1sum = $VPKSHA"
cat > app/src/portal/res/values/vpk.xml <<XML
<?xml version="1.0" encoding="utf-8"?>
<resources>
	<string name="vpk_name" translatable="false">extras_dir.vpk</string>
	<string name="vpk_checksum" translatable="false">$VPKSHA</string>
</resources>
XML
