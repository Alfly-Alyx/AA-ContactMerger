#!/usr/bin/env bash
# Signs the APK of the GitHub edition so that it can replace, and be replaced by,
# the Google Play edition without being uninstalled (the application data is kept).
#
#  - Android 9 and later: the APK is signed with the common key, the one Google Play
#    uses too. The lineage proves that it succeeds the key of version 1.1, so 1.1
#    installs accept the update.
#  - Android 6 to 8: key rotation does not exist, the key of version 1.1 is used.
#
# Usage: sign-github-apk.sh <unsigned.apk> <signed.apk> <lineage>
# Environment: OLD_KEYSTORE OLD_KEYSTORE_PASSWORD OLD_KEY_ALIAS OLD_KEY_PASSWORD
#              NEW_KEYSTORE NEW_KEYSTORE_PASSWORD NEW_KEY_ALIAS NEW_KEY_PASSWORD
#              OLD_CERT_SHA256 NEW_CERT_SHA256 (expected certificates)
set -euo pipefail

input=$1 output=$2 lineage=$3
apksigner=$(ls "$ANDROID_HOME"/build-tools/*/apksigner | sort -V | tail -n 1)

"$apksigner" sign \
  --ks "$OLD_KEYSTORE" --ks-key-alias "$OLD_KEY_ALIAS" \
  --ks-pass env:OLD_KEYSTORE_PASSWORD --key-pass env:OLD_KEY_PASSWORD \
  --next-signer \
  --ks "$NEW_KEYSTORE" --ks-key-alias "$NEW_KEY_ALIAS" \
  --ks-pass env:NEW_KEYSTORE_PASSWORD --key-pass env:NEW_KEY_PASSWORD \
  --lineage "$lineage" --rotation-min-sdk-version 28 \
  --out "$output" "$input"

# check <expected SHA-256> <apksigner verify options...>
check() {
  local expected=$1 certs actual
  shift
  certs=$("$apksigner" verify --print-certs "$@" "$output")
  echo "$certs"
  actual=$(grep 'certificate SHA-256 digest' <<< "$certs" | awk '{print $NF}' | sort -u)
  if [ "$actual" != "$expected" ]; then
    echo "::error::Certificat inattendu ($*) : « $actual » au lieu de « $expected ». Android refuserait la mise à jour."
    exit 1
  fi
}
check "$OLD_CERT_SHA256" --min-sdk-version 23 --max-sdk-version 27
check "$NEW_CERT_SHA256" --min-sdk-version 28
