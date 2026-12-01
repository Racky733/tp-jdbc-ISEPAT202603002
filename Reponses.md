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

## 8. DROP TABLE IF EXISTS

On supprime la table avant de la recréer pour pouvoir relancer le programme autant de fois qu'on veut : on repart toujours d'une table propre. Le `IF EXISTS` évite une erreur quand la table n'existe pas encore (premier lancement).
Sans cette ligne, au deuxième lancement le `CREATE TABLE` échoue, car la table existe déjà :
`java.sql.SQLSyntaxErrorException: Table 'compte' already exists`

## 9. executeQuery et pas executeUpdate

`SHOW COLUMNS` est une requête qui **renvoie des lignes** (le nom et le type de chaque colonne). `executeQuery` renvoie un `ResultSet` qu'on peut parcourir avec `rs.next()`.
`executeUpdate` sert aux requêtes qui modifient la base (`CREATE`, `DROP`, `INSERT`...) et renvoie seulement un nombre de lignes touchées. Avec un `SHOW`, il lèverait une erreur et on n'obtiendrait pas les lignes.

## 10. Le doublon avant trouver

Le programme s'arrête avec une exception : MySQL refuse d'insérer le compte, car `numero` est la clé primaire et `771234567` existe déjà.

- Exception : `java.sql.SQLIntegrityConstraintViolationException`
- Message MySQL : `Duplicate entry '771234567' for key 'compte.PRIMARY'`

## 11. Titulaire Ndeye N'Diaye

Le programme lance une `SQLSyntaxErrorException` ( An exception occurred while executing the Java class. You have an error in your SQL syntax; check the manual that corresponds to your MySQL server version for the right syntax to use near 'Diaye', 'STD', 0)' ) et le compte n'est pas inséré.
Pourquoi : la requête est construite en collant les valeurs dans le texte, ce qui donne :
`... VALUES ('123456789', 'Ndeye N'Diaye', 'STD', 0)`
L'apostrophe de `N'Diaye` ferme trop tôt le texte `'Ndeye N'`, et MySQL ne comprend plus le reste. Ce défaut permet aussi l'injection SQL : une valeur mal intentionnée peut modifier la requête.
