@echo off
echo ======================================================================
echo    STARTING BOOKSHOP CLOUD WEB SERVER ^& GENERATING LIVE LINK
echo ======================================================================
echo.

if not exist "build\classes\com\bas\web\BASWebServer.class" (
    echo Compiling web server first...
    call build.bat
)

echo [1/2] Starting Local Web Server on port 8080 in background...
start /B java -cp "build\classes;lib\*" com.bas.web.BASWebServer

timeout /t 2 >nul
echo.
echo ======================================================================
echo   [LOCAL LINK]  http://localhost:8080
echo.
echo   [2/2] Generating FREE PUBLIC HTTPS LINK to share with anyone...
echo ======================================================================
echo.

npx localtunnel --port 8080
