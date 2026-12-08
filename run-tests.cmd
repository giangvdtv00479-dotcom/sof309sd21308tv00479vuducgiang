@echo off
setlocal
pushd "%~dp0"

set "MAVEN_CMD=%USERPROFILE%\Downloads\apache-maven-3.10.2-bin\apache-maven-3.10.2\bin\mvn.cmd"
if not exist "%MAVEN_CMD%" (
    where mvn.cmd >nul 2>&1
    if errorlevel 1 (
        echo Maven not found. Update MAVEN_CMD in run-tests.cmd to your Maven bin path.
        popd
        exit /b 1
    )
    set "MAVEN_CMD=mvn.cmd"
)

call "%MAVEN_CMD%" -B -ntp clean test "-Dsurefire.useFile=false"
set "TEST_EXIT=%ERRORLEVEL%"
popd
exit /b %TEST_EXIT%
