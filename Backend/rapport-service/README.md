# rapport-service

Service commun **Rapports et statistiques** de SkyCast (Django, port **8087**).

Il lit les cinq services métier par leurs API REST, avec le token de l'utilisateur, puis calcule les statistiques et crée des rapports PDF et Excel. Il n'accède jamais à leurs bases.

```
Angular -> Gateway 8080 -> rapport-service 8087 -> Villes, Stations, Relevés, Prévisions, Alertes
                                 |-> sa base : les rapports enregistrés
                                 |-> RabbitMQ : annonce chaque nouveau rapport
```

## Lancer sur le PC (cmd)

```
python -m venv .venv
.venv\Scripts\activate.bat
python -m pip install -r requirements.txt
python manage.py migrate
python manage.py runserver 8087
```

- État : http://localhost:8087/actuator/health
- Swagger : http://localhost:8087/swagger-ui.html
- Tests des calculs : `python manage.py test`

Sans réglage, la base est un fichier SQLite. Pour PostgreSQL, copier `.env.example` sous le nom `.env` et remplir la partie PostgreSQL.

## API

Toutes demandent un token Keycloak avec le rôle `user` ou `admin` (rôle du realm, ou du client `rapport-service`).

| Méthode | Chemin | Résultat |
|---|---|---|
| GET | `/api/statistiques/tableau-de-bord` | Les quatre analyses en un appel |
| GET | `/api/statistiques/temperatures` | Minimum, maximum et moyenne, par jour, ville et station |
| GET | `/api/statistiques/precision` | Écart entre prévisions et relevés |
| GET | `/api/statistiques/alertes` | Par type, niveau, ville et mois |
| GET | `/api/statistiques/stations` | Activité de chaque station |
| GET | `/api/statistiques/graphiques/{nom}` | Image PNG : `temperatures`, `precision`, `alertes`, `stations` |
| GET, POST | `/api/rapports` | Lister, créer |
| GET, DELETE | `/api/rapports/{id}` | Consulter, supprimer |
| GET | `/api/rapports/{id}/pdf` et `/excel` | Télécharger |

Filtres des statistiques : `villeId`, `stationId`, `debut`, `fin` (dates `AAAA-MM-JJ`). Par défaut : les 30 derniers jours. Au maximum : un an.

Un user voit ses propres rapports, l'admin les voit tous.

## API lues dans les autres services

| Service | Appel | Rôle demandé |
|---|---|---|
| Villes 8082 | `GET /api/villes` | aucun |
| Stations 8083 | `GET /api/stations` | `station-service` : user ou admin |
| Relevés 8084 | `GET /releves` ou `/releves/station/{id}` | realm ou `releve-service` : user ou admin |
| Prévisions 8085 | `GET /api/previsions` | `prevision-service` : user ou admin |
| Alertes 8086 | `GET /api/alertes` | realm : admin. Un user reçoit `/api/alertes/actives` |

Si un service est arrêté ou refuse l'accès, les autres statistiques restent disponibles et le champ `avertissements` explique ce qui manque.

## Comment la précision est calculée

Pour chaque prévision, on cherche les relevés du même jour dans la même ville. L'écart est la distance entre la moyenne de ces relevés et le milieu de l'intervalle prévu : c'est la règle de `prevision-service`. Le biais garde le signe (positif : il a fait plus chaud que prévu).

## Organisation du code

| Dossier | Rôle |
|---|---|
| `clients/` | Eureka, appels REST, RabbitMQ |
| `analyses/` | Calculs avec pandas et NumPy, sans dépendance à Django |
| `exports/` | Graphiques Matplotlib, PDF ReportLab, Excel OpenPyXL |
| `authentification.py` | Vérification des tokens Keycloak |
| `views.py` | API REST |
