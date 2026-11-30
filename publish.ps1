# commits everything and pushes the feature branch
# run with: powershell -ExecutionPolicy Bypass -File .\publish.ps1
$branch = git rev-parse --abbrev-ref HEAD
if ($branch -eq "master" -or $branch -eq "main") {
    Write-Host "You are on $branch. Run: git checkout -b feature/spring-security"
    exit 1
}

git add .
git commit -m "Add Spring Security with database authentication, BCrypt, role based access, Swagger basic auth, and tests"
git push -u origin $branch

Write-Host "Pushed $branch. Open a pull request into master on GitHub and merge it."
