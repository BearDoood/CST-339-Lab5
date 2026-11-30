# finds Java and Maven, runs the tests, asks for the settings, then starts the app
# nothing is saved to disk, the values only last for this window
# run with: powershell -ExecutionPolicy Bypass -File .\run.ps1
param([switch]$SkipTests)

# Spring Boot 3.3 needs Java 17 or 21, so look for one of those
$roots = @("$env:USERPROFILE\.jdks", "$env:ProgramFiles\Eclipse Adoptium", "$env:ProgramFiles\Microsoft", "$env:ProgramFiles\Java", "$env:ProgramFiles\Amazon Corretto", "$env:ProgramFiles\Zulu")
$jdk = $null
foreach ($r in $roots) {
    if (-not $jdk -and (Test-Path $r)) {
        $jdk = Get-ChildItem $r -Directory -ErrorAction SilentlyContinue |
            Where-Object { $_.Name -match '(^|[^0-9])(17|21)([^0-9]|$)' -and (Test-Path "$($_.FullName)\bin\java.exe") } |
            Sort-Object Name -Descending | Select-Object -First 1
    }
}
if (-not $jdk) {
    Write-Host "Java 17 or 21 was not found. Your machine only has a newer one, which Spring Boot 3.3 does not support."
    Write-Host "Install one by running: winget install EclipseAdoptium.Temurin.21.JDK"
    Write-Host "Then open a new PowerShell window and run this again."
    exit 1
}
$env:JAVA_HOME = $jdk.FullName
$env:Path = "$($jdk.FullName)\bin;$env:Path"
Write-Host "Using Java at $($jdk.FullName)"

# use mvn from the PATH, or the copy that comes with IntelliJ
$mvn = $null
$cmd = Get-Command mvn -ErrorAction SilentlyContinue
if ($cmd) { $mvn = $cmd.Source }
if (-not $mvn) {
    $mroots = @("$env:ProgramFiles\JetBrains", "$env:LOCALAPPDATA\Programs", "$env:LOCALAPPDATA\JetBrains")
    foreach ($r in $mroots) {
        if (-not $mvn -and (Test-Path $r)) {
            $found = Get-ChildItem -Path $r -Recurse -Depth 8 -Filter mvn.cmd -ErrorAction SilentlyContinue | Select-Object -First 1
            if ($found) { $mvn = $found.FullName }
        }
    }
}
if (-not $mvn) {
    Write-Host "Maven was not found. Install it from https://maven.apache.org/download.cgi, add its bin folder to PATH, and run this again."
    exit 1
}
Write-Host "Using Maven at $mvn"

if (-not $SkipTests) {
    & $mvn test
    if ($LASTEXITCODE -ne 0) { Write-Host "Tests failed. Fix them before continuing."; exit 1 }
}

$url = Read-Host "Database URL (Enter for jdbc:postgresql://localhost:5432/chinook)"
if ([string]::IsNullOrWhiteSpace($url)) { $url = "jdbc:postgresql://localhost:5432/chinook" }
$user = Read-Host "Database username (Enter for postgres)"
if ([string]::IsNullOrWhiteSpace($user)) { $user = "postgres" }
$pw = Read-Host "Database password" -AsSecureString

# the hash is a long value that starts with $2a, not the word password
do {
    $hash = (Read-Host 'BCrypt hash of the word password (60 characters, starts with $2a)').Trim()
    if (-not $hash.StartsWith('$2')) {
        Write-Host 'That is not a BCrypt hash. Generate one with HashGen and paste the whole line.'
    }
} until ($hash.StartsWith('$2'))

$env:DB_URL = $url
$env:DB_USERNAME = $user
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $pw).Password
$env:BOOTSTRAP_ADMIN_HASH = $hash

& $mvn spring-boot:run
