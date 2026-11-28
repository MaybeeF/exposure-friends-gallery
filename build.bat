@echo off
cd /d "%~dp0"
if exist "C:\Gradle\gradle-8.10.2\bin\gradle.bat" set "PATH=C:\Gradle\gradle-8.10.2\bin;%PATH%"
where gradle >nul 2>&1 || (echo Gradle not found. & pause & exit /b 1)
if not exist "libs\exposure-neoforge-1.21.1-1.9.21.jar" (echo Missing Exposure JAR in libs & pause & exit /b 1)
if not exist "libs\exposure_catalog-neoforge-1.1.2.jar" (echo Missing Exposure Catalog JAR in libs & pause & exit /b 1)
echo Building Friends Gallery 0.10.0. Output will also be saved in build-log.txt.
call gradle clean build --console=plain > build-log.txt 2>&1
set "RESULT=%ERRORLEVEL%"
type build-log.txt
if "%RESULT%"=="0" (echo Build complete. See build\libs.) else (echo Build failed. Send build-log.txt.)
pause
exit /b %RESULT%
