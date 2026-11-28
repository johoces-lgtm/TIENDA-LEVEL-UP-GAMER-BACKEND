$ruta = Join-Path $PSScriptRoot ".env"

if (Test-Path $ruta) {
    Write-Host "El archivo .env ya existe. Se conservara." -ForegroundColor Yellow
}
else {
    @(
        "DB_PASSWORD=$([guid]::NewGuid().ToString('N'))"
        "DB_ROOT_PASSWORD=$([guid]::NewGuid().ToString('N'))"
        "JWT_SECRET=$([guid]::NewGuid().ToString('N'))$([guid]::NewGuid().ToString('N'))"
        "DEMO_PASSWORD=$([guid]::NewGuid().ToString('N'))"
    ) | Set-Content -Path $ruta -Encoding ascii

    Write-Host "Entorno preparado correctamente." -ForegroundColor Green
}
