#!/bin/bash

echo "============================================"
echo "   Distributed P2P Chat System - Compiler"
echo "============================================"
echo

# Create bin directory if it doesn't exist
mkdir -p bin

echo "Compiling Java files..."
echo

# Compile all Java files
javac -d bin -sourcepath src/main/java src/main/java/com/p2pchat/Main.java

if [ $? -eq 0 ]; then
    echo
    echo "============================================"
    echo "   Compilation Successful!"
    echo "============================================"
    echo
    echo "To run the application, use: ./run.sh"
    echo "Or run: java -cp bin com.p2pchat.Main"
else
    echo
    echo "============================================"
    echo "   Compilation Failed!"
    echo "============================================"
    echo "Please check the error messages above."
fi
