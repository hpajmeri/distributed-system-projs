#!/bin/bash
# Minimal helper script to generate Thrift code and compile Java sources.
# Usage: ./build.sh [gen|build|run-fe PORT|run-be FE_HOST FE_PORT BE_PORT|run-client FE_HOST FE_PORT PASSWORD]

set -e
ROOT_DIR=$(cd "$(dirname "$0")" && pwd)
THRIFT_CMD=${THRIFT_CMD:-thrift}
JAVA_CMD=${JAVA_CMD:-java}
JAVAC_CMD=${JAVAC_CMD:-javac}
LIB_DIR="$ROOT_DIR/lib"
GEN_DIR="$ROOT_DIR/gen-java"
BIN_DIR="$ROOT_DIR/bin"
SRC_DIR="$ROOT_DIR/src"

mkdir -p "$BIN_DIR"

case "$1" in
  gen)
    echo "Generating Thrift Java sources..."
    $THRIFT_CMD --gen java -out "$ROOT_DIR" "$ROOT_DIR/a1.thrift"
    echo "Generated to $GEN_DIR"
    ;;
  build)
    echo "Compiling Java sources..."
    # Build a safe classpath: start with generated sources, then append any jars in lib/
    CLASSPATH="$GEN_DIR"
    if [ -d "$LIB_DIR" ]; then
      for f in "$LIB_DIR"/*; do
        # skip if glob didn't match
        [ -e "$f" ] || continue
        CLASSPATH="$CLASSPATH:$f"
      done
    fi
    $JAVAC_CMD -cp "$CLASSPATH" -d "$BIN_DIR" $(find "$SRC_DIR" -name "*.java") $(find "$GEN_DIR" -name "*.java")
    echo "Compiled into $BIN_DIR"
    ;;
  run-fe)
    PORT=${2:-9090}
    echo "Starting FE on port $PORT"
    $JAVA_CMD -cp "$BIN_DIR:$LIB_DIR/*" FENode $PORT
    ;;
  run-be)
    if [ $# -ne 4 ]; then
      echo "Usage: $0 run-be FE_HOST FE_PORT BE_PORT"; exit 1
    fi
    FE_HOST=$2; FE_PORT=$3; BE_PORT=$4
    echo "Starting BE (registering with $FE_HOST:$FE_PORT) on port $BE_PORT"
    $JAVA_CMD -cp "$BIN_DIR:$LIB_DIR/*" BENode $FE_HOST $FE_PORT $BE_PORT
    ;;
  run-client)
    if [ $# -ne 4 ]; then
      echo "Usage: $0 run-client FE_HOST FE_PORT PASSWORD"; exit 1
    fi
    FE_HOST=$2; FE_PORT=$3; PASS=$4
    echo "Running client against $FE_HOST:$FE_PORT"
    $JAVA_CMD -cp "$BIN_DIR:$LIB_DIR/*" Client $FE_HOST $FE_PORT $PASS
    ;;
  *)
    echo "Usage: $0 [gen|build|run-fe PORT|run-be FE_HOST FE_PORT BE_PORT|run-client FE_HOST FE_PORT PASSWORD]"
    exit 1
    ;;
esac
