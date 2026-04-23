@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

:: 输出目录
set "OUT_DIR=%~dp0xk"
if not exist "%OUT_DIR%" mkdir "%OUT_DIR%" 2>nul

echo ======================================
echo 开始提取 target 下的 jar 包
echo 自动去除 Vire- 和 -service
echo 自动跳过 base 相关文件夹
echo ======================================
echo.

:: 遍历所有 Vire- 开头的项目
for /d %%D in (Vire-*) do (
    set "ORG=%%D"
    
    :: ======================
    :: 跳过包含 base 的文件夹
    :: ======================
    echo "!ORG!" | findstr /i "base" >nul
    if !errorlevel! equ 1 (
        set "NEW=!ORG:Vire-=!"
        set "NEW=!NEW:-service=!"

        set "DEST=!OUT_DIR!\!NEW!"
        if not exist "!DEST!" mkdir "!DEST!" 2>nul

        echo 处理：!ORG! → !NEW!

        :: 进入 target 复制 jar
        if exist "%%D\target\" (
            pushd "%%D\target"
            for %%J in (*.jar) do (
                copy "%%J" "!DEST!\" >nul 2>&1
                echo   已复制：%%~nxJ
            )
            popd
        )
    ) else (
        echo 跳过：%%D （base模块）
    )
)

echo.
echo ======================================
echo 全部提取完成！
echo ======================================
pause >nul
endlocal