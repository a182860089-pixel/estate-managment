$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$backendDir = Join-Path $root "backend"
$frontendDir = Join-Path $root "frontend"

$ports = 8080, 5173, 5174
Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue |
  Where-Object { $ports -contains $_.LocalPort } |
  Select-Object -Unique OwningProcess |
  ForEach-Object {
    Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue
  }

$nodeDir = Get-ChildItem -Path (Join-Path $root "tools") -Directory -Filter "node-v*-win-x64" |
  Sort-Object Name -Descending |
  Select-Object -First 1 -ExpandProperty FullName

if (-not $nodeDir) {
  throw "Node.js toolchain not found under tools\\."
}

$javaHome = $env:JAVA_HOME
if (-not $javaHome -and (Test-Path "D:\soft\jdk-11")) {
  $javaHome = "D:\soft\jdk-11"
}
if (-not $javaHome) {
  throw "JAVA_HOME is not set, and D:\\soft\\jdk-11 was not found."
}

$javaExe = Join-Path $javaHome "bin\java.exe"

Push-Location $backendDir
$env:JAVA_HOME = $javaHome
$env:Path = "$javaHome\bin;$env:Path"
& ".\gradlew.bat" bootJar
Pop-Location

$backendJar = Get-ChildItem -Path (Join-Path $backendDir "build\libs\*.jar") |
  Sort-Object LastWriteTime -Descending |
  Select-Object -First 1 -ExpandProperty FullName

if (-not $backendJar) {
  throw "Backend jar was not generated."
}

Start-Process -FilePath $javaExe `
  -ArgumentList @("-jar", ('"{0}"' -f $backendJar)) `
  -WorkingDirectory $backendDir `
  -WindowStyle Hidden | Out-Null

$frontendApps = @(
  @{ Name = "admin-web"; Port = 5173 },
  @{ Name = "staff-workbench"; Port = 5174 }
)

foreach ($app in $frontendApps) {
  $appDir = Join-Path $frontendDir ("apps\" + $app.Name)
  $cmd = "Set-Location '$appDir'; " +
    "`$env:Path='$nodeDir;' + `$env:Path; " +
    "& '.\node_modules\.bin\vite.CMD' --host localhost --port $($app.Port)"

  Start-Process -FilePath "powershell.exe" `
    -WindowStyle Hidden `
    -ArgumentList @("-NoProfile", "-ExecutionPolicy", "Bypass", "-Command", $cmd) | Out-Null
}

Write-Host ""
Write-Host "Services are starting..."
Write-Host "Backend:        http://localhost:8080/"
Write-Host "Admin web:      http://localhost:5173/"
Write-Host "Staff web:      http://localhost:5174/"
