#!/usr/bin/env python3
# Build a standalone VPK (version 2, embedded data) from a directory tree.
#
# Usage: build-vpk.py <source-dir> <output.vpk>
#
# The engine mounts EXTRAS_VPK_PATH as both PLATFORM and GAME before the
# gameinfo search paths, so anything packed here overrides the game's own copy.

import os
import struct
import sys
import zlib

VPK_SIGNATURE = 0x55AA1234
VPK_VERSION = 2
VPK_EMBEDDED_ARCHIVE = 0x7FFF
VPK_ENTRY_TERMINATOR = 0xFFFF


def collect_entries(source_dir):
    entries = {}
    for root, _dirs, files in os.walk(source_dir):
        for name in files:
            full_path = os.path.join(root, name)
            relative = os.path.relpath(full_path, source_dir).replace(os.sep, '/')
            if '.' not in relative:
                print('skipping file without extension: %s' % relative, file=sys.stderr)
                continue

            path_and_name, extension = relative.rsplit('.', 1)
            if '/' in path_and_name:
                path, file_name = path_and_name.rsplit('/', 1)
            else:
                path, file_name = '', path_and_name

            entries[(extension, path, file_name)] = full_path

    return entries


def build_vpk(source_dir, output_path):
    entries = collect_entries(source_dir)
    if not entries:
        raise SystemExit('no files found in %s' % source_dir)

    tree = bytearray()
    data = bytearray()

    extensions = sorted({key[0] for key in entries})
    for extension in extensions:
        tree += extension.encode('utf-8') + b'\0'

        paths = sorted({key[1] for key in entries if key[0] == extension})
        for path in paths:
            tree += path.encode('utf-8') + b'\0'

            names = sorted(key[2] for key in entries if key[0] == extension and key[1] == path)
            for name in names:
                full_path = entries[(extension, path, name)]
                with open(full_path, 'rb') as handle:
                    content = handle.read()

                crc = zlib.crc32(content) & 0xFFFFFFFF
                offset = len(data)
                data += content

                tree += name.encode('utf-8') + b'\0'
                tree += struct.pack('<IHHIIH', crc, 0, VPK_EMBEDDED_ARCHIVE, offset, len(content), VPK_ENTRY_TERMINATOR)

            tree += b'\0'  # end of files for this path

        tree += b'\0'  # end of paths for this extension

    tree += b'\0'  # end of extensions

    header = struct.pack(
        '<IIIIIII',
        VPK_SIGNATURE,
        VPK_VERSION,
        len(tree),
        len(data),
        0,  # archive md5 section size
        0,  # other md5 section size
        0,  # signature section size
    )

    with open(output_path, 'wb') as handle:
        handle.write(header)
        handle.write(tree)
        handle.write(data)

    print('%s: %d files, %d bytes' % (output_path, len(entries), len(header) + len(tree) + len(data)))


if __name__ == '__main__':
    if len(sys.argv) != 3:
        raise SystemExit('usage: %s <source-dir> <output.vpk>' % sys.argv[0])

    build_vpk(sys.argv[1], sys.argv[2])
