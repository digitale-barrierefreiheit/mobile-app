#!/bin/sh
#
# Puts the newest InCL library for Android into the folder from which the build
# of the app takes it (android/libraries/repository).
#
# Usage: update-library.sh
#
# The library has no release yet, so this script fetches its main branch from
# GitHub and builds it, together with the design system, from which the library
# takes its colors and symbols (decisions D-45 and D-56 in AGENTS.md). It builds
# nothing if nothing has changed there. Without a connection, the app keeps the
# library that is already here.
#
# The build needs JAVA_HOME and ANDROID_HOME, which "make android-library" sets.

set -eu

organization=https://github.com/digitale-barrierefreiheit
library=incl-android
designSystem=design-system
androidDirectory=$(CDPATH='' cd -- "$(dirname -- "$0")/.." && pwd)
librariesDirectory=$androidDirectory/libraries
repository=$librariesDirectory/repository
newRepository=$librariesDirectory/repository-new
stateFile=state.txt

# Brings our copy of the repository $1 to the newest state of its main branch.
fetch_newest() {
  copy=$librariesDirectory/$1
  git init --quiet "$copy" \
    && git -C "$copy" fetch --quiet --depth 1 "$organization/$1.git" main \
    && git -C "$copy" checkout --quiet --force --detach FETCH_HEAD
}

# Prints the commit at which our copy of the repository $1 stands.
commit_of() {
  git -C "$librariesDirectory/$1" rev-parse --short=12 HEAD
}

# Prints from which commits the library was built that is already here, or
# nothing if there is none.
print_published_state() {
  if [ -f "$repository/$stateFile" ]; then cat "$repository/$stateFile"; fi
}

# Builds the library in the state $1 and replaces the previous one with it. The
# library finds the design system beside itself. If the build fails, the
# previous library stays.
publish_library() {
  rm -rf "$newRepository"
  (cd "$librariesDirectory/$library" && ./gradlew publishToMavenLocal --quiet -Dmaven.repo.local="$newRepository")
  echo "$1" > "$newRepository/$stateFile"
  rm -rf "$repository"
  mv "$newRepository" "$repository"
}

mkdir -p "$librariesDirectory"
publishedState=$(print_published_state)

if ! { fetch_newest "$designSystem" && fetch_newest "$library"; }; then
  if [ -z "$publishedState" ]; then
    echo "The InCL library cannot be fetched from $organization, and there is no earlier one here." >&2
    exit 1
  fi
  echo "GitHub cannot be reached, so the app keeps the InCL library that is already here ($publishedState)." >&2
  exit 0
fi

newestState="$library $(commit_of "$library"), $designSystem $(commit_of "$designSystem")"
if [ "$newestState" = "$publishedState" ]; then
  echo "The InCL library is up to date ($newestState)."
  exit 0
fi

echo "Building the InCL library ($newestState). This takes about a minute."
publish_library "$newestState"
