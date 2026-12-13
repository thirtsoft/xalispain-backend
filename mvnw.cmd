@echo off
setlocal

set "BASE_DIR=%~dp0"
set "MAVEN_VERSION=3.10.2"
set "MAVEN_DIR=%BASE_DIR%.mvn\wrapper\apache-maven-%MAVEN_VERSION%"
set "MAVEN_ZIP=%BASE_DIR%.mvn\wrapper\apache-maven-%MAVEN_VERSION%-bin.zip"
set "MAVEN_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip"

if not exist "%MAVEN_DIR%\bin\mvn.cmd" (
    echo Initialisation de Maven %MAVEN_VERSION%...
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -UseBasicParsing '%MAVEN_URL%' -OutFile '%MAVEN_ZIP%'"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -Force '%MAVEN_ZIP%' '%BASE_DIR%.mvn\wrapper'"
)

call "%MAVEN_DIR%\bin\mvn.cmd" %*
endlocal
