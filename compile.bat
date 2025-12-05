@echo off
echo ============================================
echo    Distributed P2P Chat System - Compiler
echo ============================================
echo.

REM Create bin directory if it doesn't exist
if not exist "bin" mkdir bin

echo Compiling Java files...
echo.

REM Compile all Java files
javac -d bin -sourcepath src/main/java src/main/java/com/p2pchat/Main.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ============================================
    echo    Compilation Successful!
    echo ============================================
    echo.
    echo To run the application, use: run.bat
    echo Or run: java -cp bin com.p2pchat.Main
) else (
    echo.
    echo ============================================
    echo    Compilation Failed!
    echo ============================================
    echo Please check the error messages above.
)

pause
