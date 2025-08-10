#!/bin/bash
cd "$(dirname "$0")"

# Find all controller files
find web-api/src/main/java -name "*.java" -type f -exec grep -l "@Override" {} \; | xargs cat | grep -A 1 "@Override"