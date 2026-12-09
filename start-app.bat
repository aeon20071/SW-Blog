@echo off
setlocal enabledelayedexpansion
title SW-Blog Launcher
cd /d "%~dp0"

set "PORT=8080"
set "URL=http://localhost:%PORT%/"

REM ------------------------------------------------------------------
REM 1. Locate java.exe (JAVA_HOME -> known JDK -> PATH)
REM ------------------------------------------------------------------
set "JAVA_EXE="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
if not defined JAVA_EXE if exist "X:\ENV\JDK17\jdk-17.0.21.1+2\bin\java.exe" set "JAVA_EXE=X:\ENV\JDK17\jdk-17.0.21.1+2\bin\java.exe"
if not defined JAVA_EXE for %%i in (java.exe) do if not defined JAVA_EXE if exist "%%~$PATH:i" set "JAVA_EXE=%%~$PATH:i"
if not defined JAVA_EXE (
  echo [ERROR] java.exe not found.
  echo         Set JAVA_HOME or add JDK 17 bin to PATH.
  pause
  exit /b 1
)
echo [SW-Blog] java : %JAVA_EXE%

REM ------------------------------------------------------------------
REM 2. Locate the newest executable jar in target\
REM ------------------------------------------------------------------
set "JAR="
for /f "delims=" %%f in ('dir /b /o-d "%~dp0target\*.jar" 2^>nul ^| findstr /V /I "original"') do (
  if not defined JAR set "JAR=%~dp0target\%%f"
)
if not defined JAR (
  echo [ERROR] No jar found in "%~dp0target".
  echo         Build the project first ^(IDE Maven panel or mvn package^).
  pause
  exit /b 1
)
echo [SW-Blog] jar  : %JAR%

REM ------------------------------------------------------------------
REM 3. Port already serving -> just open the page
REM ------------------------------------------------------------------
netstat -ano | findstr ":%PORT%" | findstr "LISTENING" >nul
if not errorlevel 1 goto :already_up

REM ------------------------------------------------------------------
REM 4. Make sure MySQL is listening on 3306
REM ------------------------------------------------------------------
set "MYSQL_HOME=X:\ENV\MySQL80\mysql-8.0.28-winx64"
netstat -ano | findstr ":3306" | findstr "LISTENING" >nul
if not errorlevel 1 goto :mysql_up

echo [SW-Blog] MySQL is not listening on 3306, starting it ...
if exist "X:\ENV\start-mysql.bat" (
  call "X:\ENV\start-mysql.bat"
) else (
  echo [WARN] X:\ENV\start-mysql.bat not found, will try to continue anyway.
)

set /a _n=0
:wait_mysql
netstat -ano | findstr ":3306" | findstr "LISTENING" >nul
if not errorlevel 1 goto :mysql_up
set /a _n+=1
if !_n! geq 20 (
  echo [ERROR] MySQL is still not listening on 3306 after 40s.
  echo         Check X:\ENV\MySQL80\mysql-error.log or run X:\ENV\start-mysql.bat manually.
  pause
  exit /b 1
)
ping -n 3 127.0.0.1 >nul 2>&1
goto :wait_mysql

:mysql_up
echo [SW-Blog] MySQL: listening on 3306
if exist "%MYSQL_HOME%\bin\mysql.exe" (
  "%MYSQL_HOME%\bin\mysql.exe" -uroot -p123456 -h127.0.0.1 -P3306 -N -e "select 1" >nul 2>&1
  if errorlevel 1 echo [WARN] MySQL client login check failed ^(port is listening^). Continuing anyway.
)

REM ------------------------------------------------------------------
REM 5. Start the app in its own window, then wait for the port
REM ------------------------------------------------------------------
echo [SW-Blog] Starting server on %URL% ...
start "SW-Blog Server" cmd /k ""%JAVA_EXE%" -jar "%JAR%" --server.port=%PORT%"

set /a _n=0
set "HAVE_CURL="
where curl.exe >nul 2>&1
if not errorlevel 1 set "HAVE_CURL=1"

:wait_app
set /a _n+=1
if !_n! geq 45 goto :timeout
if not defined HAVE_CURL goto :sleep_app
curl.exe -s -o nul -f --max-time 2 "%URL%login" >nul 2>&1
if not errorlevel 1 goto :up
:sleep_app
ping -n 3 127.0.0.1 >nul 2>&1
goto :wait_app

:up
echo [SW-Blog] Server is up. Opening %URL%
start "" "%URL%"
exit /b 0

:timeout
echo [WARN] Port %PORT% did not answer within 90s.
echo        Check the "SW-Blog Server" window for the startup error.
echo        Opening the page anyway ...
start "" "%URL%"
pause
exit /b 1

:already_up
echo [SW-Blog] Port %PORT% is already serving. Opening %URL%
start "" "%URL%"
exit /b 0
