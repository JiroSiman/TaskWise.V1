@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

if not exist "bin" mkdir "bin"

set "SOURCES="
for %%f in (src\*.java) do set "SOURCES=!SOURCES! %%f"

echo Compiling TaskWise...
javac -cp "lib/*" -d bin !SOURCES!
if errorlevel 1 (
    echo.
    echo Compilation failed. Check the error messages above.
    pause
    exit /b 1
)

echo.
echo Starting TaskWise...
java -cp "bin;lib/*" Main

if errorlevel 1 (
    echo.
    echo TaskWise stopped with an error.
    pause
)
endlocal
