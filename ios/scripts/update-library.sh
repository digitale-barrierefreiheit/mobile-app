#!/bin/sh
#
# Lets the next build of the iOS app take the newest InCL library.
#
# Usage: update-library.sh
#
# The library has no release yet, so Xcode takes its main branch from GitHub
# (decisions D-45 and D-56 in AGENTS.md). Xcode notes down which commit it has
# taken and keeps this one until somebody asks for a newer one. This script
# writes the newest commit into the note of Xcode. Without a connection, the app
# keeps the library that is already here.

set -eu

library=incl-ios
address=https://github.com/digitale-barrierefreiheit/$library
iosDirectory=$(CDPATH='' cd -- "$(dirname -- "$0")/.." && pwd)
note=$iosDirectory/DigitaleBarrierefreiheit.xcodeproj/project.xcworkspace/xcshareddata/swiftpm/Package.resolved

# Prints the newest commit of the library, or nothing if GitHub cannot be
# reached.
print_newest_commit() {
  git ls-remote "$address" refs/heads/main 2>/dev/null | cut -f 1
}

# Prints the commit that Xcode has noted down for the library.
print_noted_commit() {
  awk -F '"' -v library="$library" '
    $2 == "identity" { isLibrary = $4 == library }
    $2 == "revision" && isLibrary { print $4 }' "$note"
}

if [ ! -f "$note" ]; then
  echo "The first build takes the newest InCL library."
  exit 0
fi

newestCommit=$(print_newest_commit)
if [ -z "$newestCommit" ]; then
  echo "GitHub cannot be reached, so the app keeps the InCL library that is already here." >&2
  exit 0
fi

notedCommit=$(print_noted_commit)
if [ -z "$notedCommit" ]; then
  echo "Xcode has not noted down which InCL library it takes. Look into $note." >&2
  exit 1
fi

if [ "$newestCommit" = "$notedCommit" ]; then
  echo "The InCL library is up to date ($library $newestCommit)."
  exit 0
fi

sed "s/$notedCommit/$newestCommit/" "$note" > "$note.new"
mv "$note.new" "$note"
echo "The next build takes the newest InCL library ($library $newestCommit)."
