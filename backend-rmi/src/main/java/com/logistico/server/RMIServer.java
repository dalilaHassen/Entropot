// RMIServer.java
package com.logistico.server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIServer {
    public static void main(String[] args) {
        try {
            // Démarrer le registre RMI sur le port 1099
            Registry registry = LocateRegistry.createRegistry(1099);
            
            // Créer et enregistrer l'objet distant
            GestionStockImpl service = new GestionStockImpl();
            registry.rebind("LogistiCoStockService", service);
            
            System.out.println("========================================");
            System.out.println("🚀 Serveur RMI LogistiCo démarré");
            System.out.println("📡 Registry port: 1099");
            System.out.println("🔗 Service: LogistiCoStockService");
            System.out.println("========================================");
            
        } catch (Exception e) {
            System.err.println("❌ Erreur démarrage serveur RMI: " + e);
            e.printStackTrace();
        }
    }
}