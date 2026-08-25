# API de gestion du tournoi national FECAFOOT

Backend Spring Boot (JDK 17) developpe pour MbemNova. Gere les stades, les
equipes et la programmation des matchs, avec verification automatique des
conflits de calendrier, et acces reserve au staff via une connexion Google.

## Stack technique

- Java 17 / Spring Boot 3.3
- Spring Data JPA + PostgreSQL
- Spring Security + OAuth2 Client (connexion Google)
- Bean Validation
- Lombok
- springdoc-openapi (Swagger)

## Structure du projet

```
src/main/java/com/mbemnova/fecafoot/
├── entity/        Stade, Equipe, Match, StatutMatch
├── dto/           DTO d'entree et de sortie (jamais les entites exposees directement)
├── repository/     Interfaces JPA + requetes de detection de conflit
├── service/        Toute la logique metier (regles de non-conflit, statistiques...)
├── controller/      Endpoints REST
├── config/          Securite OAuth2, CORS, auditing JPA, Swagger
└── exception/       Gestion centralisee des erreurs
```

## Lancer le projet en local

1. Avoir un JDK 17 et Maven installes.
2. Definir les variables d'environnement suivantes sur ta machine (ou dans la
   configuration d'execution de ton IDE) :

| Variable | Exemple |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://<hote-render>:5432/<nom-base>` |
| `DATABASE_USERNAME` | fourni par Render |
| `DATABASE_PASSWORD` | fourni par Render |
| `GOOGLE_CLIENT_ID` | fourni par Google Cloud Console |
| `GOOGLE_CLIENT_SECRET` | fourni par Google Cloud Console |
| `FRONTEND_URL` | `http://localhost:4200` (adresse de ton Angular) |

3. Ce projet ne contient pas encore le "Maven Wrapper" (`mvnw`), car il doit
   etre genere avec une connexion internet. Avant ton premier `git push`,
   lance une fois, a la racine du projet :
   ```
   mvn -N wrapper:wrapper
   ```
   Cela ajoute les fichiers `mvnw`, `mvnw.cmd` et `.mvn/`, necessaires pour
   que Render puisse compiler le projet avec `./mvnw`. Pense a les ajouter
   au commit (`git add mvnw mvnw.cmd .mvn`).
4. Lance l'application :
   ```
   mvn spring-boot:run
   ```
   (ou `./mvnw spring-boot:run` une fois le wrapper genere)
5. La documentation interactive est disponible sur :
   `http://localhost:8080/swagger-ui.html`

---

## 1. Pousser le projet sur GitHub

Depuis la racine du projet (`tournoi-fecafoot-backend/`) :

```bash
git init
git add .
git commit -m "Premiere version de l'API tournoi FECAFOOT"
```

Cree ensuite un depot vide sur GitHub (bouton **New repository**, sans README
ni .gitignore pour eviter les conflits), puis relie-le et pousse :

```bash
git branch -M main
git remote add origin https://github.com/<ton-utilisateur>/<nom-du-depot>.git
git push -u origin main
```

Le fichier `.gitignore` fourni exclut deja `target/`, les fichiers d'IDE et
tout fichier `.env` : tu ne risques donc pas de pousser accidentellement un
mot de passe ou une cle secrete.

---

## 2. Creer les identifiants Google OAuth2

1. Va sur https://console.cloud.google.com/ et cree un projet (ou reutilise
   celui du cours).
2. Menu **API et services > Ecran de consentement OAuth** : configure-le en
   mode "Externe", ajoute ton adresse email comme utilisateur de test.
3. Menu **API et services > Identifiants > Creer des identifiants > ID client
   OAuth** :
   - Type d'application : **Application Web**
   - Origines JavaScript autorisees : l'URL de ton frontend Angular
     (ex. `http://localhost:4200` en local, puis l'URL Render/Netlify une fois
     deployee)
   - URI de redirection autorisee :
     - En local : `http://localhost:8080/login/oauth2/code/google`
     - En production : `https://<ton-backend>.onrender.com/login/oauth2/code/google`
4. Recupere le **Client ID** et le **Client Secret** generes.

---

## 3. Deployer sur Render

### a. Creer la base de donnees PostgreSQL

1. Sur https://dashboard.render.com/, clique **New > PostgreSQL**.
2. Choisis un nom, attends que le statut passe a "Available".
3. Note les informations de connexion internes (Render te donne directement
   une "Internal Database URL" et une "External Database URL", ainsi que
   l'utilisateur et le mot de passe).

### b. Creer le service web pour le backend

1. Clique **New > Web Service**, connecte ton depot GitHub.
2. Render detecte le `pom.xml` : choisis l'environnement **Java**.
3. Renseigne :
   - **Build command** : `./mvnw clean install -DskipTests`
   - **Start command** : `java -jar target/tournoi-fecafoot-api-1.0.0.jar`
4. Dans l'onglet **Environment** du service, ajoute les variables suivantes :

| Variable | Valeur |
|---|---|
| `DATABASE_URL` | l'URL JDBC PostgreSQL fournie par Render (au format `jdbc:postgresql://...`) |
| `DATABASE_USERNAME` | fourni par Render |
| `DATABASE_PASSWORD` | fourni par Render |
| `GOOGLE_CLIENT_ID` | recupere a l'etape 2 |
| `GOOGLE_CLIENT_SECRET` | recupere a l'etape 2 |
| `FRONTEND_URL` | l'URL de ton frontend Angular deploye |

> Attention : Render fournit generalement une URL au format
> `postgres://utilisateur:motdepasse@hote:5432/base`. Spring Boot a besoin du
> format JDBC : `jdbc:postgresql://hote:5432/base` (utilisateur et mot de
> passe passes separement dans `DATABASE_USERNAME` / `DATABASE_PASSWORD`).

5. Lance le deploiement. Une fois termine, Render te donne une URL publique
   du type `https://tournoi-fecafoot-api.onrender.com`.
6. Retourne dans la console Google Cloud pour ajouter cette URL comme URI de
   redirection autorisee (voir etape 2), avec le suffixe
   `/login/oauth2/code/google`.

---

## 4. Tester avec Postman

1. Importe l'URL publique de ton backend Render comme variable
   d'environnement Postman (ex. `{{base_url}}`).
2. Comme l'authentification passe par une redirection navigateur (Google),
   connecte-toi d'abord une fois via un navigateur sur
   `{{base_url}}/oauth2/authorization/google`, puis recupere le cookie de
   session (`JSESSIONID`) genere et ajoute-le aux requetes Postman (onglet
   **Cookies** de Postman, ou active "Automatically follow redirects" et
   "Send cookies").
3. Teste ensuite chaque endpoint decrit dans la checklist du cahier des
   charges (creation de match valide, equipe contre elle-meme, conflit de
   stade, conflit d'equipe, annulation, statistiques...).

---

## Points de vigilance deja geres dans le code

- Les trois regles metier du match (equipe contre elle-meme, conflit de
  stade, conflit d'equipe) sont verifiees **dans `MatchService`**, donc pour
  tout appel a l'API, meme direct depuis Postman.
- Aucune entite n'est jamais renvoyee directement par un controleur : seuls
  les DTO transitent.
- Toutes les routes `/api/**` exigent une session Google valide, sauf celles
  necessaires au processus de connexion lui-meme.
- Les dates de creation et de derniere modification sont remplies
  automatiquement par l'auditing JPA (`@CreatedDate` / `@LastModifiedDate`).
