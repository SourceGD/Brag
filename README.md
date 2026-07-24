# Brag

Brag est un petit réseau social sur les voyages en Europe, pensé pour donner envie de voyager sans prendre l'avion. L'idée de départ, c'est un passeport avec un tampon par pays, qu'on débloque en partageant ses souvenirs de voyage.

C'est un projet perso que j'utilise surtout pour apprendre à construire une application complète : une vraie base de données, une API, un front, et de l'authentification.

## L'idée

Quand tu ouvres l'appli, tu tombes sur ton passeport : la grille des 44 pays d'Europe. Au début tout est grisé. Dès que tu postes un souvenir dans un pays, son badge se débloque.

Chaque pays a son propre fil où tout le monde partage ses voyages. Un souvenir précise le moyen de transport utilisé, et les transports bas-carbone (train, bus, vélo...) sont mis en avant avec un label "voyage vert".

Chaque personne a son compte et son propre passeport. On peut aussi aller voir le profil des autres voyageurs pour découvrir leur collection de tampons.

## Stack

Back-end en Java avec Spring Boot, les données sont stockées dans PostgreSQL. La connexion se fait avec des mots de passe chiffrés (BCrypt) et des tokens JWT.

Front-end en Angular (TypeScript).

- Back : Java 21, Spring Boot, Spring Data JPA, PostgreSQL
- Front : Angular, TypeScript

## Lancer le projet en local

Il faut avoir installé un JDK 21, Node.js et PostgreSQL.

### La base de données

Crée une base vide nommée `brag` dans PostgreSQL. Par défaut l'appli se connecte avec l'utilisateur `postgres` et le mot de passe `postgres` sur le port 5432. Si ta config est différente, tu peux passer par les variables d'environnement `DB_USERNAME` et `DB_PASSWORD`.

### Le back-end

Depuis le dossier `backend` :

```
./mvnw spring-boot:run
```

Sur Windows :

```
mvnw.cmd spring-boot:run
```

Il tourne sur http://localhost:8080. Au premier démarrage, les 44 pays sont insérés tout seuls.

### Le front-end

Depuis le dossier `frontend` :

```
npm install
npx ng serve
```

Puis ouvre http://localhost:4200. Il faut que le back et le front tournent en même temps.

## En cours

C'est un projet en cours, il reste des choses que j'aimerais ajouter : des photos dans les souvenirs, de vrais drapeaux à la place des emojis, et une mise en ligne pour que d'autres puissent l'essayer.
