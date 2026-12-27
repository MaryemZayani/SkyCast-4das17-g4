# Remplit Ville et Station par leurs API (ville-service, station-service et Keycloak demarres)
$v = "http://localhost:8082/api"
$ErrorActionPreference = "Stop"   # arret a la premiere erreur
function Envoyer($url, $corps) {
  Invoke-RestMethod -Method Post -Uri $url -Headers $script:h -ContentType "application/json; charset=utf-8" -Body ($corps | ConvertTo-Json)
}
$secret = Read-Host "Secret du client gateway"
$mdp = Read-Host "Mot de passe de admin1"
$token = (Invoke-RestMethod -Method Post -Uri "http://localhost:8180/realms/SkyCast/protocol/openid-connect/token" -Body @{
  grant_type="password"; client_id="gateway"; client_secret=$secret; username="admin1"; password=$mdp }).access_token
$h = @{ Authorization = "Bearer $token" }

$pays = Envoyer "$v/pays" @{ nom="Tunisie"; codeISO="TN" }
$region = Envoyer "$v/regions" @{ nom="Nord"; codeRegion="TN-N"; paysId=$pays.id }
$liste = @(@("Tunis","1000",36.80,10.18), @("Bizerte","7000",37.27,9.87), @("Sousse","4000",35.83,10.64), @("Sfax","3000",34.74,10.76))
foreach ($c in $liste) {
  $ville = Envoyer "$v/villes" @{ nom=$c[0]; codePostal=$c[1]; latitude=$c[2]; longitude=$c[3]; fuseauHoraire="Africa/Tunis"; population=100000; regionId=$region.id }
  $s = Envoyer "http://localhost:8083/api/stations" @{ nom="Station $($c[0])"; villeId=$ville.id; latitude=$c[2]; longitude=$c[3]; altitude=10; etat="ACTIVE" }
  Write-Host "$($c[0]) : villeId=$($ville.id) stationId=$($s.id)"
}
