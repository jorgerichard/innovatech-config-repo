# install-maven.ps1
# Instala Apache Maven en %USERPROFILE%\tools y añade su bin al PATH de usuario.

$ErrorActionPreference = 'Stop'

$url = 'https://dlcdn.apache.org/maven/maven-3/3.9.16/binaries/apache-maven-3.9.16-bin.zip'
$downloadFolder = Join-Path $env:USERPROFILE 'Downloads'
$zipPath = Join-Path $downloadFolder 'apache-maven-3.9.16-bin.zip'
$installRoot = Join-Path $env:USERPROFILE 'tools'
$installDir = Join-Path $installRoot 'apache-maven-3.9.16'
$mavenBin = Join-Path $installDir 'bin'

if (-Not (Test-Path $downloadFolder)) {
    New-Item -ItemType Directory -Path $downloadFolder | Out-Null
}

if (-Not (Test-Path $zipPath)) {
    Write-Host "Descargando Maven..." -ForegroundColor Cyan
    Invoke-WebRequest -Uri $url -OutFile $zipPath
}

if (-Not (Test-Path $installDir)) {
    Write-Host "Instalando Maven en $installDir..." -ForegroundColor Cyan
    Expand-Archive -Path $zipPath -DestinationPath $installRoot -Force
}

$currentUserPath = [Environment]::GetEnvironmentVariable('PATH', [EnvironmentVariableTarget]::User)
if ($currentUserPath -notlike "*$mavenBin*") {
    Write-Host "Agregando Maven al PATH de usuario..." -ForegroundColor Cyan
    $newUserPath = if ([string]::IsNullOrEmpty($currentUserPath)) { $mavenBin } else { "$currentUserPath;$mavenBin" }
    [Environment]::SetEnvironmentVariable('PATH', $newUserPath, [EnvironmentVariableTarget]::User)
}

$env:PATH = "$env:PATH;$mavenBin"
Write-Host "Verificando instalación de Maven..." -ForegroundColor Green
mvn -version
