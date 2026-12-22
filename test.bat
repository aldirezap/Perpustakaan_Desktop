@echo off
rem Compile aplikasi + test, lalu jalankan self-test. Argumen opsional: filter nama test.
cd /d "%~dp0"
call "%~dp0build.bat" || exit /b 1
set "JDK=C:\Program Files\Java\jdk1.8.0_111\bin"
if not exist "%JDK%\javac.exe" if defined JAVA_HOME set "JDK=%JAVA_HOME%\bin"
if not exist build\test mkdir build\test
"%JDK%\javac.exe" -nowarn -encoding UTF-8 -cp "build\classes;lib\*" -d build\test test\app\*.java || exit /b 1
"%JDK%\java.exe" -ea -cp "build\test;build\classes;lib\*" app.SelfTest %1
