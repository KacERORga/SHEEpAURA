#!/usr/bin/env bash
set -euo pipefail

# SHEEPkAURA - Gradle wrapper bootstrap (Unix)
# Gradle устанавливается в /e/LMstud/GRADEL (Git Bash) или E:\LMstud\GRADEL (Windows)

GRADLE_VERSION=9.2
GRADLE_ZIP=gradle-${GRADLE_VERSION}-bin.zip
GRADLE_ROOT="/e/LMstud/GRADEL"
GRADLE_BIN="$GRADLE_ROOT/gradle-${GRADLE_VERSION}/bin/gradle"

if [[ ! -x "$GRADLE_BIN" ]]; then
    echo ""
    echo "Gradle ${GRADLE_VERSION} не найден в ${GRADLE_ROOT}."
    echo "Loom 1.14.6 требует Gradle >= 9.2, а установлен Gradle 8.11."
    echo ""
    echo "Пожалуйста, установите Gradle 9.2 или новее вручную:"
    echo "  1. Скачайте https://services.gradle.org/distributions/gradle-9.2-bin.zip"
    echo "  2. Распакуйте в E:\LMstud\GRADEL\ (должен быть gradle-9.2\bin\gradle.bat)"
    echo ""
    echo "Или установите через Scoop: scoop install gradle"
    echo ""
    exit 1
fi

exec "$GRADLE_BIN" "$@"