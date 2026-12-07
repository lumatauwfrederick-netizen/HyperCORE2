@echo off
title HyperCore Ultra v8.5.6 Builder
echo ============================================
echo   HyperCore Ultra v8.5.6 - 1-Click Builder
echo ============================================
echo.
if not exist "gradlew.bat" (
    echo [ERROR] gradlew.bat not found!
    echo Please copy gradlew, gradlew.bat, and the gradle folder from Forge 1.12.2 MDK into this folder first.
    pause
    exit /b 1
)
echo Building HyperCore-1.12.2-8.5.6.jar... Please wait a few minutes...
call gradlew.bat setupDecompWorkspace build
if errorlevel 1 (
    echo.
    echo [ERROR] Build failed! Make sure Java 8 JDK is installed.
    pause
    exit /b 1
)
echo.
echo SUCCESS! Opening build\libs folder...
explorer build\libs
pause
