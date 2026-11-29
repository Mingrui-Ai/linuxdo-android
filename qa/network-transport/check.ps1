param([Parameter(Mandatory)][string]$DeviceSerial, [string]$Adb = 'adb', [int]$AdbPort = 5037)
$ErrorActionPreference = 'Stop'
foreach ($group in @('replay','system')) {
    $expected = if ($group -eq 'replay') { 7 } else { 3 }
    $lines = @(& $Adb -P $AdbPort -s $DeviceSerial shell am instrument -w -r -e group $group org.linuxdo.android.debug.test/localqa.TransportChecks)
    $exitCode = $LASTEXITCODE
    $lines
    if ($exitCode -ne 0 -or ($lines -match '^INSTRUMENTATION_RESULT: fatal=') -or
        @($lines -match '^INSTRUMENTATION_RESULT: \w+=PASS\b').Count -ne $expected -or
        -not ($lines -match '^INSTRUMENTATION_CODE: -1\s*$')) { throw "Transport group '$group' did not pass." }
}
