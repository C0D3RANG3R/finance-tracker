# End-to-end check of the running stack, using made-up data
param([string]$BaseUrl = "http://localhost:8088")
$ErrorActionPreference = "Stop"
$api = "$BaseUrl/api/v1"
$user = @{ email = "smoke$(Get-Random)@example.com"; password = "made-up-password" } | ConvertTo-Json

function post($path, $data, $headers = @{}) {
  Invoke-RestMethod -Method Post "$api/$path" -Headers $headers -ContentType "application/json" -Body ($data | ConvertTo-Json)
}

# Wait up to 60 seconds for the backend to start
for ($i = 0; ; $i++) {
  try { Invoke-RestMethod -Method Post "$api/auth/register" -ContentType "application/json" -Body $user | Out-Null; break }
  catch { if ($i -ge 30) { throw }; Start-Sleep 2 }
}
$token = (Invoke-RestMethod -Method Post "$api/auth/login" -ContentType "application/json" -Body $user).accessToken
$h = @{ Authorization = "Bearer $token" }

$acc = (post "accounts" @{ name = "Smoke"; type = "CASH"; openingBalance = 0 } $h).id
$cat = (post "categories" @{ name = "Food"; kind = "EXPENSE" } $h).id
$today = Get-Date -Format "yyyy-MM-dd"
post "budgets" @{ categoryId = $cat; month = $today.Substring(0, 7); limitAmount = 100 } $h | Out-Null
post "transactions" @{ accountId = $acc; categoryId = $cat; amount = 150; txnDate = $today } $h | Out-Null

for ($i = 0; $i -lt 30; $i++) {
  $alerts = Invoke-RestMethod "$api/notifications" -Headers $h
  if ($alerts.message -match "Food budget") { Write-Host "PASS: alert received"; exit 0 }
  Start-Sleep 2
}
throw "FAIL: no alert within 60 seconds"
