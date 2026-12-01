package sn.isep.isepcash;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.Map;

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
    }

    
   
}
