$services = @(
    @{name='Config Server'; folder='config-server'; port=8888},
    @{name='Eureka Server'; folder='eureka-server'; port=8761},
    @{name='Spring Boot Admin'; folder='spring-boot-admin'; port=9090},
    @{name='API Gateway'; folder='api-gateway'; port=8080},
    @{name='BFF Service'; folder='bff-service'; port=8081},
    @{name='Proyectos Service'; folder='proyectos-service'; port=8082},
    @{name='Tareas Service'; folder='tareas-service'; port=8083},
    @{name='Equipos Service'; folder='equipos-service'; port=8084}
)

foreach ($s in $services) {
    Write-Host "== $($s.name) (port $($s.port)) ==" -ForegroundColor Cyan
    $conn = Get-NetTCPConnection -LocalPort $s.port -ErrorAction SilentlyContinue
    if ($conn) {
        $ownPid = $conn.OwningProcess
        Write-Host "Listening (PID $ownPid):" -ForegroundColor Green
        Get-Process -Id $ownPid -ErrorAction SilentlyContinue | Select-Object Id, ProcessName, Path | Format-List
    } else {
        Write-Host "Not listening" -ForegroundColor Yellow
    }

    $log = Get-ChildItem -Path (Join-Path $PWD.Path $s.folder) -Recurse -ErrorAction SilentlyContinue -Include *.log -File | Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if ($log) {
        Write-Host "Last log: $($log.FullName)" -ForegroundColor DarkCyan
        Get-Content $log.FullName -Tail 200
    } else {
        Write-Host "No .log files found under $($s.folder)." -ForegroundColor DarkYellow
    }

    Write-Host ""
}
