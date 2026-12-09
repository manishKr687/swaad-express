#!/bin/sh
# Fails if any Java file is not in google-java-format layout.
# Set GJF_JAR to the path of google-java-format-<version>-all-deps.jar
# (download it from https://github.com/google/google-java-format/releases).
: "${GJF_JAR:?Set GJF_JAR to your google-java-format all-deps jar}"
exec java -jar "$GJF_JAR" --dry-run --set-exit-if-changed "$@"
