# run.ps1 - Automated Build and Run script for Windows PowerShell

# 1. Ensure 'lib' directory exists
if (!(Test-Path -Path "lib")) {
    New-Item -ItemType Directory -Path "lib" | Out-Null
}

# 2. Check for MySQL Connector JAR and download if missing
$driverPath = "lib/mysql-connector-j-8.3.0.jar"
if (!(Test-Path -Path $driverPath)) {
    Write-Host "MySQL JDBC Driver not found in 'lib/'. Downloading from Maven Central..." -ForegroundColor Yellow
    $url = "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.3.0/mysql-connector-j-8.3.0.jar"
    try {
        # Use Invoke-WebRequest with UserAgent to prevent standard download blocks
        Invoke-WebRequest -Uri $url -OutFile $driverPath -UserAgent "Mozilla/5.0"
        Write-Host "Download complete: $driverPath" -ForegroundColor Green
    } catch {
        Write-Host "Failed to download JDBC driver. Details: $_" -ForegroundColor Red
        Write-Host "Please manually download the MySQL connector jar and place it inside 'lib/'" -ForegroundColor Yellow
        Exit
    }
}

# 3. Create output directory for class files
if (!(Test-Path -Path "bin")) {
    New-Item -ItemType Directory -Path "bin" | Out-Null
}

# 4. Compile Java files
Write-Host "Compiling Java files..." -ForegroundColor Cyan
$javaFiles = Get-ChildItem -Path "src" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }

# Run javac targeting the bin directory and referencing the library classpath
javac -d bin -cp "lib/*" $javaFiles

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful!" -ForegroundColor Green
    Write-Host "Starting the Inventory Portal CLI..." -ForegroundColor Cyan
    Write-Host "--------------------------------------------------" -ForegroundColor DarkGray
    
    # Run the application with classpath pointing to bin/ and lib/*
    java -cp "bin;lib/*" com.inventory.MainApp
} else {
    Write-Host "Compilation failed. Review errors above." -ForegroundColor Red
}
