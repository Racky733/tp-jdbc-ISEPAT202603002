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

## 12. getString sans rs.next()

Le `ResultSet` est un curseur placé **avant** la première ligne, donc sur aucune ligne. Lire une colonne à ce moment-là provoque une exception :
`java.sql.SQLException: Illegal operation on empty result set` (ou `Before start of result set`, selon la version du pilote).
Il faut d'abord appeler `rs.next()` pour se placer sur la première ligne.

## 13. if (rs.next()) dans trouver

`numero` est la clé primaire, donc unique : la requête renvoie **au plus une ligne** (0 ou 1). Un seul `rs.next()` suffit pour savoir s'il y a une ligne : `true` si le compte existe, `false` sinon. Un `while` ferait une boucle qui ne tournerait jamais plus d'une fois.

## 14. SUM en SQL plutôt qu'en Java

- **Performance** : MySQL calcule la somme sur place et n'envoie qu'un seul nombre. Avec Java, il faudrait transférer toutes les lignes (des milliers ou millions de comptes) du serveur vers le programme, ce qui est lent et consomme de la mémoire.
- **Simplicité** : une ligne de SQL remplace une boucle et un accumulateur.
- **Fiabilité** : la base est optimisée pour ces calculs, et le résultat est cohérent même si les données changent pendant l'opération.

## 15. solde = solde + 50000 plutôt que lire, additionner, écrire

Parce que MySQL fait le calcul lui-même, en une seule requête. Si on lit le solde en Java puis qu'on le réécrit, un autre dépôt fait entre-temps serait écrasé et le solde serait faux. En plus, c'est plus simple : une requête au lieu de deux.

## 16. bonusParType sans WHERE

Le `UPDATE` aurait ajouté le bonus de 1 000 à **tous les comptes**, quel que soit leur type (MAR, STD et PRM).
On le remarque grâce à la valeur renvoyée : au lieu de `2` (les deux comptes PRM), la méthode renverrait `5`, le nombre total de lignes de la table. Les soldes affichés dans la liste seraient aussi faux (15000 deviendrait 16000, etc.).

## 17. DELETE, TRUNCATE et DROP

- `DELETE FROM compte` : supprime les lignes (toutes, ou celles choisies avec un `WHERE`). La table reste, avec sa structure.
- `TRUNCATE TABLE compte` : vide toute la table d'un coup (pas de `WHERE` possible). La structure reste, et elle est plus rapide que `DELETE`.
- `DROP TABLE compte` : supprime la table entière, données et structure. Il faut la recréer avec `CREATE TABLE`.

## 18. Requête prudente avant un DELETE

Un `SELECT` avec le même `WHERE`, pour voir quelles lignes seraient supprimées :
`SELECT * FROM compte WHERE solde = 0;`
Si la liste est celle attendue, on remplace `SELECT *` par `DELETE`. On peut aussi faire un `SELECT COUNT(*)` pour connaître leur nombre.

## 19. ville = Dakar et courriel = null

`ville` est déclarée `NOT NULL DEFAULT 'Dakar'` : une colonne `NOT NULL` ne peut pas rester vide, donc MySQL remplit les lignes existantes avec la valeur par défaut, `Dakar`.
`courriel` n'a ni `NOT NULL` ni valeur par défaut : MySQL n'a rien à y mettre, la valeur reste vide (`NULL`).

## 20. MODIFY COLUMN titulaire VARCHAR(5) NOT NULL

MySQL refuse avec une erreur du type : `Data too long for column 'titulaire'` (ou `Data truncated`).
Les noms existants (par exemple `Ibrahima Ndiaye`) dépassent 5 caractères. Sans cette erreur, MySQL couperait les noms et on perdrait des données. C'est une protection utile.
(Recopie ton vrai message d'erreur.)

## 21. Après la suppression de courriel

`lister()` fonctionne toujours car elle ne lit que `numero`, `titulaire`, `type` et `solde`. Elle n'a jamais utilisé `courriel`.
Si on supprimait `solde`, le code casserait : `rs.getLong("solde")` dans `selectionner` (donc `lister`, `trouver`, `listerParType`...) lancerait une exception `Column 'solde' not found`. `ajouter`, `deposer`, `soldeAuMoins` et `statistiquesParType` échoueraient aussi, car leurs requêtes utilisent `solde`.
