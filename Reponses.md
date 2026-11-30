# Réponses

## 1. groupId, artifactId et version

Ce sont les coordonnées Maven d'un projet :

- `groupId` : l'organisation ou le groupe
- `artifactId` : le nom du projet
- `version` : la version du projet
  Les trois ensemble identifient un artefact de façon unique.

## 2. Emplacement du jar

Dans le dépôt local Maven :
`C:\Users\hp\.m2\repository\com\mysql\mysql-connector-j\9.1.0\mysql-connector-j-9.1.0.jar`

## 3. Dépendance qui apparaît sans être écrite

`protobuf-java` (`com.google.protobuf`). C'est une dépendance transitive : le pilote MySQL en a besoin pour fonctionner, donc Maven la télécharge automatiquement.

## 4. Dossier target

Il contient les fichiers compilés (`target/classes/...class`). Il ne faut pas le pousser sur GitHub : il est généré automatiquement, on peut le recréer avec `mvn compile`, et il alourdit le dépôt.

Fichier `.gitignore` :
target/
