#!/usr/bin/env pwsh
param()

$ErrorActionPreference = 'Stop'

# Portable JDK (Corretto 8) + Maven downloader + project builder for Windows PowerShell
$MAVEN_VER = '3.9.4'
$MAVEN_ZIP = "apache-maven-$MAVEN_VER-bin.zip"
$MAVEN_URL = "https://dlcdn.apache.org/maven/maven-3/$MAVEN_VER/binaries/$MAVEN_ZIP"
 # try primary and archive mirrors
 $MAVEN_URLS = @(
     $MAVEN_URL,
     "https://archive.apache.org/dist/maven/maven-3/$MAVEN_VER/binaries/$MAVEN_ZIP"
 )
$TARGET = Join-Path $env:USERPROFILE 'maven-portable'
$TEMP_ZIP = Join-Path $env:TEMP $MAVEN_ZIP

function Ensure-Maven {
    if (Get-Command mvn -ErrorAction SilentlyContinue) {
        Write-Output "mvn already available on PATH."
        return $true
    }

    Write-Output "Downloading Maven $MAVEN_VER..."
    New-Item -ItemType Directory -Path $TARGET -Force | Out-Null
    if (-Not (Test-Path $TEMP_ZIP)) {
        $downloaded = $false
        foreach ($u in $MAVEN_URLS) {
            try {
                Write-Output "Attempting download: $u"
                Invoke-WebRequest -Uri $u -OutFile $TEMP_ZIP -UseBasicParsing -ErrorAction Stop
                $downloaded = $true
                break
            } catch {
                Write-Warning ("Download failed from {0}: {1}" -f $u, $_)
            }
        }
        if (-Not $downloaded) {
            throw "Unable to download Maven from configured URLs."
        }
    }

    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $extractPath = Join-Path $TARGET "apache-maven-$MAVEN_VER"
    if (-Not (Test-Path $extractPath)) {
        [System.IO.Compression.ZipFile]::ExtractToDirectory($TEMP_ZIP, $TARGET)
    }

    $env:MAVEN_HOME = $extractPath
    $env:PATH = $env:MAVEN_HOME + '\bin;' + $env:PATH
    Write-Output ("Maven extracted to {0} and PATH updated for this session." -f $extractPath)
    return $true
}

try {
    Ensure-Maven | Out-Null
} catch {
    Write-Error "Failed to ensure Maven is available: $_"
    exit 2
}

# Ensure Java (JDK 8) is available for this session; download portable Corretto 8 if needed
function Ensure-Java {
    if (Get-Command java -ErrorAction SilentlyContinue) {
        Write-Output "java already available on PATH."
        return $true
    }

    Write-Output "Java not found — downloading portable JDK 8..."
    $JDK_TARGET = Join-Path $env:USERPROFILE 'jdk-portable'
    $JDK_ZIP = 'amazon-corretto-8-x64-windows-jdk.zip'
    $JDK_TEMP = Join-Path $env:TEMP $JDK_ZIP
    $JDK_URLS = @(
        'https://corretto.aws/downloads/latest/amazon-corretto-8-x64-windows-jdk.zip',
        'https://github.com/adoptium/temurin8-binaries/releases/latest/download/OpenJDK8U-jdk_x64_windows_hotspot.zip'
    )

    New-Item -ItemType Directory -Path $JDK_TARGET -Force | Out-Null
    if (-Not (Test-Path $JDK_TEMP)) {
        $downloaded = $false
        foreach ($u in $JDK_URLS) {
            try {
                Write-Output "Attempting JDK download: $u"
                Invoke-WebRequest -Uri $u -OutFile $JDK_TEMP -UseBasicParsing -ErrorAction Stop
                $downloaded = $true
                break
            } catch {
                Write-Warning ("JDK download failed from {0}: {1}" -f $u, $_)
            }
        }
        if (-Not $downloaded) {
            throw "Unable to download JDK from configured URLs."
        }
    }

    Add-Type -AssemblyName System.IO.Compression.FileSystem
    # Extract to a subfolder and find the top-level folder
    [System.IO.Compression.ZipFile]::ExtractToDirectory($JDK_TEMP, $JDK_TARGET)
    # Attempt to locate jdk folder
    $jdkDir = Get-ChildItem -Path $JDK_TARGET -Directory | Where-Object { Test-Path (Join-Path $_.FullName 'bin\java.exe') } | Select-Object -First 1
    if (-not $jdkDir) {
        throw "Extracted JDK folder not found under $JDK_TARGET"
    }

    $env:JAVA_HOME = $jdkDir.FullName
    $env:PATH = $env:JAVA_HOME + '\bin;' + $env:PATH
    Write-Output ("JAVA_HOME set to {0} and PATH updated for this session." -f $env:JAVA_HOME)
    return $true
}

try {
    Ensure-Java | Out-Null
} catch {
    Write-Error "Failed to ensure Java is available: $_"
    exit 4
}

# Change to project directory and build
$projectDir = 'i:\SVN\ATSv2\ATSv2\java-workspace\ATSL1'
if (-Not (Test-Path $projectDir)) {
    Write-Error "Project directory not found: $projectDir"
    exit 3
}

Set-Location -LiteralPath $projectDir

Write-Output "Maven version:"
mvn -B -v

Write-Output "Running clean package..."
$exit = & mvn -B clean package
$code = $LASTEXITCODE
if ($code -ne 0) {
    Write-Error "Maven build failed with exit code $code"
    exit $code
}

Write-Output "Maven build completed successfully."
exit 0
