Param(
  [string] $BaseUrl = "http://localhost:8080",
  [string] $AdminUser = "admin",
  [string] $AdminPass = "admin",
  [string] $Realm = "cacvg",
  [string] $ClientId = "atejo",
  [string[]] $ClientRoles = @("admin","operator","consultant"),
  [string] $NewUsername = "operator1",
  [string] $NewUserPassword = "Passw0rd!",
  [switch] $VerboseLogs
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

function Write-Info($msg) { Write-Host "[INFO]  $msg" -ForegroundColor Cyan }
function Write-Ok($msg) { Write-Host "[OK]    $msg" -ForegroundColor Green }
function Write-Warn($msg) { Write-Host "[WARN]  $msg" -ForegroundColor Yellow }
function Write-Err($msg) { Write-Host "[ERROR] $msg" -ForegroundColor Red }

function Invoke-Keycloak([string]$Method, [string]$Url, [hashtable]$Headers, $Body = $null) {
  if ($VerboseLogs) { Write-Info "$Method $Url" }
  if ($Body -and $VerboseLogs) { try { Write-Host ($Body | ConvertTo-Json -Depth 10) } catch { Write-Host "(non-json body)" } }
  $isJsonObject = ($Body -is [hashtable] -or $Body -is [pscustomobject])
  $isJsonArray = ($Body -is [System.Array] -or $Body -is [System.Collections.IEnumerable]) -and -not ($Body -is [string])
  if ($Body -and ($isJsonObject -or $isJsonArray)) {
    return Invoke-RestMethod -Method $Method -Uri $Url -Headers $Headers -Body ($Body | ConvertTo-Json -Depth 10) -ContentType 'application/json'
  } elseif ($Body -and ($Body -is [string])) {
    return Invoke-RestMethod -Method $Method -Uri $Url -Headers $Headers -Body $Body -ContentType 'application/x-www-form-urlencoded'
  } else {
    return Invoke-RestMethod -Method $Method -Uri $Url -Headers $Headers
  }
}

function Wait-For-Keycloak([string]$Url, [int]$TimeoutSec = 120) {
  Write-Info "Waiting for Keycloak at $Url ..."
  $sw = [Diagnostics.Stopwatch]::StartNew()
  while ($sw.Elapsed.TotalSeconds -lt $TimeoutSec) {
    try {
      $r = Invoke-WebRequest -UseBasicParsing -Uri "$Url/realms/master/.well-known/openid-configuration" -Method Get -TimeoutSec 5
      if ($r.StatusCode -eq 200) { Write-Ok "Keycloak is reachable."; return }
    } catch { Start-Sleep -Seconds 3 }
  }
  throw "Keycloak not reachable on $Url within $TimeoutSec seconds."
}

function Get-AdminToken() {
  $tokenUrl = "$BaseUrl/realms/master/protocol/openid-connect/token"
  $form = "client_id=admin-cli&username=$([uri]::EscapeDataString($AdminUser))&password=$([uri]::EscapeDataString($AdminPass))&grant_type=password"
  $resp = Invoke-RestMethod -Method Post -Uri $tokenUrl -ContentType 'application/x-www-form-urlencoded' -Body $form
  return $resp.access_token
}

function Ensure-Realm([string]$Realm, [hashtable]$Headers) {
  try {
    Invoke-Keycloak -Method Get -Url "$BaseUrl/admin/realms/$Realm" -Headers $Headers | Out-Null
    Write-Ok "Realm '$Realm' already exists."
  } catch {
    Write-Info "Creating realm '$Realm' ..."
    $body = @{ realm = $Realm; enabled = $true }
    Invoke-Keycloak -Method Post -Url "$BaseUrl/admin/realms" -Headers $Headers -Body $body | Out-Null
    Write-Ok "Realm '$Realm' created."
  }
}

function Get-ClientId([string]$Realm, [string]$ClientId, [hashtable]$Headers) {
  $list = Invoke-Keycloak -Method Get -Url "$BaseUrl/admin/realms/$Realm/clients?clientId=$([uri]::EscapeDataString($ClientId))" -Headers $Headers
  if ($null -ne $list -and $list.Count -gt 0) {
    return $list[0].id
  }
  return $null
}

function Ensure-Client([string]$Realm, [string]$ClientId, [hashtable]$Headers) {
  $id = Get-ClientId -Realm $Realm -ClientId $ClientId -Headers $Headers
  if ($null -ne $id) { Write-Ok "Client '$ClientId' exists (id=$id)."; return $id }
  Write-Info "Creating client '$ClientId' ..."
  $body = @{
    clientId = $ClientId
    enabled = $true
    protocol = 'openid-connect'
    publicClient = $false
    directAccessGrantsEnabled = $true
    standardFlowEnabled = $true
    serviceAccountsEnabled = $true
    authorizationServicesEnabled = $false
  }
  Invoke-Keycloak -Method Post -Url "$BaseUrl/admin/realms/$Realm/clients" -Headers $Headers -Body $body | Out-Null
  $id = Get-ClientId -Realm $Realm -ClientId $ClientId -Headers $Headers
  if (-not $id) { throw "Failed to create client '$ClientId'" }
  Write-Ok "Client '$ClientId' created (id=$id)."
  return $id
}

function Ensure-ClientRole([string]$Realm, [string]$ClientUuid, [string]$RoleName, [hashtable]$Headers) {
  try {
    $role = Invoke-Keycloak -Method Get -Url "$BaseUrl/admin/realms/$Realm/clients/$ClientUuid/roles/$RoleName" -Headers $Headers
    Write-Ok "Role '$RoleName' exists."
    return $role
  } catch {
    Write-Info "Creating role '$RoleName' ..."
    $body = @{ name = $RoleName }
    Invoke-Keycloak -Method Post -Url "$BaseUrl/admin/realms/$Realm/clients/$ClientUuid/roles" -Headers $Headers -Body $body | Out-Null
    $role = Invoke-Keycloak -Method Get -Url "$BaseUrl/admin/realms/$Realm/clients/$ClientUuid/roles/$RoleName" -Headers $Headers
    Write-Ok "Role '$RoleName' created."
    return $role
  }
}

function Get-ClientSecret([string]$Realm, [string]$ClientUuid, [hashtable]$Headers) {
  $resp = Invoke-Keycloak -Method Get -Url "$BaseUrl/admin/realms/$Realm/clients/$ClientUuid/client-secret" -Headers $Headers
  return $resp.value
}

function Get-UserId([string]$Realm, [string]$Username, [hashtable]$Headers) {
  $arr = Invoke-Keycloak -Method Get -Url "$BaseUrl/admin/realms/$Realm/users?username=$([uri]::EscapeDataString($Username))&exact=true" -Headers $Headers
  if ($null -ne $arr -and $arr.Count -gt 0) { return $arr[0].id }
  return $null
}

function Ensure-User([string]$Realm, [string]$Username, [string]$Password, [hashtable]$Headers) {
  $uid = Get-UserId -Realm $Realm -Username $Username -Headers $Headers
  if ($uid) { Write-Ok "User '$Username' exists (id=$uid)."; return $uid }
  Write-Info "Creating user '$Username' ..."
  $body = @{ username = $Username; enabled = $true; emailVerified = $true }
  Invoke-Keycloak -Method Post -Url "$BaseUrl/admin/realms/$Realm/users" -Headers $Headers -Body $body | Out-Null
  $uid = Get-UserId -Realm $Realm -Username $Username -Headers $Headers
  if (-not $uid) { throw "Failed to create user '$Username'" }
  Write-Ok "User '$Username' created (id=$uid). Setting password..."
  $pwdBody = @{ type = 'password'; value = $Password; temporary = $false }
  Invoke-Keycloak -Method Put -Url "$BaseUrl/admin/realms/$Realm/users/$uid/reset-password" -Headers $Headers -Body $pwdBody | Out-Null
  Write-Ok "Password set for user '$Username'."
  return $uid
}

function Ensure-UserClientRoles([string]$Realm, [string]$UserId, [string]$ClientUuid, [string[]]$RoleNames, [hashtable]$Headers) {
  $roleReps = @()
  foreach ($rn in $RoleNames) {
    $r = Invoke-Keycloak -Method Get -Url "$BaseUrl/admin/realms/$Realm/clients/$ClientUuid/roles/$rn" -Headers $Headers
    $roleReps += $r
  }
  Invoke-Keycloak -Method Post -Url "$BaseUrl/admin/realms/$Realm/users/$UserId/role-mappings/clients/$ClientUuid" -Headers $Headers -Body $roleReps | Out-Null
  Write-Ok "Assigned client roles [$(($RoleNames -join ', '))] to user."
}

try {
  Wait-For-Keycloak -Url $BaseUrl
  $token = Get-AdminToken
  $headers = @{ Authorization = "Bearer $token" }

  Ensure-Realm -Realm $Realm -Headers $headers
  $clientUuid = Ensure-Client -Realm $Realm -ClientId $ClientId -Headers $headers

  $createdRoles = @()
  foreach ($role in $ClientRoles) {
    $rep = Ensure-ClientRole -Realm $Realm -ClientUuid $clientUuid -RoleName $role -Headers $headers
    $createdRoles += $rep.name
  }

  $clientSecret = Get-ClientSecret -Realm $Realm -ClientUuid $clientUuid -Headers $headers

  $userId = Ensure-User -Realm $Realm -Username $NewUsername -Password $NewUserPassword -Headers $headers
  # Assign the lowest-privileged role by default
  Ensure-UserClientRoles -Realm $Realm -UserId $userId -ClientUuid $clientUuid -RoleNames @('operator') -Headers $headers

  Write-Host ""; Write-Ok "Setup complete."
  Write-Host "Realm:        $Realm"
  Write-Host "Client ID:    $ClientId"
  Write-Host "Client Secret: $clientSecret"
  Write-Host "User:         $NewUsername / $NewUserPassword"
  Write-Host "Roles:        $($ClientRoles -join ', ')"
  Write-Host ""
  Write-Info "Set these env vars for UI (PowerShell):"
  Write-Host "$env:API_KEYCLOAK_URL = '$BaseUrl'"
  Write-Host "$env:REALM = '$Realm'"
  Write-Host "$env:CLIENT_ID = '$ClientId'"
  Write-Host "$env:CLIENT_SECRET = '$clientSecret'"
  Write-Host "$env:API_BACKEND_URL_DEFAULT = 'http://localhost:8084'"
} catch {
  Write-Err $_
  exit 1
}
