@echo off
REM Maven Wrapper Windows launch script (delegates to system mvn when available)
where mvn >nul 2>nul
if %ERRORLEVEL% equ 0 (
    mvn %*
    exit /b %ERRORLEVEL%
)
echo Error: Maven (mvn) not found in PATH. 1>&2
exit /b 1
