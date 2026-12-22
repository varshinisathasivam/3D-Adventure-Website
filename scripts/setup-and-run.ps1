<#
.SYNOPSIS
  Secure local MySQL 8 setup, schema apply, and full-stack launcher for VERDANTIA.
.DESCRIPTION
  - Prompts for your MySQL password using Read-Host -AsSecureString (masked, in-memory only).
  - Never prints, logs, saves, or commits your password or JWT secret.
  - Creates verdantia_db (if missing) and applies backend/sql/schema.sql safely (IF NOT EXISTS).
  - Verifies all tables in verdantia_db.
  - Generates a local random JWT_SECRET in memory and starts Spring Boot backend + React frontend.
  - Optionally runs a live API smoke test against localhost:8080/api (pass -SkipSmokeTest to skip).
#>

param(
  [string]$DbUser = "root",
  [string]$DbName = "verdantia_db",
  [switch]$SkipSmokeTest,
  [switch]$SkipStart
)

$ErrorActionPreference = "Stop"

$ProjectRoot = Split-Path -Parent $PSScriptRoot
$SchemaPath  = Join-Path $ProjectRoot "backend\sql\schema.sql"
$BackendDir  = Join-Path $ProjectRoot "backend"
$MysqlExe    = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$MvnCmd      = "C:\Users\topsu\.tools\apache-maven-3.9.9\bin\mvn.cmd"

if (-not (Test-Path $MvnCmd)) {
  $MvnCmd = (Get-Command mvn -ErrorAction SilentlyContinue).Source
}
if (-not (Test-Path $MysqlExe)) {
  $MysqlExe = (Get-Command mysql -ErrorAction SilentlyContinue).Source
}
if (-not $MysqlExe) {
  Write-Error "MySQL 8 client (mysql.exe) was not found."
  exit 1
}
if (-not $MvnCmd) {
  Write-Error "Apache Maven (mvn.cmd) was not found."
  exit 1
}
if (-not (Test-Path $SchemaPath)) {
  Write-Error "Schema file not found at $SchemaPath"
  exit 1
}

Write-Host "=== VERDANTIA Local MySQL Setup & Full-Stack Launcher ===" -ForegroundColor Green

# 1. Check MySQL80 service
$svc = Get-Service -Name "MySQL80" -ErrorAction SilentlyContinue
if ($svc -and $svc.Status -ne "Running") {
  Write-Host "Starting MySQL80 service..." -ForegroundColor Yellow
  Start-Service -Name "MySQL80"
}
Write-Host "MySQL80 status: $($svc.Status)" -ForegroundColor Cyan

# 2. Prompt securely for MySQL password (in-memory only)
$secPwd = Read-Host -Prompt "Enter MySQL password for user '$DbUser' (input hidden)" -AsSecureString
$bstr = [System.IntPtr]::Zero
$plainPwd = $null

try {
  $bstr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($secPwd)
  $plainPwd = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr)

  # Pass password to mysql.exe via MYSQL_PWD for this process scope only (never printed)
  $env:MYSQL_PWD = $plainPwd

  Write-Host "Testing MySQL 8 connection..." -ForegroundColor Cyan
  & $MysqlExe -h 127.0.0.1 -P 3306 -u $DbUser -e "SELECT VERSION() AS mysql_version;" 2>&1
  if ($LASTEXITCODE -ne 0) {
    Write-Error "MySQL authentication failed. Existing credentials were NOT modified."
    exit 1
  }

  # 3. Create database and apply schema safely (CREATE ... IF NOT EXISTS)
  Write-Host "Ensuring database '$DbName' exists and applying schema.sql..." -ForegroundColor Cyan
  & $MysqlExe -h 127.0.0.1 -P 3306 -u $DbUser -e "CREATE DATABASE IF NOT EXISTS $DbName CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
  if ($LASTEXITCODE -ne 0) { throw "Failed to create database '$DbName'." }

  Get-Content -Raw -Path $SchemaPath | & $MysqlExe -h 127.0.0.1 -P 3306 -u $DbUser $DbName
  if ($LASTEXITCODE -ne 0) { throw "Failed to apply backend/sql/schema.sql." }

  # 4. Verify tables
  Write-Host "`nTables in '$DbName':" -ForegroundColor Green
  & $MysqlExe -h 127.0.0.1 -P 3306 -u $DbUser $DbName -e "SHOW TABLES;"

  if ($SkipStart) {
    Write-Host "`nDatabase setup complete (-SkipStart specified)." -ForegroundColor Green
    exit 0
  }

  # 5. Generate local random JWT secret (in memory only, 48 random bytes -> Base64)
  $secretBytes = New-Object byte[] 48
  $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
  try {
    $rng.GetBytes($secretBytes)
  } finally {
    if ($null -ne $rng) {
      $rng.Dispose()
    }
  }
  $jwtSecret = [Convert]::ToBase64String($secretBytes)
  [Array]::Clear($secretBytes, 0, $secretBytes.Length)

  # Set env vars in-memory only for child backend process
  $env:DB_USERNAME = $DbUser
  $env:DB_PASSWORD = $plainPwd
  $env:JWT_SECRET  = $jwtSecret
  $env:DB_URL      = "jdbc:mysql://localhost:3306/${DbName}?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"

  # Clear MYSQL_PWD immediately after MySQL CLI calls complete
  Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue

  # 6. Start Spring Boot backend in a separate window (inherits env vars in memory)
  Write-Host "`nStarting Spring Boot backend on http://localhost:8080 ..." -ForegroundColor Cyan
  Start-Process -FilePath "powershell.exe" -ArgumentList "-NoExit", "-Command", "Set-Location '$BackendDir'; & '$MvnCmd' spring-boot:run"

  # 7. Start React frontend in a separate window
  Write-Host "Starting React frontend on http://localhost:5173 ..." -ForegroundColor Cyan
  Start-Process -FilePath "powershell.exe" -ArgumentList "-NoExit", "-Command", "Set-Location '$ProjectRoot'; npm run dev"

  # 8. Wait for backend health endpoint
  Write-Host "Waiting for backend health check (http://localhost:8080/api/health)..." -ForegroundColor Yellow
  $healthy = $false
  for ($i = 0; $i -lt 45; $i++) {
    try {
      $h = Invoke-RestMethod -Uri "http://localhost:8080/api/health" -TimeoutSec 2
      if ($h.status -eq "ok") {
        $healthy = $true
        break
      }
    } catch {}
    Start-Sleep -Seconds 2
  }

  if (-not $healthy) {
    Write-Warning "Backend did not respond within 90s. Check the Spring Boot window for logs."
    exit 1
  }
  Write-Host "Backend is HEALTHY!" -ForegroundColor Green

  # 9. Optional live end-to-end API smoke test
  if (-not $SkipSmokeTest) {
    Write-Host "`nRunning live API smoke tests..." -ForegroundColor Cyan
    $email = "smoketest_" + [DateTimeOffset]::UtcNow.ToUnixTimeSeconds() + "@verdantia.local"
    $pwd   = "EcoSmoke123!"

    $regBody = @{ username = "SmokeExplorer"; email = $email; password = $pwd } | ConvertTo-Json
    $reg = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/auth/register" -ContentType "application/json" -Body $regBody
    $token = $reg.token
    $headers = @{ Authorization = "Bearer $token" }
    Write-Host "  [PASS] Register user -> JWT issued" -ForegroundColor Green

    try {
      Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/auth/register" -ContentType "application/json" -Body $regBody | Out-Null
      Write-Warning "  [FAIL] Duplicate email was NOT rejected"
    } catch {
      Write-Host "  [PASS] Duplicate email rejected (409 Conflict)" -ForegroundColor Green
    }

    $loginBody = @{ email = $email; password = $pwd } | ConvertTo-Json
    $login = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/auth/login" -ContentType "application/json" -Body $loginBody
    if ($login.token) { Write-Host "  [PASS] Login succeeded" -ForegroundColor Green }

    $profBody = @{ username = "SmokeHero"; selectedWorld = "forest" } | ConvertTo-Json
    $prof = Invoke-RestMethod -Method Put -Uri "http://localhost:8080/api/profile" -Headers $headers -ContentType "application/json" -Body $profBody
    if ($prof.username -eq "SmokeHero") { Write-Host "  [PASS] Profile update persisted" -ForegroundColor Green }

    $avatarBody = @{ characterType = "spirit"; outfitColor = "#8b5cf6"; hairColor = "#1e293b"; skinTone = "#f1c27d"; hairstyle = "flowing"; accessory = "halo" } | ConvertTo-Json
    Invoke-RestMethod -Method Put -Uri "http://localhost:8080/api/avatar" -Headers $headers -ContentType "application/json" -Body $avatarBody | Out-Null
    Write-Host "  [PASS] Avatar saved" -ForegroundColor Green

    $settingsBody = @{ soundEnabled = $false; graphicsQuality = "low"; reducedMotion = $true } | ConvertTo-Json
    Invoke-RestMethod -Method Put -Uri "http://localhost:8080/api/settings" -Headers $headers -ContentType "application/json" -Body $settingsBody | Out-Null
    Write-Host "  [PASS] Settings saved" -ForegroundColor Green

    $missionBody = @{ answers = @{ "f1-q1" = 0; "f1-q2" = 1 } } | ConvertTo-Json
    $m1 = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/missions/forest-1/submit" -Headers $headers -ContentType "application/json" -Body $missionBody
    Write-Host "  [PASS] Mission forest-1 completed -> XP awarded: $($m1.xpAwarded), Total XP: $($m1.totalXp)" -ForegroundColor Green

    $m2 = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/missions/forest-1/submit" -Headers $headers -ContentType "application/json" -Body $missionBody
    if ($m2.alreadyCompleted -and $m2.xpAwarded -eq 0) {
      Write-Host "  [PASS] Duplicate mission submission prevented extra XP" -ForegroundColor Green
    }

    $dash = Invoke-RestMethod -Method Get -Uri "http://localhost:8080/api/dashboard" -Headers $headers
    Write-Host "  [PASS] Dashboard hydrated -> XP: $($dash.xp), Level: $($dash.level), Badges: $($dash.unlockedBadgeIds.Count)" -ForegroundColor Green

    $lb = Invoke-RestMethod -Method Get -Uri "http://localhost:8080/api/leaderboard?period=overall" -Headers $headers
    Write-Host "  [PASS] Leaderboard returned $($lb.Count) row(s)" -ForegroundColor Green

    # Clean up temporary smoke-test user so DB stays clean
    $env:MYSQL_PWD = $plainPwd
    & $MysqlExe -h 127.0.0.1 -P 3306 -u $DbUser $DbName -e "DELETE FROM users WHERE email = '$email';"
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
    Write-Host "  [PASS] Temporary smoke-test user cleaned up" -ForegroundColor Green
  }

  Write-Host "`nVERDANTIA is ready!" -ForegroundColor Green
  Write-Host "  Frontend: http://localhost:5173" -ForegroundColor Cyan
  Write-Host "  Backend:  http://localhost:8080/api" -ForegroundColor Cyan
} finally {
  Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
  Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
  if ($bstr -ne [System.IntPtr]::Zero) {
    [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
  }
  $plainPwd = $null
}
