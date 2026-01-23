@echo off

set "OUT_DIR=%~1"
set "BACKUP=%~2"

if "%OUT_DIR%"=="" (
    echo "Usage: copy_jars.bat output [true|false]"
    exit /b 1
)

if "%BACKUP%"=="" set "BACKUP=true"

set MODULES=analyze evaluate gateway minio scenario scenario-behavior scenario-core task user asset-center
for %%M in (%MODULES%) do (
    call :ensure_dir "%OUT_DIR%\%%M"
)

for %%M in (%MODULES%) do (
    if "%BACKUP%"=="true" call :backup_jar "%OUT_DIR%\%%M"
    copy ..\Vire-work-service\Vire-%%M-service\target\*.jar "%OUT_DIR%\%%M\"
)

:ensure_dir
setlocal
set "DIR=%~1"
if not exist "%DIR%" mkdir "%DIR%"
endlocal
exit /b

:backup_jar
setlocal
set "DIR=%~1"
SET "BK=%DIR%\backup"
if not exist "%BK%" mkdir "%BK%"

for /f "tokens=1-4 delims=/-. " %%a in ("%date%") do (
    set Y=%%b
    set M=%%c
    set D=%%d
)
for /f "tokens=1-3 delims=:." %%a in ("%time%") do (
    set H=%%a
    set N=%%b
    set S=%%c
)
set H=%H: =0%
set TS=%Y%%M%%D%_%H%%N%%S%

for %%F in (%DIR%\*.jar) do (
    copy "%%F" "%BK%\%%~nxF.bak%TS%"
)
endlocal
exit /b