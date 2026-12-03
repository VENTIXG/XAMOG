@echo off
rem ==================================================================
rem  Student Grade Management System - compile and run (Windows)
rem  Requires an installed JDK 17+ with java and javac in the PATH.
rem  This script does not install anything and does not change settings.
rem ==================================================================
setlocal
cd /d "%~dp0"
title Student Grade Management System

where java >nul 2>nul
if errorlevel 1 (
    echo.
    echo [ERROR] The "java" command was not found.
    echo Please install a JDK 17 or newer and make sure its "bin" folder is in the PATH.
    echo.
    pause
    exit /b 1
)

where javac >nul 2>nul
if errorlevel 1 (
    echo.
    echo [ERROR] The Java compiler "javac" was not found.
    echo A JDK is required, not only a JRE. Please install a JDK 17 or newer.
    echo.
    pause
    exit /b 1
)

if not exist "src\Student.java" (
    echo.
    echo [ERROR] The folder "src" with the Java files was not found next to Run.bat.
    echo Current folder: %CD%
    echo.
    echo Did you open Run.bat directly from inside the ZIP file?
    echo First right-click the ZIP file, choose "Extract All", and then
    echo run Run.bat from the extracted folder.
    echo.
    pause
    exit /b 1
)

if not exist "out" mkdir "out"

echo Compiling source files...
javac -encoding UTF-8 -d out src\Student.java src\StudentGradeManager.java src\Main.java
if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed. See the messages above.
    echo.
    pause
    exit /b 1
)

echo Compilation completed. Starting the application...
java -cp out Main
if errorlevel 1 (
    echo.
    echo [ERROR] The application terminated with an error.
    echo.
    pause
    exit /b 1
)

endlocal
