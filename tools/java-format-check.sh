#!/bin/sh
# Fails if any Java file is not in google-java-format layout.
exec java -jar "${GJF_JAR:-/home/claude/ch4/tools/npm/node_modules/google-java-format/lib/google-java-format-2.0.0-all-deps.jar}" --dry-run --set-exit-if-changed "$@"
