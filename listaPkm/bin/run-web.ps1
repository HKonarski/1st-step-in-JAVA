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

Write-Host "Servidor iniciando em http://localhost:8080"
& $java -cp ".;lib/*" WebServer
