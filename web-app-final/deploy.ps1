# Manual Deployment Script for GitHub Pages
# Use this if 'npm run deploy' fails

Write-Host "Building project..."
npm run build

if ($LASTEXITCODE -ne 0) {
    Write-Error "Build failed"
    exit 1
}

$distDir = "dist"
$repoUrl = "https://github.com/spawn9859/casino-tracker.git"

Write-Host "Deploying to GitHub Pages..."
Push-Location $distDir

# Initialize/Reset git in dist folder
if (Test-Path .git) {
    Remove-Item .git -Recurse -Force
}
git init
git checkout -b gh-pages
git add .
git commit -m "Deploy update $(Get-Date)"
git remote add origin $repoUrl

# Force push to overwrite gh-pages branch
git push -u origin gh-pages --force

Pop-Location

Write-Host "Deployment Complete! Check https://spawn9859.github.io/casino-tracker/"
