@echo off
rem Mot lenh kiem thu: xoa bin, bien dich lai src + test bang Java 21, chay JUnit 5 nam lan.
rem Ket qua ghi ra docs\ket-qua-kiem-thu.txt. Ma thoat khac 0 neu co phep thu hong.
setlocal EnableDelayedExpansion
cd /d "%~dp0"
set "JUNIT=lib\junit-platform-console-standalone-1.11.4.jar"
set "KQ=docs\ket-qua-kiem-thu.txt"
set SO_LAN=5

call :chay > "%KQ%" 2>&1
set MA=%ERRORLEVEL%
type "%KQ%"
exit /b %MA%

:chay
echo === Kiem thu de 36 - Co caro hai nguoi qua mang ===
echo Ngay chay: %DATE% %TIME%
java -version
if exist bin rmdir /s /q bin
mkdir bin
(for /r src %%f in (*.java) do (set "p=%%f" & set "p=!p:\=/!" & echo "!p!")) > bin\nguon.txt
(for /r test %%f in (*.java) do (set "p=%%f" & set "p=!p:\=/!" & echo "!p!")) >> bin\nguon.txt
javac --release 21 -encoding UTF-8 -cp "%JUNIT%" -d bin @bin\nguon.txt
if errorlevel 1 (
  echo BIEN DICH LOI
  echo TONG KET: HONG
  exit /b 1
)
set HONG=0
for /l %%i in (1,1,%SO_LAN%) do (
  echo.
  echo --- Lan chay %%i/%SO_LAN% ---
  java -jar "%JUNIT%" execute --class-path bin --scan-class-path --details=summary --disable-banner --disable-ansi-colors
  if errorlevel 1 (
    echo Lan %%i: HONG
    set HONG=1
  ) else (
    echo Lan %%i: DAT
  )
)
echo.
if "!HONG!"=="0" (
  echo TONG KET: DAT
  exit /b 0
)
echo TONG KET: HONG
exit /b 1
