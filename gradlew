#!/usr/bin/env bash
# Gheymat bootstrap launcher. This project intentionally does not bundle the
# official Gradle Wrapper JAR; this script downloads the pinned Gradle binary
# distribution and invokes it. CI installs the same pinned Gradle version.
set -euo pipefail

GRADLE_VERSION="9.6.0"
GRADLE_HOME_BASE="${GRADLE_USER_HOME:-${HOME}/.gradle}/wrapper/dists/gradle-${GRADLE_VERSION}-bin/gheymat-bootstrap"
GRADLE_HOME="${GRADLE_HOME_BASE}/gradle-${GRADLE_VERSION}"
GRADLE_BIN="${GRADLE_HOME}/bin/gradle"

if [[ ! -x "${GRADLE_BIN}" ]]; then
  for tool in curl unzip; do
    if ! command -v "${tool}" >/dev/null 2>&1; then
      echo "Required tool not found: ${tool}" >&2
      exit 1
    fi
  done

  mkdir -p "${GRADLE_HOME_BASE}"
  TMP_DIR="$(mktemp -d "${TMPDIR:-/tmp}/gheymat-gradle.XXXXXX")"
  cleanup() { rm -rf "${TMP_DIR}"; }
  trap cleanup EXIT

  echo "Downloading Gradle ${GRADLE_VERSION}..."
  curl --fail --location --retry 3 --output "${TMP_DIR}/gradle.zip" \
    "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"
  unzip -q "${TMP_DIR}/gradle.zip" -d "${TMP_DIR}"
  rm -rf "${GRADLE_HOME}"
  mv "${TMP_DIR}/gradle-${GRADLE_VERSION}" "${GRADLE_HOME}"
fi

exec "${GRADLE_BIN}" "$@"
