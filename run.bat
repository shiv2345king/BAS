@echo off
echo ===================================================
echo   Launching Bookshop Automation System (BAS)...
echo ===================================================

if not exist "build\classes\com\bas\Main.class" (
    echo Compiling first...
    call build.bat
)

java -Dfile.encoding=UTF-8 -cp "build\classes;lib\*" com.bas.Main
