$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$root=Split-Path $PSScriptRoot
$targets=Get-Content (Join-Path $root 'versions.json') -Raw | ConvertFrom-Json
$results=foreach($target in $targets) {
    $mc=$target.minecraft
    $file=Join-Path $root "build/$mc/libs/icon-modifier-3.0.1+mc$mc.jar"
    $zip=[IO.Compression.ZipFile]::OpenRead($file)
    try {
        $reader=[IO.StreamReader]::new($zip.GetEntry('fabric.mod.json').Open())
        try { $metadata=$reader.ReadToEnd() | ConvertFrom-Json } finally { $reader.Dispose() }
        if ($metadata.depends.minecraft -cne $mc) { throw "Incorrect Minecraft requirement in $file" }
        if ($metadata.version -cne "3.0.1+mc$mc") { throw "Incorrect version in $file" }
        foreach($name in 'com/customicon/IconScreen.class','com/customicon/IconFilePicker.class','com/customicon/IconText.class','com/customicon/IconTranslations.class','com/customicon/IconService.class','com/customicon/mixin/WindowMixin.class','com/customicon/mixin/OptionsScreenMixin.class','assets/customicon/lang/es_es.json','customicon.mixins.json') {
            if (-not $zip.GetEntry($name)) { throw "Missing $name in $file" }
        }
        $entry=$zip.GetEntry('com/customicon/IconScreen.class').Open()
        try { $bytes=[byte[]]::new(8); $null=$entry.Read($bytes,0,8) } finally { $entry.Dispose() }
        $major=($bytes[6]*256)+$bytes[7]
        $expected=if($mc -in '1.20.1','1.20.4'){61}elseif($mc.StartsWith('26.')){69}else{65}
        if($major -ne $expected) { throw "Wrong Java class version $major in $file" }
        $testPath=Join-Path $root "build/$mc/test-results/test/TEST-com.customicon.PngDecoderTest.xml"
        [xml]$tests=Get-Content $testPath -Raw
        if ([int]$tests.testsuite.tests -ne 6 -or [int]$tests.testsuite.failures -ne 0 -or [int]$tests.testsuite.errors -ne 0 -or [int]$tests.testsuite.skipped -ne 0) { throw "PNG tests did not pass for $mc" }
        [xml]$labels=Get-Content (Join-Path $root "build/$mc/test-results/test/TEST-com.customicon.IconTranslationsTest.xml") -Raw
        if ([int]$labels.testsuite.tests -ne 2 -or [int]$labels.testsuite.failures -ne 0 -or [int]$labels.testsuite.errors -ne 0 -or [int]$labels.testsuite.skipped -ne 0) { throw "Translation tests did not pass for $mc" }
        [PSCustomObject]@{minecraft=$mc;artifact="build/$mc/libs/icon-modifier-3.0.1+mc$mc.jar";tests_passed=8;sha512=(Get-FileHash $file -Algorithm SHA512).Hash.ToLowerInvariant();java_class_major=$major;archive_verified=$true;runtime_verified=$false}
    } finally { $zip.Dispose() }
}
$results | ConvertTo-Json -Depth 5 | Set-Content (Join-Path $root 'verification.json')
$results | Select-Object minecraft,java_class_major,archive_verified,runtime_verified | Format-Table
