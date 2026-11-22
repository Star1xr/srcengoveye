#!/bin/bash
set -e
cd "$(dirname "$0")/.."
chmod +x gradlew
./gradlew assembleDebug
