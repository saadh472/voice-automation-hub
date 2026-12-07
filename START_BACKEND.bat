@echo off
setlocal
cd /d "%~dp0backend"

REM A JAVA_HOME pointing at an uninstalled JDK breaks the Maven wrapper; fall back to PATH.
if defined JAVA_HOME (
    if not exist "%JAVA_HOME%\bin\java.exe" (
        echo [WARN] Ignoring JAVA_HOME, it points to a missing JDK: %JAVA_HOME%
        set "JAVA_HOME="
    )
)

echo ========================================
echo   Starting Backend Server (port 8080)
echo ========================================
echo.
call mvnw.cmd spring-boot:run
pause
