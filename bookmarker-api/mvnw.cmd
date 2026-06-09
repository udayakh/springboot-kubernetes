@REM Maven Wrapper script for Windows
@echo off
setlocal enabledelayedexpansion

set SCRIPT_DIR=%~dp0
set MAVEN_WRAPPER_PROPERTIES=%SCRIPT_DIR%.mvn\wrapper\maven-wrapper.properties

for /f "tokens=2 delims==" %%a in ('findstr "distributionUrl" "%MAVEN_WRAPPER_PROPERTIES%"') do set DISTRIBUTION_URL=%%a

echo Using Maven from: %DISTRIBUTION_URL%

set MAVEN_CMD=mvn
where mvn >nul 2>&1
if %errorlevel% == 0 (
    mvn %*
) else (
    echo Maven not found on PATH. Please install Maven 3.9+ and add it to your PATH.
    echo Download: https://maven.apache.org/download.cgi
    exit /b 1
)
