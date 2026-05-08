@echo off
REM 数据库初始化执行脚本 (Windows)
REM 使用方法: install.bat [数据库用户] [数据库密码] [数据库名]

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
echo    达梦数据库初始化脚本
echo ========================================
echo.

echo 数据库信息:
echo   用户名: %DB_USER%
echo   数据库: %DB_NAME%
echo.

echo 开始执行初始化脚本...
echo.

echo [1/2] 创建eladmin系统基础表...
mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < 01_eladmin_system_tables.sql
if %errorlevel% equ 0 (
    echo ✅ eladmin系统表创建成功
) else (
    echo ❌ eladmin系统表创建失败
    pause
    exit /b 1
)

echo.
echo [2/2] 创建卡密接码系统表...
mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% < 04_create_card_system_tables.sql
if %errorlevel% equ 0 (
    echo ✅ 卡密接码系统表创建成功
) else (
    echo ❌ 卡密接码系统表创建失败
    pause
    exit /b 1
)

echo.
echo ========================================
echo    数据库初始化完成！
echo ========================================
echo.
echo 测试账号信息:
echo   eladmin管理员: admin / (请自行设置密码)
echo   测试账号: test / 123456
echo.
echo 卡密测试数据:
echo   CARD-TEST001 (10次使用权限)
echo   CARD-TEST002 (5次使用权限)
echo.

pause
