#!/bin/sh
# Lite scan: SK084-R01 and SK084-R03 for GitLab CI and Azure Pipelines files.
# usage: sh scan.sh FILE...
dir=$(dirname "$0")
if [ "$#" -eq 0 ]; then
  echo "usage: sh scan.sh FILE..." >&2
  exit 2
fi
status=0
for file in "$@"; do
  if [ ! -f "$file" ]; then
    echo "scan.sh: cannot read file: $file" >&2
    exit 2
  fi
  for rule in r01 r03; do
    awk -v name="$file" -f "$dir/$rule.awk" "$file" || status=1
  done
done
exit "$status"
