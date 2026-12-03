# TP6 – Service Banque en CORBA



## Objectif

Implémenter une application distribuée Client/Serveur en Java avec le middleware **CORBA** (Common Object Request Broker Architecture) pour gérer des comptes bancaires.

Chaque compte est défini par un **code** et un **solde**. Le serveur permet de :
- créer un compte avec une somme initiale ;
- verser une somme sur un compte ;
- retirer une somme d'un compte ;
- consulter un compte ;
- consulter la liste de tous les comptes ;
- convertir un montant d'euros (€) en dinars tunisiens (DT).

## Environnement

- **JDK 8** (obligatoire : `idlj`, `tnameserv` et les classes `org.omg` n'existent plus à partir de Java 11)
- IntelliJ IDEA
- Git

## Structure

```
votreNomPrenom_LSI3_DevAppReparties
 ├── TP6_CorbaBanque_Server
 │    └── src
 │         ├── Banque.idl
 │         ├── jndi.properties
 │         ├── corbaBanque/          // généré par idlj
 │         ├── service
 │         │     └── BanqueImpl.java // servant
 │         └── corbaServer
 │               └── BanqueServer.java
 ├── TP6_CorbaBanque_Client
 │    └── src
 │         ├── Banque.idl
 │         ├── jndi.properties
 │         ├── corbaBanque/          // généré par idlj
 │         └── corbaClient
 │               └── BanqueClient.java
 └── README.md
```

## Étape 2 : Développement du serveur

### Interface IDL (`Banque.idl`)

```idl
module corbaBanque {
    struct Compte {
        long code;
        float solde;
    };
    typedef sequence<Compte> tabComptes;
    interface IBanqueRemote {
        void creerCompte(in Compte cpte);
        void verser(in float mt, in long code);
        void retirer(in float mt, in long code);
        Compte getCompte(in long code);
        tabComptes getComptes();
        double conversion(in float mt);
    };
};
```

### Compilation IDL

Dans le dossier `src` du projet serveur :

```
idlj -fall -v Banque.idl
```

`idlj` génère le package `corbaBanque` : `Compte`, `IBanqueRemote`, `IBanqueRemoteOperations`, `IBanqueRemotePOA` (squelette), `_IBanqueRemoteStub` (stub), `IBanqueRemoteHelper`, `tabComptesHelper`…



### Servant `BanqueImpl` (package `service`)

Hérite de `IBanqueRemotePOA` et implémente les méthodes de `IBanqueRemoteOperations`. Les comptes sont gardés dans une `Map` (clé = code).
- un compte ne peut pas être créé deux fois avec le même code ;
- un retrait supérieur au solde est refusé ;
- `getCompte` renvoie un compte de code `-1` si le compte n'existe pas ;
- la conversion utilise un taux fixe : **1 € = 3.4 DT**.

### Fichier `../../../Users/hamza/Downloads/jndi.properties`

```
java.naming.factory.initial=com.sun.jndi.cosnaming.CNCtxFactory
java.naming.provider.url=iiop://localhost:900
```

### Serveur `BanqueServer` (package `corbaServer`)

```java
ORB orb = ORB.init(args, null);                                           // a. ORB
POA rootPOA = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
rootPOA.the_POAManager().activate();                                      // b. POA
Context ctx = new InitialContext();                                       // c. JNDI
BanqueImpl banque = new BanqueImpl();                                     // d. servant
ctx.rebind("BK", rootPOA.servant_to_reference(banque));                   // e. enregistrement
orb.run();                                                                // f. attente
```

## Étape 3 : Développement du client

1. Copier `Banque.idl` et `../../../Users/hamza/Downloads/jndi.properties` dans `TP6_CorbaBanque_Client/src`.
2. Compiler de nouveau l'IDL dans le projet client : `idlj -fall -v Banque.idl`.
3. Classe `BanqueClient` (package `corbaClient`) :

```java
Context ctx = new InitialContext();                                       // a. JNDI
Object ref = ctx.lookup("BK");                                            // b. référence
IBanqueRemote stub = IBanqueRemoteHelper.narrow((org.omg.CORBA.Object) ref); // c. stub
stub.creerCompte(new Compte(1, 5000));                                    // d. appels distants
```

Le client teste chaque méthode : création de 3 comptes, versement, retrait (dont un retrait refusé), consultation d'un compte (dont un compte inexistant), liste de tous les comptes et conversion.

## Étape 4 : Exécution

L'ordre est important : **annuaire → serveur → client**.

### 1. Annuaire de noms

Dans le dossier du projet serveur :

```
tnameserv -ORBInitialPort 900
```


### 2. Serveur

Exécuter `BanqueServer`.


### 3. Client

Exécuter `BanqueClient`.


Le client reçoit les bons résultats : après un versement de 1000, le compte 1 passe de 5000 à 6000 DT ; après un retrait de 500, le compte 2 passe de 3000 à 2500 DT ; le retrait de 10000 sur le compte 3 est refusé ; et 100 € = 340 DT.
La console du serveur montre que toutes les opérations ont été exécutées sur le serveur.

## Synthèse

Avec CORBA, le contrat entre le client et le serveur est écrit en **IDL**, un langage indépendant de Java. Le compilateur `idlj` génère à partir de ce fichier le **squelette** (`IBanqueRemotePOA`) utilisé par le serveur et le **stub** (`_IBanqueRemoteStub`) utilisé par le client.
Côté serveur, l'**ORB** gère la communication, et le **POA** active le servant `BanqueImpl`. Sa référence est enregistrée dans l'**annuaire de noms** (`tnameserv`) via **JNDI**.
Côté client, la référence est récupérée dans l'annuaire, puis convertie en `IBanqueRemote` avec `narrow`. Le client appelle ensuite les méthodes du service bancaire comme des méthodes locales, mais elles s'exécutent sur le serveur.
