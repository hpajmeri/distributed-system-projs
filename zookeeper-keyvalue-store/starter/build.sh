#!/bin/bash

set -euo pipefail

source settings.sh

JAVA_CC=${JAVA_HOME}/bin/javac
THRIFT_CC=/opt/bin/thrift

export CLASSPATH=".:gen-java/:lib/*"

echo --- Cleaning
rm -f *.class
rm -fr gen-java

echo --- Compiling Thrift IDL
$THRIFT_CC --version &> /dev/null || {
    echo "Thrift compiler not found at $THRIFT_CC"
    exit 1
}
$THRIFT_CC --version
$THRIFT_CC --gen java:generated_annotations=suppress ../../zookeeper-keyvalue-store/db.thrift

echo --- Compiling Java
$JAVA_CC -version
$JAVA_CC gen-java/*.java
$JAVA_CC *.java

echo --- Done
