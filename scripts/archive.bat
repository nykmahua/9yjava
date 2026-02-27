@echo off

setlocal enabledelayedexpansion

set APP=DasimCloud

for /f "tokens=2 delims==" %%i in ('wmic os get localdatetime /value') do set dt=%%i

set YYYY=!dt:~0,4!
set MM=!dt:~4,2!
set DD=!dt:~6,2!
set YYYYMMDD=!YYYY!!MM!!DD!

set /a Q=(1!MM!-100-1)/3+1

set NAME=%APP%_!YYYY!R!Q!_!YYYYMMDD!

"C:\Program Files\7-Zip\7z" a ../!NAME!.7z . -v4092M -x@exclude.txt