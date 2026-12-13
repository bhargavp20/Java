@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
> sources.txt (for /r enterprise %%f in (*.java) do @echo %%f)
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 exit /b 1
java -cp out enterprise.payroll.PayrollMain
