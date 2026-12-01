#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
mkdir -p out
javac --release 17 -encoding UTF-8 -d out src/ru/edu/pr08/*.java
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out ru.edu.pr08.SelfCheck "$@"
