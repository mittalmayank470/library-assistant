#!/bin/bash
# ==============================================================================
# Quick Start Script for Library Management System
# ==============================================================================

# Ensure we are in the project root directory
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"

echo "==============================================================="
echo "   Starting Library Management System (Core Java & Web UI)     "
echo "==============================================================="

# Find Java compiler and runtime
if command -v javac >/dev/null 2>&1 && command -v java >/dev/null 2>&1; then
    JAVAC="javac"
    JAVA="java"
elif [ -d "/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home/bin" ]; then
    JAVAC="/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home/bin/javac"
    JAVA="/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home/bin/java"
else
    echo "[Error] Java Development Kit (JDK) not found. Please ensure Java is installed."
    exit 1
fi

# Step 1: Compile backend classes
echo "[1/2] Compiling Java source files..."
$JAVAC backend/src/*.java
if [ $? -ne 0 ]; then
    echo "[Error] Compilation failed."
    exit 1
fi
echo "      Compilation successful!"

# Step 2: Run the Main application
echo "[2/2] Launching backend server..."
echo "---------------------------------------------------------------"
$JAVA -cp backend/src Main
