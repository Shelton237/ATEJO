Param(
  [string] $BaseUrl = "http://localhost:8080",
  [string] $Realm = "cacvg",
  [string] $AdminUser = "admin",
  [string] $AdminPass = "admin",
  [string] $ClientId = "atejo"
)
$ErrorActionPreference = 'Stop'
$tokenResp = Invoke-RestMethod -Method Post -Uri "$BaseUrl/realms/master/protocol/openid-connect/token" -ContentType 'application/x-www-form-urlencoded' -Body "client_id=admin-cli&username=$AdminUser&password=$AdminPass&grant_type=password"
$headers = @{ Authorization = "Bearer $($tokenResp.access_token)" }
$clients = Invoke-RestMethod -Headers $headers -Uri "$BaseUrl/admin/realms/$Realm/clients?clientId=$ClientId"
$cid = $clients[0].id
$secret = (Invoke-RestMethod -Headers $headers -Uri "$BaseUrl/admin/realms/$Realm/clients/$cid/client-secret").value
Write-Output $secret
