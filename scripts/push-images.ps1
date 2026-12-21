# builds all three images and pushes them to ecr tagged with the current git commit
# run from the repo root after aws login
# needs the ecr credential helper set up for my registry (lesson 15.2)

# stop at the first error, including errors from programs like docker and git
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true

# the tag has to describe exactly whats in the image
# uncommitted changes would be baked in under a commit id that doesnt contain them
if (git status --porcelain) {
    throw 'Commit or stash your changes first so the image matches its git commit'
}

$account = aws sts get-caller-identity --query Account --output text
$registry = "$account.dkr.ecr.us-east-1.amazonaws.com"
$tag = git rev-parse --short HEAD

# the ecr credential helper reads aws credentials from these variables
aws configure export-credentials --format powershell | Out-String | Invoke-Expression

try {
    foreach ($app in 'goals-service', 'projections-service', 'frontend') {
        $image = "$registry/retirement-tracker/${app}:$tag"
        # provenance false builds one plain image instead of an index plus an attestation
        # so ecr scans it directly and the keep 5 lifecycle rule counts real images
        docker build --provenance=false -t $image "./$app"
        docker push $image
    }
}
finally {
    # dont leave short lived credentials in this window even if a push failed
    Remove-Item Env:AWS_ACCESS_KEY_ID, Env:AWS_SECRET_ACCESS_KEY, Env:AWS_SESSION_TOKEN, Env:AWS_CREDENTIAL_EXPIRATION -ErrorAction SilentlyContinue
}

"Pushed all three images with tag $tag"