Get-CimInstance Win32_Process | Where-Object { $_.CommandLine -like '*java*' } | ForEach-Object {
    Write-Host "Killing PID $($_.ProcessId): $($_.CommandLine.Substring(0, [math]::Min($_.CommandLine.Length, 60)))"
    Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue
}
Write-Host "All Java processes terminated."
