# TP Java JDBC avec Maven : IsepCash

Application Java console qui gère des comptes bancaires dans une base MySQL, avec JDBC et Maven.

**Auteure :** Rokhaya Diouf (ISEP Diamniadio)

## Prérequis

- JDK 21 ou plus récent
- Maven
- MySQL (serveur démarré)
- VS Code avec l'Extension Pack for Java

## Configuration de la base

1. Créer la base et l'utilisateur dans le client `mysql` :

```sql
CREATE DATABASE isepcash;
CREATE USER 'isep'@'localhost' IDENTIFIED BY 'votre_mot_de_passe';
GRANT ALL PRIVILEGES ON isepcash.* TO 'isep'@'localhost';
```

2. Créer le fichier `isepcash-jdbc/src/main/resources/db.properties` (il n'est pas versionné, car il contient le mot de passe) :

```properties
db.url=jdbc:mysql://localhost:3306/isepcash?allowPublicKeyRetrieval=true&useSSL=false
db.user=isep
db.password=votre_mot_de_passe
```

## Lancer le projet

Depuis le dossier `isepcash-jdbc` :

```powershell
# Programme de démonstration (parties 3 à 8 et bonus)
mvn compile exec:java

# Menu console interactif
mvn compile exec:java "-Dexec.mainClass=sn.isep.isepcash.Menu"
```

## Structure

```
tp-jdbc-ISEPAT202603002/
├── isepcash-jdbc/
│   ├── pom.xml
│   └── src/main/
│       ├── java/sn/isep/isepcash/
│       │   ├── ConnexionBD.java      # lit db.properties et ouvre la connexion
│       │   ├── Compte.java           # un compte (numéro, titulaire, type, solde)
│       │   ├── GestionComptes.java   # toutes les requêtes SQL
│       │   ├── Main.java             # démonstration
│       │   └── Menu.java             # menu console (Scanner)
│       └── resources/db.properties   # non versionné
└── REPONSES.md                       # réponses aux questions du TP
```

## Fonctionnalités de `GestionComptes`

| Partie | Méthodes |
|---|---|
| 3. CREATE | `creerTable`, `colonnes` |
| 4. INSERT | `ajouter` |
| 5. SELECT | `lister`, `trouver`, `listerParType`, `soldeAuMoins`, `statistiquesParType` |
| 6. UPDATE | `deposer`, `changerTitulaire`, `bonusParType` |
| 7. DELETE | `supprimer`, `supprimerSoldesNuls` |
| 8. ALTER TABLE | `ajouterColonne`, `modifierColonne`, `renommerColonne`, `supprimerColonne` |

## Bonus réalisés

1. **Menu console** : `Menu.java` (lister, rechercher, ajouter, déposer, supprimer, quitter)
2. **Affichage générique** : `afficher(String sql)` avec `ResultSetMetaData`
3. **Date de création** : colonne `date_creation` et `listerCreesAujourdhui`
4. **Seconde table** : table `client` et clé étrangère `id_client` dans `compte`

## Notes

- Chaque connexion, `Statement` et `ResultSet` est ouvert dans un `try-with-resources` pour être fermé automatiquement.
- Les requêtes sont construites par concaténation, comme demandé dans ce TP. Cette méthode est vulnérable à l'injection SQL et casse avec une apostrophe dans une valeur (ex : `N'Diaye`). Elle sera remplacée par des requêtes préparées (`PreparedStatement`) au TP suivant.
- Le dossier `target/` et le fichier `db.properties` sont exclus du dépôt avec `.gitignore`.
