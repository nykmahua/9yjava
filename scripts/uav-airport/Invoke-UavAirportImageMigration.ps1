param(
    [Parameter(Mandatory = $true)][string]$ConfigPath,
    [Parameter(Mandatory = $true)][string]$ServiceJar,
    [Parameter(Mandatory = $true)][string]$BackupDirectory,
    [string]$JdkDirectory = $env:JAVA_HOME,
    [string]$ImagesDirectory = (Join-Path $PSScriptRoot 'images'),
    [switch]$Apply
)

$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($JdkDirectory)) {
    throw '请指定 -JdkDirectory，或设置 JAVA_HOME（需要包含 javac 的 JDK 8 或更高版本）'
}
$taskJava = Join-Path $JdkDirectory 'bin/java.exe'
$taskJavac = Join-Path $JdkDirectory 'bin/javac.exe'
$taskConfig = (Resolve-Path -LiteralPath $ConfigPath).Path
$taskJar = (Resolve-Path -LiteralPath $ServiceJar).Path
$taskImages = (Resolve-Path -LiteralPath $ImagesDirectory).Path
$taskBackup = [IO.Path]::GetFullPath($BackupDirectory)
$taskWork = Join-Path ([IO.Path]::GetTempPath()) ('uav-airport-migration-' + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path (Join-Path $taskWork 'lib'), (Join-Path $taskWork 'classes') | Out-Null

# 复用部署包内的既有依赖，不联网安装，不修改服务包或项目配置。
Add-Type -AssemblyName System.IO.Compression.FileSystem
$taskArchive = [IO.Compression.ZipFile]::OpenRead($taskJar)
try {
    foreach ($taskEntry in $taskArchive.Entries) {
        if ($taskEntry.FullName -like 'BOOT-INF/lib/*.jar') {
            [IO.Compression.ZipFileExtensions]::ExtractToFile(
                $taskEntry, (Join-Path $taskWork ('lib/' + $taskEntry.Name)), $false)
        }
    }
} finally {
    $taskArchive.Dispose()
}

$taskLibraries = Join-Path $taskWork 'lib/*'
& $taskJavac -encoding UTF-8 -proc:none -cp $taskLibraries -d (Join-Path $taskWork 'classes') (Join-Path $PSScriptRoot 'UavAirportImageMigration.java')
if ($LASTEXITCODE -ne 0) { throw '迁移工具准备失败，未执行迁移' }
$taskClasspath = (Join-Path $taskWork 'classes') + ';' + $taskLibraries
$taskArguments = @('-Dfile.encoding=UTF-8', '-cp', $taskClasspath, 'UavAirportImageMigration', $taskConfig, $taskImages, $taskBackup)
if ($Apply) { $taskArguments += '--apply' }
& $taskJava @taskArguments
if ($LASTEXITCODE -ne 0) { throw '迁移失败，请保留快照并检查错误后重试' }
Write-Output "工具临时文件目录：$taskWork"
