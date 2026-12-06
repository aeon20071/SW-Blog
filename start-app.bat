@echo off
REM SW-Blog one-click launcher: starts MySQL when needed, then starts the app.
set JAVA_HOME=X:\ENV\JDK17\jdk-17.0.21.1+2
set MYSQL_HOME=X:\ENV\MySQL80\mysql-8.0.28-winx64

REM Do not start a second instance if port 8080 is already serving.
netstat -ano | findstr ":8080" | findstr "LISTENING" >nul
if %errorlevel%==0 (
  echo SW-Blog is already running. Opening http://localhost:8080/ ...
  start "" "http://localhost:8080/"
  goto :EOF
)

REM The most common failure: app running but MySQL not started, pages hang.
netstat -ano | findstr ":3306" | findstr "LISTENING" >nul
if %errorlevel% NEQ 0 (
  echo Starting MySQL 8.0 in background ...
  call "X:\ENV\start-mysql.bat"
)

"%MYSQL_HOME%\bin\mysql.exe" -uroot -p123456 -h127.0.0.1 -P3306 -N -e "select 1" >nul 2>&1
if errorlevel 1 (
  echo ERROR: MySQL is not reachable on 3306. Check X:\ENV\MySQL80\mysql-error.log or run X:\ENV\start-mysql.bat.
  pause
  exit /b 1
)

echo MySQL is ready. Starting SW-Blog on http://localhost:8080/ ...
"%JAVA_HOME%\bin\java.exe" -jar "X:\Coder\Java\SoftwareAssociation_Blog\target\SW-Blog-0.0.1-SNAPSHOT.jar"
pause
