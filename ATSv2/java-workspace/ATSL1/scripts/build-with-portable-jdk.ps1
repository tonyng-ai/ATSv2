$ErrorActionPreference = 'Stop'

function Download-IfNeeded([string]$url, [string]$outFile) {
    if (Test-Path $outFile) { return }
    Write-Output "Downloading: $url"
    Invoke-WebRequest -Uri $url -OutFile $outFile -UseBasicParsing -ErrorAction Stop
}

function Ensure-Java8 {
    if (Get-Command java -ErrorAction SilentlyContinue) {
        Write-Output "java already available on PATH."
        return $true
    }

    $target = Join-Path $env:USERPROFILE 'jdk-portable'
    New-Item -ItemType Directory -Path $target -Force | Out-Null
    $zip = Join-Path $env:TEMP 'portable-jdk8.zip'
    $urls = @(
        'https://corretto.aws/downloads/latest/amazon-corretto-8-x64-windows-jdk.zip',
        'https://github.com/adoptium/temurin8-binaries/releases/latest/download/OpenJDK8U-jdk_x64_windows_hotspot.zip'
    )
    $downloaded = $false
    foreach ($u in $urls) {
        try {
            Download-IfNeeded -url $u -outFile $zip
            $downloaded = $true
            break
        } catch {
            Write-Warning ("JDK download failed from {0}: {1}" -f $u, $_)
        }
    }
    if (-not $downloaded) { throw 'Failed to download any JDK' }

    Add-Type -AssemblyName System.IO.Compression.FileSystem
    [System.IO.Compression.ZipFile]::ExtractToDirectory($zip, $target)
    $jdkDir = Get-ChildItem -Path $target -Directory | Where-Object { Test-Path (Join-Path $_.FullName 'bin\java.exe') } | Select-Object -First 1
    if (-not $jdkDir) { throw 'Could not find extracted JDK folder' }
    $env:JAVA_HOME = $jdkDir.FullName
    $env:PATH = $env:JAVA_HOME + '\bin;' + $env:PATH
    Write-Output ("JAVA_HOME set to {0}" -f $env:JAVA_HOME)
}

function Ensure-Maven {
    if (Get-Command mvn -ErrorAction SilentlyContinue) { Write-Output 'mvn on PATH'; return }
    $mvTarget = Join-Path $env:USERPROFILE 'maven-portable'
    New-Item -ItemType Directory -Path $mvTarget -Force | Out-Null
    $mvZip = Join-Path $env:TEMP 'portable-maven.zip'
    $mvUrlPrimary = 'https://archive.apache.org/dist/maven/maven-3/3.9.4/binaries/apache-maven-3.9.4-bin.zip'
    Download-IfNeeded -url $mvUrlPrimary -outFile $mvZip
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    [System.IO.Compression.ZipFile]::ExtractToDirectory($mvZip, $mvTarget)
    $mvDir = Join-Path $mvTarget 'apache-maven-3.9.4'
    if (-not (Test-Path $mvDir)) { throw 'Maven extraction failed' }
    $env:MAVEN_HOME = $mvDir
    $env:PATH = $env:MAVEN_HOME + '\bin;' + $env:PATH
    Write-Output ("MAVEN_HOME set to {0}" -f $env:MAVEN_HOME)
}

try {
    Ensure-Java8
    Ensure-Maven
} catch {
    Write-Error "Prereq setup failed: $_"
    exit 5
}

$projectDir = 'i:\SVN\ATSv2\ATSv2\java-workspace\ATSL1'
if (-not (Test-Path $projectDir)) { Write-Error "Project dir not found: $projectDir"; exit 6 }
Set-Location -LiteralPath $projectDir

Write-Output 'Maven version:'
mvn -B -v

Write-Output 'Running clean package...'
& mvn -B clean package
$code = $LASTEXITCODE
if ($code -ne 0) { Write-Error "Build failed (exit $code)"; exit $code }
Write-Output 'Build succeeded.'
exit 0
