$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $PSScriptRoot
$sourceRoot = Join-Path $projectRoot 'miniprogram'
$targetRoot = 'C:\Users\admin\Desktop\estate-miniprogram-clean'

if (-not (Test-Path $sourceRoot)) {
  throw "Source miniprogram folder not found: $sourceRoot"
}

if (-not (Test-Path $targetRoot)) {
  New-Item -ItemType Directory -Path $targetRoot | Out-Null
}

robocopy $sourceRoot $targetRoot /MIR /R:1 /W:1 /NFL /NDL /NJH /NJS /NP | Out-Null
$robocopyExit = $LASTEXITCODE
if ($robocopyExit -gt 7) {
  throw "Robocopy failed with exit code $robocopyExit"
}

$projectConfig = @'
{
  "compileType": "miniprogram",
  "miniprogramRoot": "./",
  "srcMiniprogramRoot": "./",
  "packOptions": {
    "ignore": [],
    "include": []
  },
  "setting": {
    "coverView": true,
    "es6": true,
    "postcss": true,
    "minified": true,
    "enhance": true,
    "urlCheck": false,
    "es7": true,
    "showShadowRootInWxmlPanel": true,
    "packNpmRelationList": [],
    "compileHotReLoad": false,
    "babelSetting": {
      "ignore": [],
      "disablePlugins": [],
      "outputPath": ""
    }
  },
  "condition": {},
  "editorSetting": {
    "tabIndent": "auto",
    "tabSize": 2
  },
  "appid": "wx09f71cd4287ea099",
  "libVersion": "3.7.0",
  "projectname": "estate-miniprogram-clean"
}
'@

$privateConfig = @'
{
  "projectname": "estate-miniprogram-clean",
  "setting": {
    "compileHotReLoad": true
  }
}
'@

Set-Content -LiteralPath (Join-Path $targetRoot 'project.config.json') -Value $projectConfig -Encoding UTF8
Set-Content -LiteralPath (Join-Path $targetRoot 'project.private.config.json') -Value $privateConfig -Encoding UTF8

Write-Host "Mini program exported to: $targetRoot"
Write-Host "Open this folder in WeChat DevTools, not the repository root."
