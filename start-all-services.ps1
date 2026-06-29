# start-all-services.ps1
# Ejecuta Docker Compose y abre cada servicio en su propia ventana de PowerShell.
# Usa este script desde la raíz del repositorio.

param(
    [switch]$NoOpenWindows
)

Set-Location $PSScriptRoot

# Comprobación básica de dependencias
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    Write-Host "Maven no encontrado en PATH. Asegúrate de tener mvn disponible." -ForegroundColor Red
    exit 1
}

Write-Host "Arrancando los contenedores con Docker Compose..." -ForegroundColor Cyan
docker compose up -d

# Helper: wait for TCP port to become available
function Wait-ForPort {
    param(
        [string]$ComputerName = 'localhost',
        [int]$Port,
        [int]$TimeoutSec = 60
    )
    $start = Get-Date
    while ((Get-Date) -lt $start.AddSeconds($TimeoutSec)) {
        try {
            $result = Test-NetConnection -ComputerName $ComputerName -Port $Port -InformationLevel Quiet -WarningAction SilentlyContinue
            if ($result) { return $true }
        } catch { }
        Start-Sleep -Seconds 1
    }
    return $false
}

# Helper: wait for HTTP endpoint to return a healthy response
function Wait-ForUrl {
    param(
        [string]$Url,
        [int]$TimeoutSec = 60
    )
    $start = Get-Date
    while ((Get-Date) -lt $start.AddSeconds($TimeoutSec)) {
        try {
            $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
            if ($response.StatusCode -ge 200 -and $response.StatusCode -lt 300) {
                return $true
            }
        } catch { }
        Start-Sleep -Seconds 1
    }
    return $false
}

# Start-up sequence: start config -> wait -> eureka -> wait -> admin -> other services
$seq = @(
    @{ name = 'Config Server'; folder = 'config-server'; port = 8888; healthUrl = 'http://localhost:8888/actuator/health' },
    @{ name = 'Eureka Server'; folder = 'eureka-server'; port = 8761; healthUrl = 'http://localhost:8761/actuator/health' },
    @{ name = 'Spring Boot Admin'; folder = 'spring-boot-admin'; port = 9090; healthUrl = 'http://localhost:9090/actuator/health' }
)

foreach ($s in $seq) {
    $folderPath = Join-Path $PSScriptRoot $s.folder
    $mvnCmd = "cd `"$folderPath`"; mvn -DskipTests spring-boot:run"
    Write-Host "Iniciando: $($s.name) -> $folderPath" -ForegroundColor Yellow
    if ($NoOpenWindows) { Invoke-Expression $mvnCmd } else { Start-Process powershell -ArgumentList "-NoExit", "-Command", $mvnCmd }

    Write-Host "Esperando puerto $($s.port) para $($s.name) ..." -ForegroundColor DarkCyan
    if (-not (Wait-ForPort -ComputerName 'localhost' -Port $s.port -TimeoutSec 60)) {
        Write-Host "Advertencia: puerto $($s.port) no respondió dentro del tiempo esperado." -ForegroundColor Yellow
    } else {
        Write-Host "$($s.name) escuchando en el puerto $($s.port)." -ForegroundColor Green
    }

    if ($s.healthUrl) {
        Write-Host "Esperando endpoint de salud para $($s.name) en $($s.healthUrl) ..." -ForegroundColor DarkCyan
        if (-not (Wait-ForUrl -Url $s.healthUrl -TimeoutSec 60)) {
            Write-Host "Advertencia: el endpoint de salud no respondió dentro del tiempo esperado." -ForegroundColor Yellow
        } else {
            Write-Host "$($s.name) respondió correctamente en $($s.healthUrl)." -ForegroundColor Green
        }
    }
}

# Start remaining services in parallel windows (or inline if requested)
$rest = @(
    @{ name = 'Auth Service'; folder = 'auth-service'; port = 8085 },
    @{ name = 'Proyectos Service'; folder = 'proyectos-service'; port = 8082 },
    @{ name = 'Tareas Service'; folder = 'tareas-service'; port = 8083 },
    @{ name = 'Equipos Service'; folder = 'equipos-service'; port = 8084 },
    @{ name = 'BFF Service'; folder = 'bff-service'; port = 8081 },
    @{ name = 'API Gateway'; folder = 'api-gateway'; port = 8080 }
)

foreach ($service in $rest) {
    $folderPath = Join-Path $PSScriptRoot $service.folder
    $mvnCmd = "cd `"$folderPath`"; mvn -DskipTests spring-boot:run"
    Write-Host "Iniciando: $($service.name) -> $folderPath" -ForegroundColor Yellow
    if ($NoOpenWindows) { Invoke-Expression $mvnCmd } else { Start-Process powershell -ArgumentList "-NoExit", "-Command", $mvnCmd }

    Write-Host "Esperando puerto $($service.port) para $($service.name) ..." -ForegroundColor DarkCyan
    if (-not (Wait-ForPort -ComputerName 'localhost' -Port $service.port -TimeoutSec 60)) {
        Write-Host "Advertencia: puerto $($service.port) no respondió dentro del tiempo esperado." -ForegroundColor Yellow
    } else {
        Write-Host "$($service.name) escuchando en el puerto $($service.port)." -ForegroundColor Green
    }
}

Write-Host "Se han iniciado los servicios. Espera a que los servicios arranquen." -ForegroundColor Green
Write-Host "Eureka: http://localhost:8761" -ForegroundColor Green
Write-Host "Gateway: http://localhost:8080" -ForegroundColor Green
