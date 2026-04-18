Write-Host "Compiling NutriDish Backend..." -ForegroundColor Cyan
New-Item -ItemType Directory -Force -Path backend\classes | Out-Null
$files = Get-ChildItem -Path backend\src\main\java -Recurse -Filter *.java
javac -d backend\classes $files.FullName

if ($LASTEXITCODE -ne 0) {
    Write-Host "Compilation failed." -ForegroundColor Red
    pause
    exit
}

Write-Host "Starting NutriDish..." -ForegroundColor Green
java -cp backend\classes com.nutridish.NutriDish
