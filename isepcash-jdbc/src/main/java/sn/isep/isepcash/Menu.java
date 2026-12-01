package sn.isep.isepcash;

import java.util.Scanner;

public class Menu {
    public static void main(String[] args) throws Exception {
        ConnexionBD bd = ConnexionBD.depuisFichier("db.properties");
        GestionComptes gc = new GestionComptes(bd);
        Scanner sc = new Scanner(System.in);
        boolean continuer = true;

        while (continuer) {
            System.out.println("\n1. Lister");
            System.out.println("2. Rechercher");
            System.out.println("3. Ajouter");
            System.out.println("4. Deposer");
            System.out.println("5. Supprimer");
            System.out.println("0. Quitter");
            System.out.print("Choix : ");
            String choix = sc.nextLine();

            switch (choix) {
                case "1" -> {
                    for (Compte c : gc.lister()) {
                        System.out.println("[" + c.getType() + "] " + c.getNumero() + " "
                                + c.getTitulaire() + " " + c.getSolde() + " FCFA");
                    }
                }
                case "2" -> {
                    System.out.print("Numero : ");
                    String numero = sc.nextLine();
                    Compte c = gc.trouver(numero);
                    if (c == null) {
                        System.out.println("Introuvable");
                    } else {
                        System.out.println(c.getTitulaire() + " " + c.getSolde() + " FCFA");
                    }
                }
                case "3" -> {
                    System.out.print("Numero : ");
                    String numero = sc.nextLine();
                    System.out.print("Titulaire : ");
                    String titulaire = sc.nextLine();
                    System.out.print("Type (STD/PRM/MAR) : ");
                    String type = sc.nextLine();
                    System.out.print("Solde : ");
                    long solde = Long.parseLong(sc.nextLine());

                    boolean ok = gc.ajouter(new Compte(numero, titulaire, type, solde));
                    if (ok) {
                        System.out.println("Compte ajoute");
                    } else {
                        System.out.println("Numero deja utilise");
                    }
                }
                case "4" -> {
                    System.out.print("Numero : ");
                    String numero = sc.nextLine();
                    System.out.print("Montant : ");
                    long montant = Long.parseLong(sc.nextLine());

                    int n = gc.deposer(numero, montant);
                    if (n == 1) {
                        System.out.println("Depot effectue");
                    } else {
                        System.out.println("Compte introuvable");
                    }
                }

                case "5" -> {
                    System.out.print("Numero : ");
                    String numero = sc.nextLine();

                    int n = gc.supprimer(numero);
                    if (n == 1) {
                    System.out.println("Compte supprime");
                    } else {
                    System.out.println("Compte introuvable");
                    }
                }
                case "0" -> continuer = false;
                default -> System.out.println("Choix invalide");
            }
        }
        sc.close();
    }
}
