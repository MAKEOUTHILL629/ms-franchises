@echo off
setlocal enabledelayedexpansion

call gradlew.bat clean

call gradlew.bat build -x test --no-daemon --stacktrace

set "JAR_FILE="
for %%f in (applications\app-service\build\libs\*.jar) do (
    set "JAR_FILE=%%f"
    goto :found_jar
)

:found_jar
if not defined JAR_FILE (
    dir applications\app-service\build\libs\ 2>nul || echo La carpeta no existe
    call gradlew.bat build -x test -x validateStructure --no-daemon
    pause
    exit /b 1
)

copy "%JAR_FILE%" deployment\app-franchises.jar >nul

for %%f in (deployment\app-franchises.jar) do (
    echo Tamanio: %%~zf bytes
)

echo Siguiente paso: cd deployment ^&^& docker-compose up --build

pause
