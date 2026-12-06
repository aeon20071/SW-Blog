@echo off
REM Portable MySQL 8.0 for SW-Blog. Double click to start the database.
tasklist /FI "IMAGENAME eq mysqld.exe" 2>nul | find /I "mysqld.exe" >nul
if %errorlevel%==0 (
  echo MySQL is already running on port 3306.
) else (
  start "MySQL 8.0" /min "X:\ENV\MySQL80\mysql-8.0.28-winx64\bin\mysqld.exe" --defaults-file=X:/ENV/MySQL80/my.ini --console
  echo MySQL started on 127.0.0.1:3306 ^(root / 123456^)
)
timeout /t 2 >nul
