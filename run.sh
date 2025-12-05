#!/bin/bash

echo "============================================"
echo "   Distributed P2P Chat System"
echo "============================================"
echo

# Check if bin directory exists
if [ ! -d "bin" ]; then
    echo "Error: bin directory not found. Please compile first using ./compile.sh"
    exit 1
fi

# Check if compiled classes exist
if [ ! -f "bin/com/p2pchat/Main.class" ]; then
    echo "Error: Compiled classes not found. Please compile first using ./compile.sh"
    exit 1
fi

echo "Starting P2P Chat..."
echo

java -cp bin com.p2pchat.Main
