@echo off
echo ========================================
echo  Logistics Management System
echo ========================================
echo.
echo Compiling...
javac LogisticsSystem.java

if %errorlevel% neq 0 (
    echo.
    echo Compilation failed!
    echo Make sure Java JDK is installed.
    echo Download from: https://www.oracle.com/java/technologies/downloads/
    pause
    exit /b 1
)

echo Running...
echo.
java LogisticsSystem
pause
