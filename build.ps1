# Builds dist/mrogue.jar (needs Java 17+) and dist/mrogue-windows.zip (mrogue.exe, Java bundled)
# Usage: ./build.ps1          -> version 1.0.0
#        ./build.ps1 1.2.0    -> custom version
param([string]$Version = "1.0.0")

$ErrorActionPreference = "Stop"
$Version = $Version.TrimStart("v")
$jline = (Resolve-Path "src/lib/jline-3.30.6.jar").Path

function Check { if ($LASTEXITCODE -ne 0) { throw "Build failed" } }

Remove-Item -Recurse -Force build, dist -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force build/classes, build/jar, dist | Out-Null

Write-Host "Compiling..."
$sources = (Get-ChildItem src -Filter *.java).FullName
javac --release 17 -encoding UTF-8 -cp $jline -d build/classes $sources; Check

Write-Host "Building jar..."
# unpack jline into our classes so the jar has everything inside it
Push-Location build/classes
jar xf $jline; Check
Pop-Location
Remove-Item build/classes/META-INF/MANIFEST.MF, build/classes/META-INF/*.SF, build/classes/META-INF/*.RSA, build/classes/META-INF/*.DSA -ErrorAction SilentlyContinue
Get-ChildItem build/classes -Recurse -Filter module-info.class | Remove-Item

Set-Content build/manifest.txt "Main-Class: Main`nMulti-Release: true`nEnable-Native-Access: ALL-UNNAMED`n" -NoNewline -Encoding ascii
jar --create --file build/jar/mrogue.jar --manifest build/manifest.txt -C build/classes .; Check
Copy-Item build/jar/mrogue.jar dist/mrogue.jar

Write-Host "Building exe..."
jpackage --type app-image --name mrogue --input build/jar --main-jar mrogue.jar --main-class Main `
    --dest build/app --app-version $Version --win-console `
    --java-options "--enable-native-access=ALL-UNNAMED" `
    --add-modules "java.base,java.logging,jdk.unsupported" `
    --jlink-options "--strip-debug --no-header-files --no-man-pages --compress=zip-9"; Check

Compress-Archive -Path build/app/mrogue -DestinationPath dist/mrogue-windows.zip

Write-Host "Done: dist/mrogue.jar and dist/mrogue-windows.zip"