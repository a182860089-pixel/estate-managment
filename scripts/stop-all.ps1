$ports = 8080, 5173, 5174

Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue |
  Where-Object { $ports -contains $_.LocalPort } |
  Select-Object -Unique LocalPort, OwningProcess |
  ForEach-Object {
    Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue
    Write-Host ("Stopped port {0} (PID {1})" -f $_.LocalPort, $_.OwningProcess)
  }
