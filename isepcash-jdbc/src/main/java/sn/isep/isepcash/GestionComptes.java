package sn.isep.isepcash;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.sql.ResultSetMetaData;

public class GestionComptes {
    private ConnexionBD bd;

    public GestionComptes(ConnexionBD bd){
        this.bd = bd;
    }

    private int executer(String sql) throws SQLException {
        try (Connection cx = bd.ouvrir();
             Statement st = cx.createStatement()) {
            return st.executeUpdate(sql);
        }
    }

    public void creerTable() throws SQLException {
        executer("DROP TABLE IF EXISTS compte");
        executer("""
                CREATE TABLE compte (
                    numero    VARCHAR(9)  PRIMARY KEY,
                    titulaire VARCHAR(80) NOT NULL,
                    type      CHAR(3)     NOT NULL,
                    solde     BIGINT      NOT NULL DEFAULT 0
                )
                """);
    }

    public List<String> colonnes() throws SQLException{
        List<String> resultat = new ArrayList<>();
        try (Connection cx = bd.ouvrir();
             Statement st = cx.createStatement();
             ResultSet rs = st.executeQuery("SHOW COLUMNS FROM compte")) {
            while (rs.next()) {
                resultat.add(rs.getString("Field") + " " + rs.getString("Type"));
            }
        }
        return resultat;
    }

    public boolean ajouter(Compte c) throws SQLException {
    if (trouver(c.getNumero()) != null) {
        return false;
    }
    String sql = "INSERT INTO compte (numero, titulaire, type, solde) VALUES ('"
            + c.getNumero() + "', '" + c.getTitulaire() + "', '" + c.getType()
            + "', " + c.getSolde() + ")";
    return executer(sql) == 1;
}

    private List<Compte> selectionner(String sql) throws SQLException {
    List<Compte> liste = new ArrayList<>();
    try (Connection cx = bd.ouvrir();
         Statement st = cx.createStatement();
         ResultSet rs = st.executeQuery(sql)) {
        while (rs.next()) {
            Compte c = new Compte(
                rs.getString("numero"),
                rs.getString("titulaire"),
                rs.getString("type"),
                rs.getLong("solde"));
            liste.add(c);
        }
    }
    return liste;
}

public List<Compte> lister() throws SQLException {
    return selectionner("SELECT * FROM compte ORDER BY numero");
}

public Compte trouver(String numero) throws SQLException {
    List<Compte> resultat = selectionner(
        "SELECT * FROM compte WHERE numero = '" + numero + "'");
    if (resultat.isEmpty()) {
        return null;
    }
    return resultat.get(0);

    
}

public List<Compte> listerParType(String type) throws SQLException {
    return selectionner(
        "SELECT * FROM compte WHERE type = '" + type + "' ORDER BY solde DESC");
}

public List<Compte> soldeAuMoins(long seuil) throws SQLException {
    return selectionner(
        "SELECT * FROM compte WHERE solde >= " + seuil + " ORDER BY numero");
}

public Map<String, long[]> statistiquesParType() throws SQLException {
    Map<String, long[]> stats = new LinkedHashMap<>();
    String sql = "SELECT type, COUNT(*) AS nombre, SUM(solde) AS total "
               + "FROM compte GROUP BY type ORDER BY type";
    try (Connection cx = bd.ouvrir();
         Statement st = cx.createStatement();
         ResultSet rs = st.executeQuery(sql)) {
        while (rs.next()) {
            stats.put(rs.getString("type"),
                      new long[] { rs.getLong("nombre"), rs.getLong("total") });
        }
    }
    return stats;
}

public int deposer(String numero, long montant) throws SQLException {
    return executer("UPDATE compte SET solde = solde + " + montant
                  + " WHERE numero = '" + numero + "'");
}

public int changerTitulaire(String numero, String titulaire) throws SQLException {
    return executer("UPDATE compte SET titulaire = '" + titulaire
                  + "' WHERE numero = '" + numero + "'");
}

public int bonusParType(String type, long bonus) throws SQLException {
    return executer("UPDATE compte SET solde = solde + " + bonus
                  + " WHERE type = '" + type + "'");
}

public int  supprimer(String numero) throws SQLException {
    return executer("DELETE FROM compte WHERE numero = '" + numero + "'");
}

public int supprimerSoldesNuls() throws SQLException{
    return executer("DELETE FROM compte WHERE solde = 0");
}

public void ajouterColonne(String definition) throws SQLException {
    executer("ALTER TABLE compte ADD COLUMN " + definition);
}

public void modifierColonne(String definition) throws SQLException {
    executer("ALTER TABLE compte MODIFY COLUMN " + definition);
}

public void renommerColonne(String ancien, String nouveau) throws SQLException {
    executer("ALTER TABLE compte RENAME COLUMN " + ancien + " TO " + nouveau);
}

public void supprimerColonne(String nom) throws SQLException {
    executer("ALTER TABLE compte DROP COLUMN " + nom);
}

public List<Compte> listerCreesAujourdhui() throws SQLException {
    return selectionner(
        "SELECT * FROM compte WHERE date_creation = CURRENT_DATE ORDER BY numero");
}

public void afficher(String sql) throws SQLException {
    try (Connection cx = bd.ouvrir();
         Statement st = cx.createStatement();
         ResultSet rs = st.executeQuery(sql)) {

        ResultSetMetaData md = rs.getMetaData();
        int n = md.getColumnCount();

        for (int i = 1; i <= n; i++) {
            System.out.print(md.getColumnName(i) + " | ");
        }
        System.out.println();

        while (rs.next()) {
            for (int i = 1; i <= n; i++) {
                System.out.print(rs.getString(i) + " | ");
            }
            System.out.println();
        }
    }
}

public void creerTableClient() throws SQLException {
    executer("DROP TABLE IF EXISTS client");
    executer("""
            CREATE TABLE client (
                id        INT PRIMARY KEY AUTO_INCREMENT,
                nom       VARCHAR(80) NOT NULL,
                telephone VARCHAR(20)
            )
            """);
}

public int ajouterClient(String nom, String telephone) throws SQLException {
    return executer("INSERT INTO client (nom, telephone) VALUES ('"
            + nom + "', '" + telephone + "')");
}

public void ajouterCleEtrangere() throws SQLException {
    ajouterColonne("id_client INT");
    executer("ALTER TABLE compte ADD CONSTRAINT fk_compte_client "
           + "FOREIGN KEY (id_client) REFERENCES client(id)");
}

public int associerClient(String numero, int idClient) throws SQLException {
    return executer("UPDATE compte SET id_client = " + idClient
                  + " WHERE numero = '" + numero + "'");
}

}
