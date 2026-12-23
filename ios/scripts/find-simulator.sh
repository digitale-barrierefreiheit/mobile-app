#!/bin/sh
#
# Prints the identifier of the simulator in which the iOS app is built, tested
# or started.
#
# Usage: find-simulator.sh <oldest iOS> <family> <preferred name> [<name>]
#
# Without a name, the script takes the newest installed generation of iOS, for
# example 27, and there the preferred simulator or, if it is missing, the first
# one of the family (iPhone or iPad) with the newest version. The version alone
# does not decide, because iOS 27.1 only exists for the iPhone Duo. That one is
# the last choice: VoiceOver and other accessibility tools cannot read its
# screen in the simulator (known issue 187148389 of Xcode 27.2).
#
# With a name, only a simulator of exactly this name counts. The choice and all
# problems are reported on the error output, so that the standard output
# carries nothing but the identifier.

set -eu

oldestVersion=$1
family=$2
preferredName=$3
requiredName=${4:-}
lastChoiceName='iPhone Duo'

# Prints "<iOS version>|<name>|<identifier>" for every installed simulator on
# which the app runs, in the order of simctl.
list_simulators() {
  printf '%s\n' "$installedDevices" | awk -v oldest="$oldestVersion" '
    /^-- / { version = $2 == "iOS" ? $3 : 0 }
    version + 0 >= oldest && match($0, /\([0-9A-F]+-[0-9A-F]+-[0-9A-F]+-[0-9A-F]+-[0-9A-F]+\)/) {
      name = substr($0, 1, RSTART - 2)
      sub(/^ +/, "", name)
      print version "|" name "|" substr($0, RSTART + 1, RLENGTH - 2)
    }'
}

# Reads the lines of list_simulators and prints the best one that fits, or
# nothing if none does. The parts of the rank count in this order: generation
# of iOS, preferred name, any name but the last choice, version of iOS.
choose_simulator() {
  awk -F '|' -v family="$family" -v preferred="$preferredName" -v required="$requiredName" \
    -v lastChoice="$lastChoiceName" '
    required == "" ? index($2, family) == 1 : $2 == required {
      split($1, number, ".")
      rank = number[1] * 10000 + ($2 == preferred) * 2000 + ($2 != lastChoice) * 1000 + number[2]
      if (rank > bestRank) { bestRank = rank; best = $0 }
    }
    END { if (best != "") print best }'
}

# Explains why no simulator was found and what helps.
explain_missing_simulator() {
  if [ -n "$requiredName" ] && [ -n "$simulators" ]; then
    echo "There is no simulator '$requiredName' with iOS $oldestVersion or newer. Installed are:"
    printf '%s\n' "$simulators" | awk -F '|' '{ print "  " $2 " (iOS " $1 ")" }'
  else
    echo "No $family simulator with iOS $oldestVersion or newer is installed."
    echo "Install the one for your Xcode with: xcodebuild -downloadPlatform iOS"
  fi
}

installedDevices=$(xcrun simctl list devices available)
simulators=$(list_simulators)
simulator=$(printf '%s\n' "$simulators" | choose_simulator)

if [ -z "$simulator" ]; then
  explain_missing_simulator >&2
  exit 1
fi

IFS='|' read -r version name identifier <<SIMULATOR
$simulator
SIMULATOR
echo "Using the simulator '$name' (iOS $version)." >&2
echo "$identifier"
