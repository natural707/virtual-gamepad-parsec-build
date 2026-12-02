@echo off
REM Compila o APK de debug localmente.
REM Requer JDK 17 e Android SDK (ANDROID_HOME).

setlocal
cd /d "%~dp0"

if "%ANDROID_HOME%"=="" if "%ANDROID_SDK_ROOT%"=="" (
    echo [AVISO] ANDROID_HOME nao definido.
    echo Se o build falhar, instale o Android Studio ou aponte ANDROID_HOME para o SDK.
    echo.
)

call gradlew.bat assembleDebug
if errorlevel 1 (
    echo.
    echo [ERRO] Build falhou. Veja as mensagens acima.
    pause
    exit /b 1
)

echo.
echo Build concluido: app\build\outputs\apk\debug\app-debug.apk
echo.
pause