@echo off
setlocal enabledelayedexpansion

echo ======================================================================
echo       BUILDING AND DEPLOYING BOOKSHOP AUTOMATION SYSTEM (BAS)
echo ======================================================================
echo.

:: 1. Compile
echo [STEP 1/4] Compiling Java classes...
if not exist "build\classes" mkdir "build\classes"
if not exist "dist" mkdir "dist"
if not exist "release\BookshopAutomationSystem\data" mkdir "release\BookshopAutomationSystem\data"
if not exist "release\BookshopAutomationSystem\lib" mkdir "release\BookshopAutomationSystem\lib"

javac -encoding UTF-8 -cp "lib\*" -d build\classes src\com\bas\config\*.java src\com\bas\model\*.java src\com\bas\service\payment\*.java src\com\bas\dao\*.java src\com\bas\ui\components\*.java src\com\bas\ui\*.java src\com\bas\demo\*.java src\com\bas\web\*.java src\com\bas\*.java

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed!
    exit /b %ERRORLEVEL%
)
echo [OK] Compilation successful!
echo.

:: 2. Run Test Suite
echo [STEP 2/4] Executing Automated Test Suite...
java -cp "build\classes;lib\*" com.bas.TestSuite
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Test suite failed! Halting deployment.
    exit /b %ERRORLEVEL%
)
echo [OK] All 37 automated tests passed!
echo.

:: 3. Package Executable JAR
echo [STEP 3/4] Packaging Standalone JAR...
jar cfe dist\BookshopAutomationSystem.jar com.bas.Main -C build\classes .
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] JAR packaging failed!
    exit /b %ERRORLEVEL%
)
echo [OK] Generated: dist\BookshopAutomationSystem.jar
echo.

:: 4. Assemble Portable Release Package
echo [STEP 4/4] Assembling Portable Standalone Release...
copy /Y dist\BookshopAutomationSystem.jar release\BookshopAutomationSystem\ >nul
copy /Y lib\*.jar release\BookshopAutomationSystem\lib\ >nul
copy /Y data\bookshop.db release\BookshopAutomationSystem\data\ >nul
copy /Y run.bat release\BookshopAutomationSystem\ >nul
copy /Y run-silent.vbs release\BookshopAutomationSystem\ >nul
copy /Y README.md release\BookshopAutomationSystem\ >nul

echo ======================================================================
echo [DEPLOYMENT COMPLETE] Standalone Release created successfully!
echo Destination: release\BookshopAutomationSystem\
echo.
echo To run:
echo   - Standard: Double-click 'run.bat'
echo   - Silent:   Double-click 'run-silent.vbs'
echo   - Direct:   java -cp "BookshopAutomationSystem.jar;lib/*" com.bas.Main
echo ======================================================================
