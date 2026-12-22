@echo off
rem Compile ulang lalu jalankan aplikasi (tanpa NetBeans)
cd /d "%~dp0"
call "%~dp0build.bat"
if errorlevel 1 ( pause & exit /b 1 )
set "JDK=C:\Program Files\Java\jdk1.8.0_111\bin"
if not exist "%JDK%\javac.exe" if defined JAVA_HOME set "JDK=%JAVA_HOME%\bin"
start "" "%JDK%\javaw.exe" -cp "build\classes;lib\*" app.Main
