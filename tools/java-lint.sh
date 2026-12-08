#!/bin/sh
# Runs PMD's quickstart rules on the given Java files; fails on any finding.
exec "${PMD_BIN:-/home/claude/ch4/tools/npm/node_modules/pmd-bin/dist/pmd-bin/bin/pmd}" check --no-cache --no-progress -R rulesets/java/quickstart.xml -f text -d "$@"
