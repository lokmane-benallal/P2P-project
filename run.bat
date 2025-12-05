@echo off
echo ============================================
echo    Distributed P2P Chat System
echo ============================================
echo.

REM Check if bin directory exists
if not exist "bin" (
    echo Error: bin directory not found. Please compile first using compile.bat
    pause
    exit /b 1
)

REM Check if compiled classes exist
if not exist "bin\com\p2pchat\Main.class" (
    echo Error: Compiled classes not found. Please compile first using compile.bat
    pause
    exit /b 1
)

echo Starting P2P Chat...
echo.

java -cp bin com.p2pchat.Main

pause
