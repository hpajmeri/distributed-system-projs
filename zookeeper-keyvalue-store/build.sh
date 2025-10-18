#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
echo "Running mvn package (generate Thrift sources then compile)"
mvn -B package -DskipTests
