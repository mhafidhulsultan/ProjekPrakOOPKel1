@echo off
setlocal EnableExtensions
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  echo Pasang JDK 17 atau lebih baru dan pastikan javac ada di PATH.
  pause
  exit /b 1
)
if not exist "out\web-mode" mkdir "out\web-mode"
(for %%D in (app driver exception model service web) do for %%F in ("src\%%D\*.java") do echo "src/%%D/%%~nxF") > "out\web-mode\sources.txt"
javac -encoding UTF-8 --release 17 -d "out\web-mode" "@out\web-mode\sources.txt"
if errorlevel 1 (
  pause
  exit /b 1
)
java -cp "out\web-mode;src" app.Main --web %*
if errorlevel 1 pause
