@echo off
REM 数据库清理执行脚本 (Windows)
REM ⚠️  警告：此脚本将删除所有数据，请谨慎使用！

setlocal

if "%1"=="" (
    echo 使用方法: %0 [用户名] [密码] [数据库名]
    echo 示例: %0 root password eladmin
    pause
    exit /b 1
)

set DB_USER=%1
set DB_PASS=%2
set DB_NAME=%3

if "%DB_NAME%"=="" set DB_NAME=eladmin

echo ========================================
echo    ⚠️  数据库清理脚本 ⚠️
echo ========================================
echo.
echo ⚠️  警告：此操作将删除所有表和数据！
echo.

set /p confirm="确定要删除所有表吗？(yes/no): "
if /i not "%confirm%"=="yes" (
    echo 操作已取消
    pause
    exit /b 0
)

echo 数据库信息:
echo   用户名: %DB_USER%
echo   数据库: %DB_NAME%
echo.

echo 开始清理数据库...
echo.

echo [1/2] 删除卡密接码系统表...
mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < 03_drop_card_system_tables.sql
if %errorlevel% equ 0 (
    echo ✅ 卡密接码系统表删除成功
) else (
    echo ❌ 卡密接码系统表删除失败
)

echo.
echo [2/2] 删除eladmin系统表...
mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < 02_drop_eladmin_tables.sql
if %errorlevel% equ 0 (
    echo ✅ eladmin系统表删除成功
) else (
    echo ❌ eladmin系统表删除失败
)

echo.
echo ========================================
echo    数据库清理完成！
echo ========================================
echo.
echo 数据库已清空，可以重新运行 install.bat 进行初始化
echo.

pause
