#!/bin/sh
# Runs PMD's quickstart rules on the given Java files; fails on any finding.
# Set PMD_BIN to PMD's bin/pmd (download PMD from https://pmd.github.io), or put pmd on your PATH.
exec "${PMD_BIN:-pmd}" check --no-cache --no-progress -R rulesets/java/quickstart.xml -f text -d "$@"
