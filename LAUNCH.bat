@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

title Voice Automation Hub - Launcher
color 0B
cls

echo.
echo ========================================
echo   VOICE AUTOMATION HUB
echo   Starting Application...
echo ========================================
echo.

REM ---- 1. Java 17+ -------------------------------------------------------
echo [1/5] Checking Java...
REM A JAVA_HOME pointing at an uninstalled JDK breaks the Maven wrapper. Ignore it
REM and fall back to the java on PATH.
if defined JAVA_HOME (
    if not exist "%JAVA_HOME%\bin\java.exe" (
        echo [WARN] JAVA_HOME points to a missing JDK: %JAVA_HOME%
        echo        Ignoring it and using java from PATH.
        set "JAVA_HOME="
    )
)
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java not found. Install Java 17 or newer from https://adoptium.net/
    pause
    exit /b 1
)
set "JAVA_VER="
for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /i "version"') do set "JAVA_VER=%%~v"
for /f "delims=." %%m in ("!JAVA_VER!") do set "JAVA_MAJOR=%%m"
if !JAVA_MAJOR! LSS 17 (
    echo [ERROR] Java !JAVA_VER! found, but Java 17 or newer is required.
    echo         Install it from https://adoptium.net/
    pause
    exit /b 1
)
echo [OK] Java !JAVA_VER!

REM ---- 2. Node.js --------------------------------------------------------
echo [2/5] Checking Node.js...
where node >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Node.js not found. Install the LTS version from https://nodejs.org/
    pause
    exit /b 1
)
echo [OK] Node.js found

REM ---- 3. Backend --------------------------------------------------------
echo.
echo [3/5] Starting backend (port 8080)...
start "Backend Server" /min cmd /k "cd /d "%~dp0backend" && call mvnw.cmd spring-boot:run"

REM ---- 4. Frontend -------------------------------------------------------
echo [4/5] Starting frontend (port 3000)...
cd /d "%~dp0frontend"
if not exist "node_modules" (
    echo        Installing frontend dependencies, first run only...
    call npm install
    if errorlevel 1 (
        echo [ERROR] npm install failed. See the messages above.
        pause
        exit /b 1
    )
)
start "Frontend Server" /min cmd /k "cd /d "%~dp0frontend" && call npm run dev"
cd /d "%~dp0"

REM ---- 5. Wait until both servers answer ---------------------------------
echo [5/5] Waiting for servers (first run can take a few minutes)...
set /a tries=0
:wait_backend
curl -s -f -o nul http://localhost:8080/api/health
if errorlevel 1 (
    set /a tries+=1
    if !tries! GEQ 180 goto timeout_error
    timeout /t 2 /nobreak >nul
    goto wait_backend
)
echo [OK] Backend is up
:wait_frontend
curl -s -f -o nul http://localhost:3000
if errorlevel 1 (
    set /a tries+=1
    if !tries! GEQ 180 goto timeout_error
    timeout /t 2 /nobreak >nul
    goto wait_frontend
)
echo [OK] Frontend is up

start http://localhost:3000

echo.
echo ========================================
echo   Application Started!
echo ========================================
echo.
echo   Frontend: http://localhost:3000
echo   Backend:  http://localhost:8080/api/health
echo.
echo   Keep the Backend and Frontend windows open.
echo   Press any key to close this launcher...
pause >nul
endlocal
exit /b 0

:timeout_error
echo.
echo [ERROR] The servers did not start within 6 minutes.
echo         Check the "Backend Server" and "Frontend Server" windows for errors.
pause
endlocal
exit /b 1
