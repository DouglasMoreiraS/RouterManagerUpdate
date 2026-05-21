param(
    [Parameter(Mandatory = $true)]
    [ValidatePattern('^\d+(\.\d+)*$')]
    [string]$Version,

    [string]$BaseDir = $PSScriptRoot,

    [string]$Changelog = "Correções",

    [switch]$Mandatory
)

$ErrorActionPreference = "Stop"

$JarName = "routermanager-$Version.jar"
$JarPath = Join-Path $BaseDir $JarName
$VersionJsonPath = Join-Path $BaseDir "version.json"

if (!(Test-Path -LiteralPath $JarPath -PathType Leaf)) {
    throw "Arquivo da versão não encontrado: $JarPath"
}

#IA: o hash é calculado sobre o JAR que será publicado, evitando divergência manual no version.json.
$Hash = (Get-FileHash -Algorithm SHA256 -LiteralPath $JarPath).Hash

$VersionInfo = [ordered]@{
    version = $Version
    fileName = $JarName
    sha256 = $Hash
    mandatory = $Mandatory.IsPresent
    changelog = $Changelog
}

$Json = $VersionInfo | ConvertTo-Json -Depth 5

#IA: UTF-8 evita textos quebrados como CorreÃ§Ãµes quando o servidor publica o JSON.
Set-Content -LiteralPath $VersionJsonPath -Value $Json -Encoding UTF8

Write-Host "version.json atualizado com sucesso."
Write-Host "Diretório: $BaseDir"
Write-Host "Versão: $Version"
Write-Host "Arquivo: $JarName"
Write-Host "SHA-256: $Hash"

