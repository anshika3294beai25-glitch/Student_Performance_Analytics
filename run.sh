#!/bin/bash
# ====================================================================
# Student Performance Analytics Tool - Launch Script
# Course: Programming in Java (25CSE0202) - Chitkara University
# B.E. CSE (AI & ML) - 3rd Semester
# ====================================================================

# Resolve Java 21+ executable
if [ -z "$JAVA_HOME" ]; then
    if [ -d "/Library/Java/JavaVirtualMachines/jdk-26.jdk/Contents/Home" ]; then
        export JAVA_HOME="/Library/Java/JavaVirtualMachines/jdk-26.jdk/Contents/Home"
    elif [ -x "/usr/libexec/java_home" ]; then
        export JAVA_HOME=$(/usr/libexec/java_home 2>/dev/null)
    fi
fi

if [ -n "$JAVA_HOME" ]; then
    JAVA_CMD="$JAVA_HOME/bin/java"
else
    JAVA_CMD="java"
fi

JAR_FILE="target/student-performance-analytics.jar"

if [ ! -f "$JAR_FILE" ]; then
    echo "JAR file not found. Building project with Maven..."
    ./mvnw package -DskipTests
fi

echo "Launching Student Performance Analytics Tool..."
exec "$JAVA_CMD" -jar "$JAR_FILE" "$@"
