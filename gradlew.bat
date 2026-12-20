@echo off
setlocal enabledelayedexpansion

rem SHEEPkAURA - Gradle wrapper bootstrap (Windows)
rem Gradle устанавливается в E:\LMstud\GRADEL

set "GRADLE_VERSION=9.2"
set "GRADLE_ZIP=gradle-%GRADLE_VERSION%-bin.zip"
set "GRADLE_ROOT=E:\LMstud\GRADEL"
set "GRADLE_BAT=%GRADLE_ROOT%\gradle-%GRADLE_VERSION%\bin\gradle.bat"

if not exist "%GRADLE_BAT%" (
    echo.
    echo GRADLE %GRADLE_VERSION% не найден в %GRADLE_ROOT%.
    echo Loom 1.14.6 требует Gradle >= 9.2, а установлен Gradle 8.11.
    echo.
    echo Пожалуйста, установите Gradle 9.2 или новее вручную:
    echo   1. Скачайте https://services.gradle.org/distributions/gradle-9.2-bin.zip
    echo   2. Распакуйте в E:\LMstud\GRADEL\ (должен быть E:\LMstud\GRADEL\gradle-9.2\bin\gradle.bat)
    echo.
    echo Или установите через Scoop: scoop install gradle
    echo.
    exit /b 1
)

"%GRADLE_BAT%" %*