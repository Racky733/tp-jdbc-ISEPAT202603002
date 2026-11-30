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

## 5. MySQL arrêté ou mauvais mot de passe
- Mauvais mot de passe :
  `java.sql.SQLException: Access denied for user 'isep'@'localhost' (using password: YES)`
- MySQL arrêté :
  `com.mysql.cj.jdbc.exceptions.CommunicationsException: Communications link failure`
  (cause : `Connection refused`)

## 6. Sans la dépendance mysql-connector-j
Erreur :
`java.sql.SQLException: No suitable driver found for jdbc:mysql://localhost:3306/isepcash...`
Le code compile (il utilise seulement `java.sql`), mais à l'exécution `DriverManager` ne trouve aucun pilote capable de gérer une URL `jdbc:mysql:`, car le jar n'est plus dans le classpath.

## 7. Mot de passe sur GitHub
Un dépôt peut devenir public ou être partagé, et des robots scannent GitHub pour voler les identifiants. Même supprimé, le mot de passe reste dans l'historique Git. Les gens réutilisent aussi leurs mots de passe ailleurs. On garde `db.properties` hors du dépôt (`.gitignore`) et on pousse seulement un modèle `db.properties.example` sans vrai mot de passe.