#!/usr/bin/env python3
# Extract a standalone VPK (version 1 or 2, embedded data) into a directory tree.
#
# Usage: extract-vpk.py <input.vpk> <output-dir>

import os
import struct
import sys

VPK_SIGNATURE = 0x55AA1234
VPK_EMBEDDED_ARCHIVE = 0x7FFF


def read_cstring(data, offset):
    end = data.index(b'\0', offset)
    return data[offset:end].decode('utf-8'), end + 1


def extract_vpk(vpk_path, output_dir):
    data = open(vpk_path, 'rb').read()
    signature, version, tree_size = struct.unpack_from('<III', data, 0)
    if signature != VPK_SIGNATURE:
        raise SystemExit('%s: not a VPK (bad signature)' % vpk_path)

    if version == 2:
        header_size = 28
        _, _, _, file_data_size, _, _, _ = struct.unpack_from('<IIIIIII', data, 0)
    elif version == 1:
        header_size = 12
        file_data_size = len(data) - header_size - tree_size
    else:
        raise SystemExit('%s: unsupported VPK version %d' % (vpk_path, version))

    tree_offset = header_size
    data_offset = header_size + tree_size
    tree_end = tree_offset + tree_size

    count = 0
    offset = tree_offset
    while offset < tree_end:
        extension, offset = read_cstring(data, offset)
        if extension == '':
            break

        while offset < tree_end:
            path, offset = read_cstring(data, offset)
            if path == '':
                break

            while offset < tree_end:
                name, offset = read_cstring(data, offset)
                if name == '':
                    break

                crc, preload, archive, entry_offset, length, terminator = struct.unpack_from('<IHHIIH', data, offset)
                offset += 18
                preload_data = data[offset:offset + preload]
                offset += preload

                if archive != VPK_EMBEDDED_ARCHIVE:
                    raise SystemExit('%s: external archive %d is not supported' % (vpk_path, archive))

                body = data[data_offset + entry_offset:data_offset + entry_offset + length]
                full_path = (path + '/' if path else '') + name + '.' + extension
                destination = os.path.join(output_dir, full_path)
                os.makedirs(os.path.dirname(destination), exist_ok=True)
                with open(destination, 'wb') as handle:
                    handle.write(preload_data + body)
                count += 1

    print('%s: extracted %d files to %s' % (vpk_path, count, output_dir))


if __name__ == '__main__':
    if len(sys.argv) != 3:
        raise SystemExit('usage: %s <input.vpk> <output-dir>' % sys.argv[0])

    extract_vpk(sys.argv[1], sys.argv[2])
