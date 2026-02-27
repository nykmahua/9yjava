@echo off
setlocal enabledelayedexpansion

@REM ==============================================
@REM CONFIG
@REM ==============================================

set BASEDIR=%~dp0

set REPO_URL=http://192.168.5.30/pfc_bj/dasim_cloud_dev_service.git
set BRANCH=dev
set WORKDIR=%BASEDIR%workspace
set DEPOLYDIR=%BASEDIR%

set JAVA_HOME=%BASEDIR%build\jdk
set MAVEN_HOME=%BASEDIR%build\maven
set MAVEN_REPO=%BASEDIR%build\repo
set MAVEN_SETTINGS=%BASEDIR%build\settings.xml

set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%

echo =============================================
echo Using JAVA_HOME=%JAVA_HOME%
echo Using MAVEN_HOME=%MAVEN_HOME%
echo Using MAVEN_REPO=%MAVEN_REPO%
echo =============================================

@REM ==============================================
@REM Git Clone
@REM ==============================================

if exist "%WORKDIR%" (
    echo Updating existing repository...
    cd /d "%WORKDIR%"
    git fetch origin
    git reset --hard origin/%BRANCH%
) else (
    echo Cloning repository...
    git clone -b %BRANCH% --single-branch --depth 1 %REPO_URL% "%WORKDIR%"
    if errorlevel 1 (
        echo Git clone failed!
        exit /b 1
    )
    cd /d "%WORKDIR%"
)

@REM ==============================================
@REM BUILD
@REM ==============================================

mvn -s "%MAVEN_SETTINGS%" ^
    -Dmaven.repo.local="%MAVEN_REPO%" ^
    -B ^
    clean package

if errorlevel 1 (
    echo Build failed!
    exit /b 1
)

@REM ==============================================
@REM COPY
@REM ==============================================

copy "%WORKDIR%"\Vire-work-service\Vire-analyze-service\target\*.jar %DEPOLYDIR%\services\server\analyze\
copy "%WORKDIR%"\Vire-work-service\Vire-evaluate-service\target\*.jar %DEPOLYDIR%\services\server\evaluate\
copy "%WORKDIR%"\Vire-work-service\Vire-gateway-service\target\*.jar %DEPOLYDIR%\services\server\gateway\
copy "%WORKDIR%"\Vire-work-service\Vire-minio-service\target\*.jar %DEPOLYDIR%\services\server\minio\
copy "%WORKDIR%"\Vire-work-service\Vire-scenario-service\target\*.jar %DEPOLYDIR%\services\server\scenario\
copy "%WORKDIR%"\Vire-work-service\Vire-scenario-behavior-service\target\*.jar %DEPOLYDIR%\services\server\scenario-behavior\
copy "%WORKDIR%"\Vire-work-service\Vire-scenario-core-service\target\*.jar %DEPOLYDIR%\services\server\scenario-core\
copy "%WORKDIR%"\Vire-work-service\Vire-task-service\target\*.jar %DEPOLYDIR%\services\server\task\
copy "%WORKDIR%"\Vire-work-service\Vire-user-service\target\*.jar %DEPOLYDIR%\services\server\user\
copy "%WORKDIR%"\Vire-work-service\Vire-asset-center-service\target\*.jar %DEPOLYDIR%\services\server\asset-center\


