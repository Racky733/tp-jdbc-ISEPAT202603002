package sn.isep.isepcash;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) throws Exception  {
        //System.out.println("Bonjour IsepCash!");
        ConnexionBD bd = ConnexionBD.depuisFichier("db.properties");
        try (Connection cx = bd.ouvrir()) {
            DatabaseMetaData meta = cx.getMetaData();
            System.out.println("Connecte a " + meta.getDatabaseProductName() + " " + 
            meta.getDatabaseProductVersion());
        }

        bd = ConnexionBD.depuisFichier("db.properties");
        GestionComptes gc = new GestionComptes(bd);
        gc.creerTable();
        for (String c : gc.colonnes()) {
            System.out.println(c);
        }
        System.out.println(gc.ajouter(new Compte("771234567", "Awa Diop", "STD", 200000)));
        System.out.println(gc.ajouter(new Compte("781112233", "Moussa Fall", "PRM", 300000)));
        System.out.println(gc.ajouter(new Compte("701234500", "Fatou Sarr", "MAR", 15000)));
        System.out.println(gc.ajouter(new Compte("761010101", "Ibrahima Ndiaye", "STD", 0)));
        System.out.println(gc.ajouter(new Compte("751112222", "Khady Ba", "PRM", 0)));
        System.out.println(gc.ajouter(new Compte("771234567", "Doublon", "STD", 0)));
        
        for (Compte c : gc.lister()) {
            System.out.println(c.getNumero() + " " + c.getTitulaire());
        }

        Compte c = gc.trouver("771234567");
        System.out.println(c.getTitulaire());          // Awa Diop
        System.out.println(gc.trouver("000000000"));   // null
        
        for (Compte x : gc.listerParType("STD")) {
            System.out.println(x.getNumero() + " " + x.getSolde());
        }
        System.out.println("---");

        for (Compte x : gc.soldeAuMoins(100000)) {
            System.out.println(x.getNumero() + " " + x.getSolde());
        }

        for (Map.Entry<String, long[]> e : gc.statistiquesParType().entrySet()) {
            System.out.println(e.getKey() + " : " + e.getValue()[0] + " comptes, total " + e.getValue()[1]);
        }

        System.out.println("Depot sur 761010101 : " + gc.deposer("761010101", 50000) + " ligne(s)");
        System.out.println("Depot sur 700000000 : " + gc.deposer("700000000", 50000) + " ligne(s)");
        System.out.println("Nouveau titulaire : " + gc.changerTitulaire("701234500", "Fatou Sarr Diallo") + " ligne(s)");
        System.out.println("Bonus PRM : " + gc.bonusParType("PRM", 1000) + " ligne(s)");

        for (Compte cp : gc.lister()) {
            System.out.println("[" + cp.getType() + "] " + cp.getNumero() + " "
            + cp.getTitulaire() + " " + cp.getSolde() + " FCFA");
        }

        System.out.println("Suppression 751112222 : " + gc.supprimer("751112222") + " ligne(s)");
        System.out.println("Suppression 751112222 : " + gc.supprimer("751112222") + " ligne(s)");
        gc.deposer("701234500", -15000);
        System.out.println("Soldes nuls supprimes : " + gc.supprimerSoldesNuls());

        for (Compte cs : gc.lister()) {
        System.out.println("[" + cs.getType() + "] " + cs.getNumero() + " "
            + cs.getTitulaire() + " " + cs.getSolde() + " FCFA");
        }

        gc.ajouterColonne("email VARCHAR(100)");
        gc.ajouterColonne("ville VARCHAR(40) NOT NULL DEFAULT 'Dakar'");
        gc.modifierColonne("titulaire VARCHAR(120) NOT NULL");
        gc.renommerColonne("email", "courriel");

        for (String clc : gc.colonnes()) {
            System.out.println(clc);
        }

        try (Connection cx = bd.ouvrir();
        Statement st = cx.createStatement()) {
        st.executeUpdate("UPDATE compte SET courriel = 'awa.diop@isep.sn', ville = 'Thies' "
                   + "WHERE numero = '771234567'");
        try (ResultSet rs = st.executeQuery(
            "SELECT numero, titulaire, ville, courriel FROM compte ORDER BY numero")) {
        while (rs.next()) {
            System.out.println(rs.getString("numero") + " " + rs.getString("titulaire")
                    + " " + rs.getString("ville") + " " + rs.getString("courriel"));
                }
            }
        }

        gc.supprimerColonne("courriel");
        System.out.println("Apres DROP COLUMN :");
        for (String cc : gc.colonnes()) {
            System.out.println(cc);
        }
        for (Compte cl : gc.lister()) {
            System.out.println("[" + cl.getType() + "] " + cl.getNumero() + " "
            + cl.getTitulaire() + " " + cl.getSolde() + " FCFA");
        }

        gc.ajouterColonne("date_creation DATE NOT NULL DEFAULT (CURRENT_DATE)");
        for (Compte d : gc.listerCreesAujourdhui()) {
            System.out.println(d.getNumero() + " " + d.getTitulaire());
        }

        gc.afficher("SELECT * FROM compte");
        gc.afficher("SELECT type, COUNT(*) AS nombre FROM compte GROUP BY type");

        gc.creerTableClient();
        gc.ajouterClient("Awa Diop", "771234567");
        gc.ajouterClient("Moussa Fall", "781112233");
        gc.afficher("SELECT * FROM client");

        gc.ajouterCleEtrangere();

        System.out.println(gc.associerClient("771234567", 1) + " ligne(s)");

        try {
            gc.associerClient("781112233", 999);
        } catch (SQLException e) {
            System.out.println("Refuse par MySQL : " + e.getMessage());
        }

        gc.afficher("SELECT numero, titulaire, id_client FROM compte ORDER BY numero");
    }

}
