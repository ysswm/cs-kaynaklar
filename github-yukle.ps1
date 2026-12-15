param(
    [Parameter(Mandatory = $true)]
    [string]$RepoUrl
)

$ErrorActionPreference = "Stop"

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    Write-Host "Git bulunamadi. Kurmak icin su komutu calistirabilirsiniz:" -ForegroundColor Yellow
    Write-Host "  winget install Git.Git" -ForegroundColor Cyan
    Write-Host "Ardindan yeni bir PowerShell acip bu betigi tekrar calistirin." -ForegroundColor Yellow
    exit 1
}

Set-Location $PSScriptRoot

if (-not (Test-Path ".git")) {
    git init
}

git branch -M main
git add -A

$status = git status --porcelain
if ($status) {
    git commit -m "CloudStream Turkce kaynaklar ve GitHub Actions derleyicisi"
}

$existingRemote = git remote 2>$null
if ($existingRemote -contains "origin") {
    git remote set-url origin $RepoUrl
} else {
    git remote add origin $RepoUrl
}

Write-Host "GitHub'a gonderiliyor ($RepoUrl)..." -ForegroundColor Green
git push -u origin main

Write-Host ""
Write-Host "Tamamlandi! Simdi GitHub deponuzda 'Actions' sekmesinden 'CloudStream Derleyici' isleminin bitmesini bekleyin." -ForegroundColor Cyan
