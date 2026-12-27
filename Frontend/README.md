# SkyCast – Front Angular 21

## Lancer

```powershell
npm install
npm start
```

Le front s'ouvre sur http://localhost:4200. `proxy.conf.json` envoie les appels `/api` vers la Gateway (http://localhost:8080).

À lancer avant : Eureka, Keycloak (8180), Ville, Relevé, Prévision et la Gateway.

## Prévision : terminé et relié au back

| Rôle | Page | Contenu |
|---|---|---|
| Visiteur | `/previsions` | Semaine d'une ville, sans connexion |
| User | `/user/previsions` | Semaine, toutes les prévisions, prévu et mesuré |
| Admin | `/admin/previsions` | Tout ce qui précède, plus ajouter, modifier, supprimer et comparer |

- `core/prevision/prevision.service.ts` : les appels vers le back
- `core/auth/keycloak.ts` : connexion, protection des pages et envoi du token
- `shared/prevision/` : les blocs réutilisés par les 3 rôles (semaine, ciel animé, tableau, comparaisons)

## Keycloak

Dans le realm `SkyCast`, créer le client `skycast-front` :
Client authentication OFF, Standard flow ON, redirect et logout URIs `http://localhost:4200/*`, web origin `http://localhost:4200`.

Les rôles `user` et `admin` sont ceux du client `prevision-service`.

## Les autres rubriques

Villes, Stations, Relevés, Alertes, dashboards et profil gardent leurs données de démonstration.
