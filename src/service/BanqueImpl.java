package service;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemotePOA;

import java.util.LinkedHashMap;
import java.util.Map;

// Servant : implémentation concrète des méthodes de IBanqueRemoteOperations
public class BanqueImpl extends IBanqueRemotePOA {

    // Taux de change : 1 euro = 3.4 dinars (valeur fixe pour le TP)
    private static final double TAUX = 3.4;

    // Tous les comptes gérés par le serveur (code -> compte)
    private Map<Integer, Compte> comptes = new LinkedHashMap<>();

    @Override
    public synchronized void creerCompte(Compte cpte) {
        if (comptes.containsKey(cpte.code)) {
            System.out.println("Création refusée : le compte " + cpte.code + " existe déjà");
            return;
        }
        comptes.put(cpte.code, new Compte(cpte.code, cpte.solde));
        System.out.println("Compte créé : code = " + cpte.code + ", solde = " + cpte.solde);
    }

    @Override
    public synchronized void verser(float mt, int code) {
        Compte c = comptes.get(code);
        if (c == null) {
            System.out.println("Versement refusé : le compte " + code + " n'existe pas");
            return;
        }
        c.solde += mt;
        System.out.println("Versement de " + mt + " sur le compte " + code
                + " -> nouveau solde = " + c.solde);
    }

    @Override
    public synchronized void retirer(float mt, int code) {
        Compte c = comptes.get(code);
        if (c == null) {
            System.out.println("Retrait refusé : le compte " + code + " n'existe pas");
            return;
        }
        if (mt > c.solde) {
            System.out.println("Retrait refusé : solde insuffisant sur le compte " + code
                    + " (solde = " + c.solde + ", retrait demandé = " + mt + ")");
            return;
        }
        c.solde -= mt;
        System.out.println("Retrait de " + mt + " du compte " + code
                + " -> nouveau solde = " + c.solde);
    }

    @Override
    public synchronized Compte getCompte(int code) {
        System.out.println("Consultation du compte " + code);
        Compte c = comptes.get(code);
        if (c == null) {
            // Compte inexistant : on renvoie un compte avec le code -1
            return new Compte(-1, 0);
        }
        return new Compte(c.code, c.solde);
    }

    @Override
    public synchronized Compte[] getComptes() {
        System.out.println("Consultation de la liste des comptes (" + comptes.size() + " comptes)");
        Compte[] tab = new Compte[comptes.size()];
        int i = 0;
        for (Compte c : comptes.values()) {
            tab[i++] = new Compte(c.code, c.solde);
        }
        return tab;
    }

    @Override
    public double conversion(float mt) {
        double resultat = mt * TAUX;
        System.out.println("Conversion : " + mt + " EUR -> " + resultat + " DT");
        return resultat;
    }
}