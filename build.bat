@echo off
rem Compile semua kode di src ke build\classes dan salin resource (gambar, laporan).
setlocal enabledelayedexpansion
cd /d "%~dp0"
set "JDK=C:\Program Files\Java\jdk1.8.0_111\bin"
if not exist "%JDK%\javac.exe" if defined JAVA_HOME set "JDK=%JAVA_HOME%\bin"
if exist build\classes rmdir /s /q build\classes
mkdir build\classes
rem argfile javac: path dikutip dan pakai "/" karena "\" dianggap escape
(for /r src %%f in (*.java) do (set "p=%%f" & echo "!p:\=/!")) > build\sources.txt
"%JDK%\javac.exe" -nowarn -encoding UTF-8 -cp "lib\*" -d build\classes @build\sources.txt
if errorlevel 1 exit /b 1
robocopy src build\classes /S /XF *.java *.form /NFL /NDL /NJH /NJS >nul
exit /b 0
