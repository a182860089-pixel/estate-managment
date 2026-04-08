$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $PSScriptRoot
$parentDir = Split-Path -Parent $projectRoot
$timestamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$archivePath = Join-Path $parentDir ("estate-management-source-" + $timestamp + ".zip")
$stagingName = "estate-management-source"
$stagingRoot = Join-Path $parentDir $stagingName

$excludeDirs = @(
  (Join-Path $projectRoot '.vscode'),
  (Join-Path $projectRoot 'backend\.gradle'),
  (Join-Path $projectRoot 'backend\build'),
  (Join-Path $projectRoot 'backend\run-logs'),
  (Join-Path $projectRoot 'frontend\node_modules'),
  (Join-Path $projectRoot 'frontend\run-logs'),
  (Join-Path $projectRoot 'frontend\apps\admin-web\node_modules'),
  (Join-Path $projectRoot 'frontend\apps\admin-web\dist'),
  (Join-Path $projectRoot 'frontend\apps\staff-workbench\node_modules'),
  (Join-Path $projectRoot 'frontend\apps\staff-workbench\dist'),
  (Join-Path $projectRoot 'tools\jdk17'),
  (Join-Path $projectRoot 'tools\node-v24.14.1-win-x64')
)

$excludeFiles = @(
  'backend.zip',
  'jdk17.zip',
  'node-v24.14.1-win-x64.zip'
)

if (Test-Path $stagingRoot) {
  Remove-Item -Recurse -Force $stagingRoot
}

New-Item -ItemType Directory -Path $stagingRoot | Out-Null

$robocopyArgs = @(
  $projectRoot,
  $stagingRoot,
  '/MIR',
  '/R:1',
  '/W:1',
  '/NFL',
  '/NDL',
  '/NJH',
  '/NJS',
  '/NP'
)
if ($excludeDirs.Count -gt 0) {
  $robocopyArgs += '/XD'
  $robocopyArgs += $excludeDirs
}
if ($excludeFiles.Count -gt 0) {
  $robocopyArgs += '/XF'
  $robocopyArgs += $excludeFiles
}

& robocopy @robocopyArgs | Out-Null
$robocopyExit = $LASTEXITCODE
if ($robocopyExit -gt 7) {
  throw "robocopy failed with exit code $robocopyExit"
}

$tarArgs = @('-a', '-c', '-f', $archivePath, $stagingName)

Push-Location $parentDir
try {
  & tar.exe @tarArgs
  if ($LASTEXITCODE -ne 0) {
    throw "tar.exe failed with exit code $LASTEXITCODE"
  }
}
finally {
  Pop-Location
  if (Test-Path $stagingRoot) {
    Remove-Item -Recurse -Force $stagingRoot
  }
}

Write-Host "Archive created: $archivePath"
