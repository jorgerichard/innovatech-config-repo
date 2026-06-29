$ports = 8761,8888,9090,8080,8081,8082,8083,8084
foreach ($p in $ports) {
    $ok = Test-NetConnection -ComputerName localhost -Port $p -WarningAction SilentlyContinue
    Write-Host "Port $p => $($ok.TcpTestSucceeded)"
}

$urls = @(
    'http://localhost:8080/actuator',
    'http://localhost:8080/api/bff/dashboard',
    'http://localhost:8080/api/proyectos',
    'http://localhost:8080/api/tareas',
    'http://localhost:8080/api/equipos'
)
foreach ($u in $urls) {
    try {
        $r = Invoke-WebRequest -Uri $u -UseBasicParsing -TimeoutSec 10
        Write-Host "URL $u => $($r.StatusCode)"
    } catch {
        Write-Host "URL $u => ERROR: $($_.Exception.Message)"
    }
}
