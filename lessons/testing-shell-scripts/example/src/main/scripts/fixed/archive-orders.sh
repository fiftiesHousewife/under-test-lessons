#!/usr/bin/env bash
# FIXED: the nightly archive of the shop's orders. It compresses the day's orders file, uploads it to the archive,
# and deletes the local copies only once the upload has worked; a failed upload keeps them and ends in an error.
# Usage: archive-orders.sh <orders file> <archive address>
set -euo pipefail

orders="$1"
address="$2"
archive="orders-$(date +%Y-%m-%d).csv.gz"

gzip --stdout "$orders" > "$archive"
if ! curl --fail --silent --show-error --upload-file "$archive" "$address/$archive"; then
    echo "upload failed: kept $orders and $archive" >&2
    exit 1
fi
rm "$orders" "$archive"
echo "archived $orders as $archive"
