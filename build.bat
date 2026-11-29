@echo off
echo ===================================================
echo   Compiling Bookshop Automation System (BAS)...
echo ===================================================

if not exist "build\classes" mkdir build\classes
if not exist "data" mkdir data

javac -encoding UTF-8 -cp "lib\*" -d build\classes src\com\bas\config\*.java src\com\bas\model\*.java src\com\bas\service\payment\*.java src\com\bas\dao\*.java src\com\bas\ui\components\*.java src\com\bas\ui\*.java src\com\bas\demo\*.java src\com\bas\web\*.java src\com\bas\*.java

if %ERRORLEVEL% EQU 0 (
    xcopy "src\resources" "build\classes" /E /I /Y /Q >nul
    echo [SUCCESS] Compilation successful!
    echo Classes compiled to build\classes
) else (
    echo [ERROR] Compilation failed. Please check errors above.
    pause
    exit /b %ERRORLEVEL%
)
