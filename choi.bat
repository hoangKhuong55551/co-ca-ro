@echo off
rem Choi thu tren mot may: bien dich, mo may chu va hai cua so do hoa (An, Binh).
setlocal EnableDelayedExpansion
cd /d "%~dp0"
if not exist bin mkdir bin
(for /r src %%f in (*.java) do (set "p=%%f" & set "p=!p:\=/!" & echo "!p!")) > bin\nguon-chinh.txt
javac --release 21 -encoding UTF-8 -d bin @bin\nguon-chinh.txt
if errorlevel 1 (
  echo Bien dich loi, khong mo duoc tro choi.
  pause
  exit /b 1
)
start "May chu co caro (dong cua so nay de tat may chu)" java -cp bin vn.dau.caro.mang.MayChu
timeout /t 2 /nobreak >nul
start "" javaw -cp bin vn.dau.caro.giaodien.MayKhachDoHoa localhost 5000 An
start "" javaw -cp bin vn.dau.caro.giaodien.MayKhachDoHoa localhost 5000 Binh
