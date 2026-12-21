#!/usr/bin/env bash
# Builds a signed release of the School Estate Android app and distributes it via Firebase App Distribution.
#
#   scripts/release.sh "What changed in this build"
#
# Needs, all kept outside git:
#   androidApp/google-services.json                          the Firebase project's Android app config
#   ~/.school-management-system/keystore.properties          the signing key
#   ~/.school-management-system/firebase-distribution.json   service account with Firebase App Distribution Admin role
#
# Optional environment variables:
#   SCHOOL_API_URL      default https://school-api.eleliafrika.com/api/v1
#   SCHOOL_TESTERS      default "school_testers"
#   SCHOOL_FIREBASE_KEY default ~/.school-management-system/firebase-distribution.json
set -euo pipefail
cd "$(dirname "$0")/.."

notes=${1:-"New School Estate build"}
api=${SCHOOL_API_URL:-https://school-api.eleliafrika.com/api/v1}
group=${SCHOOL_TESTERS:-school_testers}
key=${SCHOOL_FIREBASE_KEY:-$HOME/.school-management-system/firebase-distribution.json}

fail() { echo "release: $*" >&2; exit 1; }
[ -f androidApp/google-services.json ] || fail "androidApp/google-services.json is missing"
[ -f "$HOME/.school-management-system/keystore.properties" ] || [ -n "${SCHOOL_KEYSTORE_PROPERTIES:-}" ] || fail "no signing key: ~/.school-management-system/keystore.properties is missing"
[ -f "$key" ] || fail "no Firebase upload key at $key"
command -v npx >/dev/null || fail "npx (Node.js) is needed for firebase-tools"

app_id=$(python3 -I -c '
import json
d = json.load(open("androidApp/google-services.json"))
ids = [c["client_info"]["mobilesdk_app_id"] for c in d["client"] if c["client_info"]["android_client_info"]["package_name"] == "com.schoolestate.android"]
print(ids[0] if ids else "")')
[ -n "$app_id" ] || fail "google-services.json has no app for com.schoolestate.android"

# Monotonic version code (minutes since 2026-01-01) so updates always install cleanly over prior builds.
version_code=$(( ($(date +%s) - 1767225600) / 60 ))

if [ -z "${JAVA_HOME:-}" ]; then
  JAVA_HOME=$(ls -d "$HOME"/.gradle/jdks/jdk-17* 2>/dev/null | head -1 || true)
  [ -n "${JAVA_HOME:-}" ] && export JAVA_HOME
fi
export ANDROID_HOME=${ANDROID_HOME:-$HOME/Android/Sdk}

echo "Building School Estate version $version_code for $api"
./gradlew --no-daemon -q :androidApp:assembleRelease -PschoolApiUrl="$api" -PschoolVersionCode="$version_code"
apk=androidApp/build/outputs/apk/release/androidApp-release.apk
[ -f "$apk" ] || fail "no signed release APK produced at $apk"

echo "Distributing to Firebase App Distribution group \"$group\""
GOOGLE_APPLICATION_CREDENTIALS="$key" npx --yes firebase-tools@16 appdistribution:distribute "$apk" \
  --app "$app_id" --groups "$group" --release-notes "$notes"
