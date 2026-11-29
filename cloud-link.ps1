# PowerShell Launcher for Bookshop Automation Cloud Web Server & Live Public Link
Write-Host "======================================================================" -ForegroundColor Cyan
Write-Host "   STARTING BOOKSHOP CLOUD WEB SERVER & GENERATING LIVE LINK           " -ForegroundColor Yellow
Write-Host "======================================================================" -ForegroundColor Cyan

# 1. Start Java Web Server in background process
Write-Host "`n[1/2] Starting Java Web Server on port 8080..." -ForegroundColor Green
$webProcess = Start-Process -FilePath "java" -ArgumentList "-cp", "build\classes;lib\*", "com.bas.web.BASWebServer" -PassThru -WindowStyle Minimized

Start-Sleep -Seconds 2

Write-Host "✔ Local Server is running at: http://localhost:8080" -ForegroundColor Green
Write-Host "`n[2/2] Generating public HTTPS shareable link via localtunnel..." -ForegroundColor Cyan
Write-Host "----------------------------------------------------------------------" -ForegroundColor Gray
Write-Host "Your public link will appear below in a few seconds (share this with your evaluator):" -ForegroundColor Yellow
Write-Host "----------------------------------------------------------------------`n" -ForegroundColor Gray

# 2. Run localtunnel to generate live public HTTPS URL
try {
    npx localtunnel --port 8080
} catch {
    Write-Host "`nAlternative: Run SSH tunnel to get a public link:" -ForegroundColor Yellow
    ssh -R 80:localhost:8080 a.pinggy.io
} finally {
    if ($webProcess -and -not $webProcess.HasExited) {
        Stop-Process -Id $webProcess.Id -Force -ErrorAction SilentlyContinue
    }
}
