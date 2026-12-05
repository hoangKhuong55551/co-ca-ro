@echo off
rem So sanh co so do: bien dich src + SoSanh.java, chay, ghi ket qua ra docs\ket-qua-so-sanh.txt.
setlocal EnableDelayedExpansion
cd /d "%~dp0"
set "KQ=docs\ket-qua-so-sanh.txt"
if not exist bin mkdir bin
(for /r src %%f in (*.java) do (set "p=%%f" & set "p=!p:\=/!" & echo "!p!")) > bin\nguon-so-sanh.txt
echo "test/vn/dau/caro/sosanh/SoSanh.java" >> bin\nguon-so-sanh.txt
javac --release 21 -encoding UTF-8 -d bin @bin\nguon-so-sanh.txt
if errorlevel 1 (
  echo Bien dich loi.
  exit /b 1
)
java -cp bin vn.dau.caro.sosanh.SoSanh > "%KQ%"
set MA=%ERRORLEVEL%
type "%KQ%"
exit /b %MA%
