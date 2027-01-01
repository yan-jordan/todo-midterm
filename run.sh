#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
find src test -name '*.java' > out/sources
javac --release 17 -encoding UTF-8 -d out @out/sources
if [ "${1:-}" = test ]; then
  exec java -Dfile.encoding=UTF-8 -cp out Acceptance
fi
exec java -Dfile.encoding=UTF-8 -cp out todo.Main
