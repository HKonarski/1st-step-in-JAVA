$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$javaHome = "C:\Program Files\Microsoft\jdk-17.0.21.102-hotspot"
$javac = "$javaHome\bin\javac.exe"
$java = "$javaHome\bin\java.exe"

if (-not $env:PG_URL) {
    $env:PG_URL = "jdbc:postgresql://localhost:5432/pokemon_go"
}
if (-not $env:PG_USER) {
    $env:PG_USER = "postgres"
}
if (-not $env:PG_PASSWORD) {
    $env:PG_PASSWORD = "postgres"
}
if (-not $env:ADMIN_USER) {
    $env:ADMIN_USER = "admin"
}
if (-not $env:ADMIN_PASSWORD) {
    $env:ADMIN_PASSWORD = "change-me"
}

if (-not (Test-Path $javac)) {
    $javac = (Get-Command javac -ErrorAction SilentlyContinue).Source
}
if (-not (Test-Path $java)) {
    $java = (Get-Command java -ErrorAction SilentlyContinue).Source
}

if (-not $javac -or -not $java) {
    throw "Java 17 nao foi encontrado."
}

$sources = @(
    "Main.java",
    "Player.java",
    "ListaPokemon.java",
    "Team.java",
    "Height.java",
    "DatabaseConfig.java",
    "DatabaseRepository.java",
    "WebServer.java"
)

& $javac -source 17 -target 17 @sources
if ($LASTEXITCODE -ne 0) {
    throw "Falha ao compilar os arquivos Java."
}

if (-not $env:PORT -and -not $env:WEBSITES_PORT) {
    $env:PORT = "8080"
}

$port = if ($env:PORT) { $env:PORT } elseif ($env:WEBSITES_PORT) { $env:WEBSITES_PORT } else { "8080" }
Write-Host "Servidor iniciando em http://localhost:$port"
& $java -cp ".;lib/*" WebServer
