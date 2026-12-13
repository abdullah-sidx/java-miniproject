@echo off
setlocal
cd /d "%~dp0"

set "JAVA_EXE="
set "JAVAC_EXE="

if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
    set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
    set "JAVAC_EXE=%JAVA_HOME%\bin\javac.exe"
)

if not defined JAVAC_EXE (
    for /f "delims=" %%J in ('where javac 2^>nul') do if not defined JAVAC_EXE set "JAVAC_EXE=%%J"
)
if not defined JAVA_EXE if defined JAVAC_EXE (
    for %%D in ("%JAVAC_EXE%") do set "JAVA_EXE=%%~dpDjava.exe"
)

if not defined JAVAC_EXE if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\javac.exe" (
    set "JAVA_EXE=%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe"
    set "JAVAC_EXE=%ProgramFiles%\Android\Android Studio\jbr\bin\javac.exe"
)
if not defined JAVAC_EXE if exist "%LOCALAPPDATA%\Programs\Android Studio\jbr\bin\javac.exe" (
    set "JAVA_EXE=%LOCALAPPDATA%\Programs\Android Studio\jbr\bin\java.exe"
    set "JAVAC_EXE=%LOCALAPPDATA%\Programs\Android Studio\jbr\bin\javac.exe"
)
if not defined JAVAC_EXE if exist "%ProgramFiles%\Java\jdk-17\bin\javac.exe" (
    set "JAVA_EXE=%ProgramFiles%\Java\jdk-17\bin\java.exe"
    set "JAVAC_EXE=%ProgramFiles%\Java\jdk-17\bin\javac.exe"
)

if not defined JAVAC_EXE (
    echo No JDK found. Install a JDK 17+ or set JAVA_HOME, then run this file again.
    exit /b 1
)

if not exist "out" mkdir "out"
"%JAVAC_EXE%" -encoding UTF-8 -d out -sourcepath src src\com\bank\atm\Main.java
if errorlevel 1 (
    echo Compilation failed.
    exit /b 1
)

"%JAVA_EXE%" -cp out com.bank.atm.Main
