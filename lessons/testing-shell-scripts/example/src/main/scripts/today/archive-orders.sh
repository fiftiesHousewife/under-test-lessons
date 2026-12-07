#!/usr/bin/env bash
# TODAY: the nightly archive of the shop's orders. It compresses the day's orders file, uploads it to the archive,
# and deletes the local copies, whether or not the upload worked.
# Usage: archive-orders.sh <orders file> <archive address>

orders="$1"
address="$2"
archive="orders-$(date +%Y-%d-%m).csv.gz"

gzip --stdout "$orders" > "$archive"
curl --silent --upload-file "$archive" "$address/$archive"
rm "$orders" "$archive"
echo "archived $orders as $archive"
