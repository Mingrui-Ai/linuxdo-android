param([Parameter(Mandatory)][string]$DeviceSerial, [string]$Adb = 'adb')
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path "$PSScriptRoot/../..").Path
$testApk = Join-Path $root 'app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk'
$appApk = Join-Path $root 'app/build/outputs/apk/debug/app-debug.apk'
$pkg = 'org.linuxdo.android.debug'
$remoteApp = (& $Adb -s $DeviceSerial shell pm path $pkg).Trim() -replace '^package:', ''
if ($LASTEXITCODE -or $remoteApp -notmatch '^/data/app/[A-Za-z0-9._~+/=\-]+/base\.apk$') { throw 'Test app missing' }
$remoteHash = ((& $Adb -s $DeviceSerial shell sha256sum $remoteApp) -split '\s+')[0]
if ($LASTEXITCODE -or $remoteHash -ne (Get-FileHash -LiteralPath $appApk -Algorithm SHA256).Hash) { throw 'Device is running a different build' }
$probe = '/data/local/tmp/linuxdo-topic-review-' + [guid]::NewGuid().ToString('N') + '.apk'
try {
    & $Adb -s $DeviceSerial push $testApk $probe
    if ($LASTEXITCODE) { throw 'Test APK transfer failed' }
    & $Adb -s $DeviceSerial shell chmod 444 $probe
    if ($LASTEXITCODE) { throw 'Test APK setup failed' }
    $lines = @(& $Adb -s $DeviceSerial shell "CLASSPATH=${remoteApp}:$probe" app_process /system/bin localqa.ReviewChecks)
    $code = $LASTEXITCODE
    $lines
    if ($code -or !($lines -match '^PASS_TOTAL=\d+$')) { throw 'Offline checks failed' }
} finally { & $Adb -s $DeviceSerial shell rm -f $probe }
