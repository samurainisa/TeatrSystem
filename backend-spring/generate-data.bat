@echo off
REM Скрипт для генерации тестовых данных (Windows)
REM Использование: generate-data.bat [--users N] [--halls N] [--plays N] [--sessions N] [--bookings N] [--clear]

set ARGS=--spring.profiles.active=generate-data

:parse
if "%~1"=="" goto run
if "%~1"=="--users" (
    set ARGS=%ARGS% --users=%~2
    shift
    shift
    goto parse
)
if "%~1"=="--halls" (
    set ARGS=%ARGS% --halls=%~2
    shift
    shift
    goto parse
)
if "%~1"=="--plays" (
    set ARGS=%ARGS% --plays=%~2
    shift
    shift
    goto parse
)
if "%~1"=="--sessions" (
    set ARGS=%ARGS% --sessions=%~2
    shift
    shift
    goto parse
)
if "%~1"=="--bookings" (
    set ARGS=%ARGS% --bookings=%~2
    shift
    shift
    goto parse
)
if "%~1"=="--clear" (
    set ARGS=%ARGS% --clear
    shift
    goto parse
)
shift
goto parse

:run
echo Запуск генератора данных...
echo Параметры: %ARGS%
echo.
call mvnw.cmd spring-boot:run "-Dspring-boot.run.main-class=ru.teatr.core.GenerateDataScript" "-Dspring-boot.run.arguments=%ARGS%"

