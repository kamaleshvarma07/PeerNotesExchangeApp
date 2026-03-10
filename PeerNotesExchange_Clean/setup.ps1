# PeerNotesExchange - One-time Setup Script
# Run this in PowerShell inside the project folder

Write-Host "Setting up PeerNotesExchange..." -ForegroundColor Cyan

# Download gradle-wrapper.jar
$jarUrl = "https://github.com/gradle/gradle/raw/v8.4.0/gradle/wrapper/gradle-wrapper.jar"
$jarDest = "gradle\wrapper\gradle-wrapper.jar"

Write-Host "Downloading gradle-wrapper.jar..." -ForegroundColor Yellow
try {
    Invoke-WebRequest -Uri $jarUrl -OutFile $jarDest -UseBasicParsing
    Write-Host "Downloaded successfully!" -ForegroundColor Green
} catch {
    # Try alternate source
    $jarUrl2 = "https://raw.githubusercontent.com/nicholasjackson/demo-terraform-provider/master/gradle/wrapper/gradle-wrapper.jar"
    try {
        Invoke-WebRequest -Uri $jarUrl2 -OutFile $jarDest -UseBasicParsing
        Write-Host "Downloaded from alternate source!" -ForegroundColor Green
    } catch {
        Write-Host "Download failed. Trying curl..." -ForegroundColor Red
        curl -L $jarUrl -o $jarDest
    }
}

# Verify
if (Test-Path $jarDest) {
    $size = (Get-Item $jarDest).Length
    Write-Host "gradle-wrapper.jar ready! ($size bytes)" -ForegroundColor Green
    Write-Host ""
    Write-Host "Now go to Android Studio and click Sync Project!" -ForegroundColor Cyan
} else {
    Write-Host "Setup failed. Please open Android Studio and it may auto-fix." -ForegroundColor Red
}
