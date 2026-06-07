# Creates the wasac_billing PostgreSQL database (run once before first app start)
param(
    [string]$DbHost = "localhost",
    [int]$Port = 5432,
    [string]$User = "postgres",
    [string]$Password = "mukabareke",
    [string]$Database = "wasac_billing"
)

function Invoke-Psql {
    param([string]$Sql)
    $env:PGPASSWORD = $Password
    if (Get-Command psql -ErrorAction SilentlyContinue) {
        psql -U $User -h $DbHost -p $Port -d postgres -c $Sql
        return $LASTEXITCODE
    }
    docker run --rm -e PGPASSWORD=$Password postgres:15 `
        psql -h host.docker.internal -U $User -p $Port -d postgres -c $Sql
    return $LASTEXITCODE
}

function Test-DatabaseExists {
    $env:PGPASSWORD = $Password
    if (Get-Command psql -ErrorAction SilentlyContinue) {
        $result = psql -U $User -h $DbHost -p $Port -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='$Database'" 2>$null
        return ($result -eq "1")
    }
    $result = docker run --rm -e PGPASSWORD=$Password postgres:15 `
        psql -h host.docker.internal -U $User -p $Port -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='$Database'" 2>$null
    return ($result -eq "1")
}

Write-Host "Checking PostgreSQL at ${DbHost}:${Port}..."

if (-not (Test-DatabaseExists)) {
    if (Invoke-Psql "CREATE DATABASE $Database;" -ne 0) {
        Write-Error "Cannot connect or create database. Options:`n  1. Start Docker DB: docker compose up -d db  then run with -Port 15432`n  2. Ensure local PostgreSQL is running on port $Port`n  3. IntelliJ: Active profiles = local (uses H2, no PostgreSQL)"
        exit 1
    }
    Write-Host "Database '$Database' created."
} else {
    Write-Host "Database '$Database' already exists."
}
