package com.logistico.common;

import com.logistico.common.model.*;
import com.logistico.common.exception.*;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface GestionStockRMI extends Remote {
    
    // ========== AUTHENTIFICATION ==========
    Utilisateur login(String email, String password) throws RemoteException, AuthentificationException;
    Utilisateur register(Utilisateur utilisateur, String password) throws RemoteException, AuthentificationException;
    
    // ========== GESTION ENTREPOTS ==========
    Entrepot addEntrepot(Entrepot entrepot, int utilisateurId) throws RemoteException;
    Entrepot updateEntrepot(Entrepot entrepot) throws RemoteException;
    boolean deleteEntrepot(int entrepotId) throws RemoteException;
    List<Entrepot> getAllEntrepots() throws RemoteException;
    Entrepot getEntrepotById(int id) throws RemoteException;
    List<Entrepot> getEntrepotsByUtilisateur(int utilisateurId) throws RemoteException;
    
    // ========== GESTION PRODUITS ==========
    Produit addProduit(Produit produit) throws RemoteException;
    Produit updateProduit(Produit produit) throws RemoteException;
    boolean deleteProduit(int produitId) throws RemoteException;
    List<Produit> getAllProduits() throws RemoteException;
    Produit getProduitById(int id) throws RemoteException;
    Produit getProduitByReference(String reference) throws RemoteException;
    
    // ========== GESTION STOCKS ==========
    void ajouterStock(int produitId, int entrepotId, int quantite, int utilisateurId) 
        throws RemoteException;
    
    void retirerStock(int produitId, int entrepotId, int quantite, int utilisateurId) 
        throws RemoteException, StockInsuffisantException;
    
    void transfererStock(int produitId, int sourceId, int destId, int quantite, int utilisateurId) 
        throws RemoteException, StockInsuffisantException;
    
    int consulterStock(int produitId, int entrepotId) throws RemoteException;
    Stock getStockDetails(int produitId, int entrepotId) throws RemoteException;
    List<Stock> getAllStocks() throws RemoteException;
    List<Stock> getStocksByEntrepot(int entrepotId) throws RemoteException;
    List<Stock> getStocksByProduit(int produitId) throws RemoteException;
    
    // ========== HISTORIQUE & RAPPORTS ==========
    List<Mouvement> getHistoriqueMouvements(int produitId, int entrepotId) throws RemoteException;
    List<Mouvement> getHistoriqueByDate(Date debut, Date fin) throws RemoteException;
    
    // ========== STATISTIQUES ==========
    int getStockTotal() throws RemoteException;
    double getValeurStockTotal() throws RemoteException;
    List<Stock> getAlertesStock() throws RemoteException;
}