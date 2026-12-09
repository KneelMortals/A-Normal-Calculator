@echo off
rem Start A Normal Calculator on Windows.
rem
rem On first use this compiles the sources into .\out\classes and then starts
rem the calculator.
rem
rem Usage:
rem   run.cmd              start the interactive calculator
rem   run.cmd "2 + 3 * 4"  evaluate one expression and exit

setlocal
set "PROJECT_DIR=%~dp0"
set "OUT_DIR=%PROJECT_DIR%out"
set "CLASSES=%OUT_DIR%\classes"
set "MAIN_CLASS=com.kneelmortals.calculator.Main"

where javac >nul 2>nul
if not errorlevel 1 goto have_jdk

echo Error: the Java compiler (javac) was not found.
echo Install a JDK 21 or newer from https://adoptium.net/ and try again.
exit /b 1

:have_jdk
echo ==^> Compiling
if exist "%CLASSES%" rmdir /s /q "%CLASSES%"
mkdir "%CLASSES%"
if exist "%OUT_DIR%\sources.txt" del "%OUT_DIR%\sources.txt"
for /r "%PROJECT_DIR%src" %%f in (*.java) do echo "%%f" >> "%OUT_DIR%\sources.txt"
javac -encoding UTF-8 -d "%CLASSES%" "@%OUT_DIR%\sources.txt"
if errorlevel 1 (
  echo Error: the sources did not compile.
  exit /b 1
)

java -cp "%CLASSES%" %MAIN_CLASS% %*
exit /b %ERRORLEVEL%
