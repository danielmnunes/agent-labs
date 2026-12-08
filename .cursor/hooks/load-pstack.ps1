# Loads the pstack plugin for this project only.
# Cursor runs this on workspaceOpen and reads pluginPaths from stdout.
# https://cursor.com/docs/hooks

$ErrorActionPreference = "Stop"

$raw = @($input) -join "`n"
if ([string]::IsNullOrWhiteSpace($raw)) {
  $raw = [Console]::In.ReadToEnd()
}

$projectRoot = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot "..\..")).TrimEnd('\', '/')
$pluginPath = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot "..\plugins\pstack")).TrimEnd('\', '/')

if (-not (Test-Path -LiteralPath $pluginPath)) {
  exit 0
}

$matched = $false
if (-not [string]::IsNullOrWhiteSpace($raw)) {
  $payload = $raw | ConvertFrom-Json
  foreach ($root in @($payload.workspace_roots)) {
    if ([string]::IsNullOrWhiteSpace($root)) { continue }
    $normalized = [System.IO.Path]::GetFullPath($root).TrimEnd('\', '/')
    if ($normalized.Equals($projectRoot, [System.StringComparison]::OrdinalIgnoreCase)) {
      $matched = $true
      break
    }
  }
}

if (-not $matched) {
  exit 0
}

$escaped = $pluginPath.Replace('\', '\\')
Write-Output "{`"pluginPaths`":[`"$escaped`"]}"
exit 0
