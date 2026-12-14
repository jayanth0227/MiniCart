
$envFile = Join-Path (Split-Path $PSScriptRoot -Parent) ".env.local"

if (-not (Test-Path $envFile)) {
    throw ".env.local file not found in project root."
}

Get-Content $envFile | ForEach-Object {
    $line = $_.Trim()

    if ($line -and -not $line.StartsWith("#")) {
        $parts = $line -split "=", 2

        if ($parts.Count -eq 2) {
            $name = $parts[0].Trim()
            $value = $parts[1].Trim()

            if ($name -match '^[A-Za-z_][A-Za-z0-9_]*$') {
                [Environment]::SetEnvironmentVariable($name, $value, "Process")
            }
        }
    }
}

Write-Host "MiniCart environment variables loaded successfully!" -ForegroundColor Green
