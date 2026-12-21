param(
    [string]$Version = "1.0.1"
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$buildRoot = Join-Path $projectRoot "build\installer"
$classesDirectory = Join-Path $buildRoot "classes"
$inputDirectory = Join-Path $buildRoot "input"
$imageDirectory = Join-Path $buildRoot "app-image"
$iconPath = Join-Path $buildRoot "JogoDaVelha.ico"
$distributionDirectory = Join-Path $projectRoot "dist"
$packageDirectory = Join-Path $distributionDirectory "JogoDaVelha-Setup"
$bootstrapDirectory = Join-Path $buildRoot "bootstrap"
$sourceFiles = @(Get-ChildItem -Path (Join-Path $projectRoot "src") -Filter "*.java" -File)

if ($sourceFiles.Count -eq 0) {
    throw "Nenhum arquivo Java foi encontrado na pasta src."
}

Remove-Item -LiteralPath $buildRoot -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath $packageDirectory -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Path $classesDirectory, $inputDirectory, $distributionDirectory -Force | Out-Null

Add-Type -AssemblyName System.Drawing
$sourceImage = [System.Drawing.Image]::FromFile((Join-Path $projectRoot "src\img\style.jpg"))
$iconBitmap = [System.Drawing.Bitmap]::new(256, 256)
$graphics = [System.Drawing.Graphics]::FromImage($iconBitmap)
$pngStream = [System.IO.MemoryStream]::new()
try {
    $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $cropSize = [Math]::Min($sourceImage.Width, $sourceImage.Height)
    $sourceX = [int](($sourceImage.Width - $cropSize) / 2)
    $sourceY = [int](($sourceImage.Height - $cropSize) / 2)
    $sourceRectangle = [System.Drawing.Rectangle]::new($sourceX, $sourceY, $cropSize, $cropSize)
    $destinationRectangle = [System.Drawing.Rectangle]::new(0, 0, 256, 256)
    $graphics.DrawImage($sourceImage, $destinationRectangle, $sourceRectangle, [System.Drawing.GraphicsUnit]::Pixel)
    $iconBitmap.Save($pngStream, [System.Drawing.Imaging.ImageFormat]::Png)

    $iconStream = [System.IO.File]::Create($iconPath)
    $iconWriter = [System.IO.BinaryWriter]::new($iconStream)
    try {
        $iconWriter.Write([UInt16]0)
        $iconWriter.Write([UInt16]1)
        $iconWriter.Write([UInt16]1)
        $iconWriter.Write([byte]0)
        $iconWriter.Write([byte]0)
        $iconWriter.Write([byte]0)
        $iconWriter.Write([byte]0)
        $iconWriter.Write([UInt16]1)
        $iconWriter.Write([UInt16]32)
        $iconWriter.Write([UInt32]$pngStream.Length)
        $iconWriter.Write([UInt32]22)
        $iconWriter.Write($pngStream.ToArray())
    } finally {
        $iconWriter.Dispose()
    }
} finally {
    $pngStream.Dispose()
    $graphics.Dispose()
    $iconBitmap.Dispose()
    $sourceImage.Dispose()
}

$sourcePaths = @($sourceFiles | ForEach-Object { $_.FullName })
javac --release 17 -encoding UTF-8 -d $classesDirectory $sourcePaths
if ($LASTEXITCODE -ne 0) {
    throw "A compilacao do jogo falhou."
}

$jarPath = Join-Path $inputDirectory "JogoDaVelha.jar"
jar --create --file $jarPath --main-class JogoDaVelha -C $classesDirectory .
if ($LASTEXITCODE -ne 0) {
    throw "A criacao do arquivo JAR falhou."
}

jpackage --type app-image --input $inputDirectory --name JogoDaVelha --app-version $Version --main-jar "JogoDaVelha.jar" --main-class JogoDaVelha --icon $iconPath --dest $imageDirectory
if ($LASTEXITCODE -ne 0) {
    throw "O empacotamento da aplicacao falhou."
}

New-Item -ItemType Directory -Path $packageDirectory | Out-Null
Copy-Item -LiteralPath (Join-Path $imageDirectory "JogoDaVelha") -Destination (Join-Path $packageDirectory "JogoDaVelha") -Recurse
Copy-Item -LiteralPath (Join-Path $projectRoot "installer\Instalar.bat") -Destination $packageDirectory
Copy-Item -LiteralPath (Join-Path $projectRoot "installer\Instalar.ps1") -Destination $packageDirectory
Copy-Item -LiteralPath (Join-Path $projectRoot "installer\Desinstalar.ps1") -Destination $packageDirectory
Copy-Item -LiteralPath (Join-Path $projectRoot "installer\LEIA-ME.txt") -Destination $packageDirectory

$zipPath = Join-Path $distributionDirectory "JogoDaVelha-Setup-$Version.zip"
Remove-Item -LiteralPath $zipPath -Force -ErrorAction SilentlyContinue
Compress-Archive -Path (Join-Path $packageDirectory "*") -DestinationPath $zipPath

New-Item -ItemType Directory -Path $bootstrapDirectory -Force | Out-Null
$bootstrapZip = Join-Path $bootstrapDirectory "JogoDaVelha-Setup-$Version.zip"
Copy-Item -LiteralPath $zipPath -Destination $bootstrapZip -Force

$bootstrapBatch = @"
@echo off
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0Setup.ps1"
if errorlevel 1 pause
"@
Set-Content -LiteralPath (Join-Path $bootstrapDirectory "Setup.bat") -Value $bootstrapBatch -Encoding ASCII

$bootstrapPowerShell = @"
`$ErrorActionPreference = "Stop"
`$packagePath = Join-Path `$PSScriptRoot "JogoDaVelha-Setup-$Version.zip"
`$extractionDirectory = Join-Path `$env:TEMP ("JogoDaVelha-Setup-" + [guid]::NewGuid().ToString("N"))
try {
    Expand-Archive -LiteralPath `$packagePath -DestinationPath `$extractionDirectory
    & (Join-Path `$extractionDirectory "Instalar.ps1")
} finally {
    Remove-Item -LiteralPath `$extractionDirectory -Recurse -Force -ErrorAction SilentlyContinue
}
"@
Set-Content -LiteralPath (Join-Path $bootstrapDirectory "Setup.ps1") -Value $bootstrapPowerShell -Encoding ASCII

$installerPath = Join-Path $distributionDirectory "JogoDaVelha-Setup-$Version.exe"
$sedPath = Join-Path $bootstrapDirectory "JogoDaVelha-Setup.sed"
$sedContents = @"
[Version]
Class=IEXPRESS
SEDVersion=3
[Options]
PackagePurpose=InstallApp
ShowInstallProgramWindow=1
HideExtractAnimation=1
UseLongFileName=1
InsideCompressed=0
CAB_FixedSize=0
CAB_ResvCodeSigning=0
RebootMode=N
InstallPrompt=
DisplayLicense=
FinishMessage=
TargetName=$installerPath
FriendlyName=Jogo da Velha
AppLaunched=Setup.bat
PostInstallCmd=<None>
AdminQuietInstCmd=
UserQuietInstCmd=
SourceFiles=SourceFiles
[SourceFiles]
SourceFiles0=$bootstrapDirectory
[SourceFiles0]
%FILE0%=
%FILE1%=
%FILE2%=
[Strings]
FILE0="JogoDaVelha-Setup-$Version.zip"
FILE1="Setup.bat"
FILE2="Setup.ps1"
"@
Set-Content -LiteralPath $sedPath -Value $sedContents -Encoding ASCII
Remove-Item -LiteralPath $installerPath -Force -ErrorAction SilentlyContinue
$iexpressPath = Join-Path $env:SystemRoot "System32\iexpress.exe"
& $iexpressPath /N /Q $sedPath
$previousLength = 0L
$stableChecks = 0
$deadline = [DateTime]::UtcNow.AddMinutes(5)
while ([DateTime]::UtcNow -lt $deadline -and $stableChecks -lt 3) {
    $makecabRunning = [Diagnostics.Process]::GetProcessesByName("makecab").Count -gt 0
    if ([IO.File]::Exists($installerPath)) {
        $currentLength = ([IO.FileInfo]::new($installerPath)).Length
        if (-not $makecabRunning -and $currentLength -gt 0 -and $currentLength -eq $previousLength) {
            $stableChecks++
        } else {
            $stableChecks = 0
        }
        $previousLength = $currentLength
    }
    if ($stableChecks -lt 3) {
        [Threading.Thread]::Sleep(1000)
    }
}
if (-not [IO.File]::Exists($installerPath) -or $stableChecks -lt 3) {
    throw "Nao foi possivel criar o instalador EXE do Windows. O pacote ZIP continua disponivel em $zipPath"
}

Write-Host "Instalador EXE pronto: $installerPath"
Write-Host "Pacote ZIP alternativo: $zipPath"
Write-Host "O jogo ja inclui o Java necessario."

if ((Get-Command candle.exe -ErrorAction SilentlyContinue) -and (Get-Command light.exe -ErrorAction SilentlyContinue)) {
    jpackage --type exe --input $inputDirectory --name JogoDaVelha --app-version $Version --main-jar "JogoDaVelha.jar" --main-class JogoDaVelha --icon $iconPath --dest $distributionDirectory
    if ($LASTEXITCODE -ne 0) {
        throw "O pacote EXE nativo falhou. O pacote ZIP continua disponivel."
    }
    Write-Host "Instalador EXE nativo criado em $distributionDirectory."
} else {
    Write-Host "WiX nao encontrado; para gerar tambem um EXE nativo, instale WiX Toolset 3 e execute este script novamente."
}