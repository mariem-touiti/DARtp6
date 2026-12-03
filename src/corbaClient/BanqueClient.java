package corbaClient;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemote;
import corbaBanque.IBanqueRemoteHelper;

import javax.naming.Context;
import javax.naming.InitialContext;

public class BanqueClient {

    public static void main(String[] args) {
        try {
            // a. Récupérer les propriétés de l'annuaire JNDI (jndi.properties)
            Context ctx = new InitialContext();

            // b. Récupérer la référence de l'objet distant
            Object ref = ctx.lookup("BK");

            // c. Convertir la référence vers IBanqueRemote (narrow) : création du Stub
            IBanqueRemote stub = IBanqueRemoteHelper.narrow((org.omg.CORBA.Object) ref);
            System.out.println("Connecté au service bancaire CORBA.\n");

            // d. Appeler à distance chaque méthode du service bancaire

            // 1. Créer des comptes
            System.out.println("--- Création des comptes ---");
            stub.creerCompte(new Compte(1, 5000));
            stub.creerCompte(new Compte(2, 3000));
            stub.creerCompte(new Compte(3, 1200));
            System.out.println("Comptes 1, 2 et 3 créés.");

            // 2. Verser
            System.out.println("\n--- Versement ---");
            stub.verser(1000, 1);
            System.out.println("Versement de 1000 sur le compte 1.");

            // 3. Retirer
            System.out.println("\n--- Retrait ---");
            stub.retirer(500, 2);
            System.out.println("Retrait de 500 du compte 2.");

            // Retrait trop grand : refusé par le serveur, le solde ne change pas
            stub.retirer(10000, 3);
            System.out.println("Tentative de retrait de 10000 du compte 3 (solde insuffisant).");

            // 4. Consulter un compte
            System.out.println("\n--- Consultation d'un compte ---");
            afficher(stub.getCompte(1));
            afficher(stub.getCompte(2));
            afficher(stub.getCompte(99));   // compte inexistant

            // 5. Consulter la liste de tous les comptes
            System.out.println("\n--- Liste de tous les comptes ---");
            for (Compte c : stub.getComptes()) {
                afficher(c);
            }

            // 6. Conversion Euro -> Dinar
            System.out.println("\n--- Conversion ---");
            float montant = 100;
            System.out.println(montant + " EUR = " + stub.conversion(montant) + " DT");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void afficher(Compte c) {
        if (c.code == -1) {
            System.out.println("Compte introuvable.");
        } else {
            System.out.println("Compte [code = " + c.code + ", solde = " + c.solde + " DT]");
        }
    }
}