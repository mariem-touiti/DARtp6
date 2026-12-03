package corbaServer;

import org.omg.CORBA.ORB;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;
import service.BanqueImpl;

import javax.naming.Context;
import javax.naming.InitialContext;

public class BanqueServer {

    public static void main(String[] args) {
        try {
            // a. Initialiser l'ORB
            ORB orb = ORB.init(args, null);

            // b. Initialiser le POA : récupérer le RootPOA et activer le POAManager
            POA rootPOA = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootPOA.the_POAManager().activate();

            // c. Configurer l'annuaire JNDI (lit le fichier jndi.properties)
            Context ctx = new InitialContext();

            // d. Créer le servant
            BanqueImpl banque = new BanqueImpl();

            // e. Enregistrer sa référence dans l'annuaire
            ctx.rebind("BK", rootPOA.servant_to_reference(banque));
            System.out.println("Servant BanqueImpl enregistré dans l'annuaire sous le nom : BK");

            // f. Mettre l'ORB en attente des requêtes des clients
            System.out.println("Serveur CORBA prêt, en attente des clients...");
            orb.run();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}