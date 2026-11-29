@echo off
echo ======================================================================
echo          DEPLOYING BOOKSHOP AUTOMATION SYSTEM TO VERCEL               
echo ======================================================================
echo.
echo Launching Vercel deployment via npx...
echo.
echo Follow the quick on-screen prompts:
echo  1. "Set up and deploy?" -> Press Y (or Enter)
echo  2. "Which scope do you want to deploy to?" -> Select your Vercel account
echo  3. "Link to existing project?" -> Press N (or Enter)
echo  4. "What's your project's name?" -> Press Enter
echo.
echo Once finished, Vercel will give you a live HTTPS link!
echo ======================================================================
echo.

npx vercel --prod

pause
