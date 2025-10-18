#!/bin/bash

# Minimal settings to point to a JDK 11 install. Adjust JAVA_HOME if necessary.
if [ -z "${JAVA_HOME:-}" ]; then
    # try common locations
    if [ -d "/usr/lib/jvm/java-11-openjdk" ]; then
        export JAVA_HOME="/usr/lib/jvm/java-11-openjdk"
    elif [ -d "/Library/Java/JavaVirtualMachines/temurin-11.jdk/Contents/Home" ]; then
        export JAVA_HOME="/Library/Java/JavaVirtualMachines/temurin-11.jdk/Contents/Home"
    fi
fi

if [ -z "${JAVA_HOME:-}" ]; then
    echo "Please set JAVA_HOME to a Java 11 JDK installation"
    exit 1
fi

ZKSTRING=localhost:2181
