$ErrorActionPreference = 'Stop'

$root = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$stageRoot = [System.IO.Path]::GetFullPath((Join-Path $root 'tmp\submission'))
$stage = Join-Path $stageRoot 'QuanLyCafe_Test_Submission'
$outputDirectory = Join-Path $root 'output'
$zipPath = Join-Path $outputDirectory 'QuanLyCafe_Test_Submission.zip'

foreach ($target in @($stageRoot, $stage, $zipPath)) {
    $fullTarget = [System.IO.Path]::GetFullPath($target)
    if (!$fullTarget.StartsWith($root + [System.IO.Path]::DirectorySeparatorChar,
            [System.StringComparison]::OrdinalIgnoreCase)) {
        throw "Target escaped workspace: $fullTarget"
    }
}

if (Test-Path -LiteralPath $stageRoot) {
    Remove-Item -LiteralPath $stageRoot -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $stage,
    (Join-Path $stage '.github\workflows') | Out-Null
New-Item -ItemType Directory -Force -Path $outputDirectory | Out-Null

foreach ($item in @('README.md', '.gitignore', 'pom.xml', 'testng.xml', 'run-tests.cmd', 'docs', 'src', 'sql', 'scripts')) {
    $source = Join-Path $root $item
    if (Test-Path -LiteralPath $source) {
        Copy-Item -LiteralPath $source -Destination $stage -Recurse -Force
    }
}
Copy-Item -LiteralPath (Join-Path $root '.github\workflows\test.yml') `
    -Destination (Join-Path $stage '.github\workflows\test.yml') -Force
if (Test-Path -LiteralPath (Join-Path $root '.mvn')) {
    New-Item -ItemType Directory -Force -Path (Join-Path $stage '.mvn') | Out-Null
    Get-ChildItem -LiteralPath (Join-Path $root '.mvn') -Force |
        Copy-Item -Destination (Join-Path $stage '.mvn') -Recurse -Force
}

$emailConfig = Join-Path $stage 'src\main\resources\email.properties'
if (Test-Path -LiteralPath $emailConfig) {
    Remove-Item -LiteralPath $emailConfig -Force
}

$appConfigPath = Join-Path $stage 'src\main\java\utils\AppConfig.java'
$appConfig = Get-Content -LiteralPath $appConfigPath -Raw
$userPattern = '(?m)^(\s*private static final String LOCAL_JDBC_USER\s*=\s*).+?;$'
$passwordPattern = '(?m)^(\s*private static final String LOCAL_JDBC_PASSWORD\s*=\s*).+?;$'
$userEvaluator = [System.Text.RegularExpressions.MatchEvaluator]{
    param($match)
    $match.Groups[1].Value + '"YOUR_DB_USERNAME";'
}
$passwordEvaluator = [System.Text.RegularExpressions.MatchEvaluator]{
    param($match)
    $match.Groups[1].Value + '"YOUR_DB_PASSWORD";'
}
$appConfig = [regex]::Replace($appConfig, $userPattern, $userEvaluator)
$appConfig = [regex]::Replace($appConfig, $passwordPattern, $passwordEvaluator)
[System.IO.File]::WriteAllText($appConfigPath, $appConfig, [System.Text.UTF8Encoding]::new($false))

$persistencePath = Join-Path $stage 'src\main\resources\META-INF\persistence.xml'
$persistence = Get-Content -LiteralPath $persistencePath -Raw
$persistence = [regex]::Replace(
    $persistence,
    '(<property name="jakarta.persistence.jdbc.user"\s+value=")[^"]*(")',
    [System.Text.RegularExpressions.MatchEvaluator]{ param($match) $match.Groups[1].Value + 'YOUR_DB_USERNAME' + $match.Groups[2].Value }
)
$persistence = [regex]::Replace(
    $persistence,
    '(<property name="jakarta.persistence.jdbc.password"\s+value=")[^"]*(")',
    [System.Text.RegularExpressions.MatchEvaluator]{ param($match) $match.Groups[1].Value + 'YOUR_DB_PASSWORD' + $match.Groups[2].Value }
)
[System.IO.File]::WriteAllText($persistencePath, $persistence, [System.Text.UTF8Encoding]::new($false))

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
if (Test-Path -LiteralPath $zipPath) {
    Remove-Item -LiteralPath $zipPath -Force
}
$outputStream = [System.IO.File]::Open($zipPath, [System.IO.FileMode]::CreateNew)
$archive = [System.IO.Compression.ZipArchive]::new(
    $outputStream,
    [System.IO.Compression.ZipArchiveMode]::Create
)
try {
    foreach ($file in Get-ChildItem -LiteralPath $stage -Recurse -File) {
        $relativePath = $file.FullName.Substring($stage.Length + 1).Replace('\', '/')
        [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile(
            $archive,
            $file.FullName,
            $relativePath,
            [System.IO.Compression.CompressionLevel]::Optimal
        ) | Out-Null
    }
}
finally {
    $archive.Dispose()
    $outputStream.Dispose()
}

$archive = [System.IO.Compression.ZipFile]::OpenRead($zipPath)
try {
    $entryNames = @($archive.Entries | ForEach-Object FullName)
    $requiredEntries = @(
        'README.md', 'pom.xml', 'testng.xml', 'run-tests.cmd', '.github/workflows/test.yml',
        'docs/TEST_PLAN.md', 'docs/TEST_CASES.md', 'docs/TEST_RUN_GUIDE.md',
        'docs/ai-logs/06_test_optimization_ai.md',
        'src/test/java/servlet/SanPhamServletTest.java',
        'src/test/testng/java/com/cafe/ui/pages/CrudPage.java'
    )
    $missingEntries = @($requiredEntries | Where-Object { $_ -notin $entryNames })
    $emailEntries = @($entryNames | Where-Object { $_ -match '(^|/)email\.properties$' })
    $presentationEntries = @($entryNames | Where-Object { $_ -match '(?i)(^|/)(presentation|slides?)(/|$)|\.(pptx|pdf)$' })
    $appEntry = $archive.GetEntry('src/main/java/utils/AppConfig.java')
    $xmlEntry = $archive.GetEntry('src/main/resources/META-INF/persistence.xml')
    if (!$appEntry -or !$xmlEntry) {
        throw 'Database configuration files are missing from the ZIP.'
    }
    $reader = [System.IO.StreamReader]::new($appEntry.Open())
    $packagedAppConfig = $reader.ReadToEnd()
    $reader.Dispose()
    $reader = [System.IO.StreamReader]::new($xmlEntry.Open())
    $packagedPersistence = $reader.ReadToEnd()
    $reader.Dispose()
    $unsafeDatabaseConfig = (
        $packagedAppConfig -match 'LOCAL_JDBC_PASSWORD\s*=\s*"(?!YOUR_DB_PASSWORD)[^"]+"' -or
        $packagedPersistence -match 'jakarta.persistence.jdbc.password"\s+value="(?!YOUR_DB_PASSWORD)[^"]+"'
    )
    $buildOutputs = @($entryNames | Where-Object { $_ -match '(^|/)(target|\.git|\.idea|\.vscode)/' })
    if ($missingEntries.Count -gt 0 -or $emailEntries.Count -gt 0 -or
            $unsafeDatabaseConfig -or $buildOutputs.Count -gt 0 -or $presentationEntries.Count -gt 0) {
        throw "ZIP check failed: missing=$($missingEntries.Count), emailConfig=$($emailEntries.Count), unsafeDb=$unsafeDatabaseConfig, buildOutput=$($buildOutputs.Count), presentation=$($presentationEntries.Count)"
    }
}
finally {
    $archive.Dispose()
}

Get-Item -LiteralPath $zipPath | Select-Object FullName, Length, LastWriteTime
Write-Output "ZIP checked: $($entryNames.Count) files, required source and docs included, local email config excluded, database credentials sanitized, build outputs and slide files omitted."
