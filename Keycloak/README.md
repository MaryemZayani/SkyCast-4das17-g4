# Connexion SkyCast

## Installation

Sous Windows, copier le dossier entier **Keycloak/themes/skycast** dans
**C:/Users/ASUS/Downloads/keycloak/keycloak-26.8.2/themes/**.
Vérifier que themes/skycast/login/theme.properties existe puis redémarrer Keycloak.

Avec Docker, lancer `docker compose up -d keycloak` à la racine du dépôt pour appliquer le montage en lecture seule.

## Activation

1. Ouvrir [la console](http://localhost:8180/admin/) et sélectionner le realm **SkyCast**.
2. Dans **Realm settings > Themes**, choisir **skycast** comme **Login theme** et enregistrer.
3. Dans **Realm settings > Localization**, activer l’internationalisation, ajouter **Français (fr)** aux langues prises en charge et le choisir par défaut. Enregistrer. Pour imposer le français, le garder comme seule langue.
4. Dans **Clients > skycast-front > Settings**, vérifier que les URI de redirection autorisées couvrent `http://localhost:4200/*` et que les URI après déconnexion autorisent `http://localhost:4200/` et `http://localhost:4200/admin/dashboard`. Vérifier l’origine Web `http://localhost:4200`.
5. En navigation privée, ouvrir /admin/dashboard sur le front. Vérifier la langue, le bouton du mot de passe et les erreurs. Avec un compte simple, tester **Changer de compte**, puis se connecter avec un administrateur.
