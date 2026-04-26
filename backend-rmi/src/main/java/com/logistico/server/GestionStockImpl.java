package com.logistico.server;

import com.logistico.common.GestionStockRMI;
import com.logistico.common.model.*;
import com.logistico.common.exception.*;
import com.logistico.dao.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class GestionStockImpl extends UnicastRemoteObject implements GestionStockRMI {
    
    private final UtilisateurDAO utilisateurDAO;
    private final EntrepotDAO entrepotDAO;
    private final ProduitDAO produitDAO;
    private final StockDAO stockDAO;
    private final MouvementDAO mouvementDAO;
    
    // Pour la gestion de la concurrence
    private final Map<String, ReentrantLock> stockLocks = new HashMap<>();
    
    public GestionStockImpl() throws RemoteException {
        super();
        this.utilisateurDAO = new UtilisateurDAO();
        this.entrepotDAO = new EntrepotDAO();
        this.produitDAO = new ProduitDAO();
        this.stockDAO = new StockDAO();
        this.mouvementDAO = new MouvementDAO();
        System.out.println("✅ Serveur RMI LogistiCo démarré");
    }
    
    // ========== AUTHENTIFICATION ==========
    @Override
    public Utilisateur login(String email, String password) throws RemoteException, AuthentificationException {
        try {
            Utilisateur user = utilisateurDAO.authenticate(email, password);
            if (user == null) {
                throw new AuthentificationException("Email ou mot de passe incorrect");
            }
            System.out.println("🔐 Utilisateur connecté: " + user.getEmail());
            return user;
        } catch (SQLException e) {
            throw new RemoteException("Erreur base de données", e);
        }
    }
    
    @Override
    public Utilisateur register(Utilisateur utilisateur, String password) throws RemoteException, AuthentificationException {
        try {
            // Vérifier si l'email existe déjà
            if (utilisateurDAO.emailExists(utilisateur.getEmail())) {
                throw new AuthentificationException("Cet email est déjà utilisé");
            }
            
            // Créer l'utilisateur
            Utilisateur newUser = utilisateurDAO.create(utilisateur, password);
            System.out.println("📝 Nouvel utilisateur inscrit: " + newUser.getEmail());
            return newUser;
        } catch (SQLException e) {
            throw new RemoteException("Erreur base de données", e);
        }
    }
    
    // ========== GESTION STOCKS ==========
    @Override
    public void ajouterStock(int produitId, int entrepotId, int quantite, int utilisateurId) 
            throws RemoteException {
        
        String lockKey = produitId + ":" + entrepotId;
        ReentrantLock lock = stockLocks.computeIfAbsent(lockKey, k -> new ReentrantLock());
        
        lock.lock();
        try {
            stockDAO.updateStock(produitId, entrepotId, quantite);
            
            Mouvement mouvement = new Mouvement();
            mouvement.setProduitId(produitId);
            mouvement.setEntrepotDestinationId(entrepotId);
            mouvement.setQuantite(quantite);
            mouvement.setTypeMouvement("AJOUT");
            mouvement.setMotif("Ajout de stock");
            mouvement.setUtilisateurId(utilisateurId);
            mouvementDAO.enregistrerMouvement(mouvement);
            
            System.out.println("➕ Ajout de " + quantite + " unités du produit " + produitId + 
                             " à l'entrepôt " + entrepotId);
        } catch (SQLException e) {
            throw new RemoteException("Erreur lors de l'ajout de stock", e);
        } finally {
            lock.unlock();
        }
    }
    
    @Override
    public void retirerStock(int produitId, int entrepotId, int quantite, int utilisateurId) 
            throws RemoteException, StockInsuffisantException {
        
        String lockKey = produitId + ":" + entrepotId;
        ReentrantLock lock = stockLocks.computeIfAbsent(lockKey, k -> new ReentrantLock());
        
        lock.lock();
        try {
            int stockActuel = stockDAO.getStock(produitId, entrepotId);
            
            if (stockActuel < quantite) {
                throw new StockInsuffisantException(
                    "Stock insuffisant! Actuel: " + stockActuel + ", Demandé: " + quantite
                );
            }
            
            stockDAO.updateStock(produitId, entrepotId, -quantite);
            
            Mouvement mouvement = new Mouvement();
            mouvement.setProduitId(produitId);
            mouvement.setEntrepotSourceId(entrepotId);
            mouvement.setQuantite(quantite);
            mouvement.setTypeMouvement("RETRAIT");
            mouvement.setMotif("Retrait de stock");
            mouvement.setUtilisateurId(utilisateurId);
            mouvementDAO.enregistrerMouvement(mouvement);
            
            System.out.println("➖ Retrait de " + quantite + " unités du produit " + produitId + 
                             " à l'entrepôt " + entrepotId);
        } catch (SQLException e) {
            throw new RemoteException("Erreur lors du retrait de stock", e);
        } finally {
            lock.unlock();
        }
    }
    
    @Override
    public void transfererStock(int produitId, int sourceId, int destId, int quantite, int utilisateurId) 
            throws RemoteException, StockInsuffisantException {
        
        String lockKey1 = produitId + ":" + sourceId;
        String lockKey2 = produitId + ":" + destId;
        
        ReentrantLock lock1 = stockLocks.computeIfAbsent(lockKey1, k -> new ReentrantLock());
        ReentrantLock lock2 = stockLocks.computeIfAbsent(lockKey2, k -> new ReentrantLock());
        
        ReentrantLock firstLock = lockKey1.compareTo(lockKey2) < 0 ? lock1 : lock2;
        ReentrantLock secondLock = lockKey1.compareTo(lockKey2) < 0 ? lock2 : lock1;
        
        firstLock.lock();
        secondLock.lock();
        
        try {
            int stockSource = stockDAO.getStock(produitId, sourceId);
            if (stockSource < quantite) {
                throw new StockInsuffisantException(
                    "Stock insuffisant dans l'entrepôt source! Disponible: " + stockSource
                );
            }
            
            stockDAO.updateStock(produitId, sourceId, -quantite);
            stockDAO.updateStock(produitId, destId, quantite);
            
            Mouvement mouvement = new Mouvement();
            mouvement.setProduitId(produitId);
            mouvement.setEntrepotSourceId(sourceId);
            mouvement.setEntrepotDestinationId(destId);
            mouvement.setQuantite(quantite);
            mouvement.setTypeMouvement("TRANSFERT");
            mouvement.setMotif("Transfert entre entrepôts");
            mouvement.setUtilisateurId(utilisateurId);
            mouvementDAO.enregistrerMouvement(mouvement);
            
            System.out.println("🔄 Transfert de " + quantite + " unités du produit " + produitId + 
                             " de l'entrepôt " + sourceId + " vers " + destId);
        } catch (SQLException e) {
            throw new RemoteException("Erreur lors du transfert", e);
        } finally {
            secondLock.unlock();
            firstLock.unlock();
        }
    }
    
    @Override
    public int consulterStock(int produitId, int entrepotId) throws RemoteException {
        try {
            return stockDAO.getStock(produitId, entrepotId);
        } catch (SQLException e) {
            throw new RemoteException("Erreur consultation stock", e);
        }
    }
    
    @Override
    public Stock getStockDetails(int produitId, int entrepotId) throws RemoteException {
        try {
            return stockDAO.getStockDetails(produitId, entrepotId);
        } catch (SQLException e) {
            throw new RemoteException("Erreur récupération détails stock", e);
        }
    }
    
    @Override
    public List<Stock> getAllStocks() throws RemoteException {
        try {
            return stockDAO.getAllStocks();
        } catch (SQLException e) {
            throw new RemoteException("Erreur récupération stocks", e);
        }
    }
    
    @Override
    public List<Stock> getStocksByEntrepot(int entrepotId) throws RemoteException {
        try {
            return stockDAO.getStocksByEntrepot(entrepotId);
        } catch (SQLException e) {
            throw new RemoteException("Erreur récupération stocks par entrepôt", e);
        }
    }
    
    @Override
    public List<Stock> getStocksByProduit(int produitId) throws RemoteException {
        try {
            return stockDAO.getStocksByProduit(produitId);
        } catch (SQLException e) {
            throw new RemoteException("Erreur récupération stocks par produit", e);
        }
    }
    
    @Override
    public List<Stock> getAlertesStock(int seuil) throws RemoteException {
        try {
            return stockDAO.getAlertesStock(seuil);
        } catch (SQLException e) {
            throw new RemoteException("Erreur récupération alertes", e);
        }
    }
    
    // ========== GESTION ENTREPOTS ==========
    @Override
    public List<Entrepot> getAllEntrepots() throws RemoteException {
        try {
            return entrepotDAO.findAll();
        } catch (SQLException e) {
            throw new RemoteException("Erreur récupération entrepôts", e);
        }
    }
    
    @Override
    public Entrepot getEntrepotById(int id) throws RemoteException {
        try {
            return entrepotDAO.findById(id);
        } catch (SQLException e) {
            throw new RemoteException("Erreur récupération entrepôt", e);
        }
    }
    
    @Override
    public Entrepot addEntrepot(Entrepot entrepot, int utilisateurId) throws RemoteException {
        try {
            entrepot.setUtilisateurId(utilisateurId);
            return entrepotDAO.create(entrepot);
        } catch (SQLException e) {
            throw new RemoteException("Erreur création entrepôt", e);
        }
    }
    
    @Override
    public Entrepot updateEntrepot(Entrepot entrepot) throws RemoteException {
        try {
            return entrepotDAO.update(entrepot);
        } catch (SQLException e) {
            throw new RemoteException("Erreur mise à jour entrepôt", e);
        }
    }
    
    @Override
    public boolean deleteEntrepot(int id) throws RemoteException {
        try {
            return entrepotDAO.delete(id);
        } catch (SQLException e) {
            throw new RemoteException("Erreur suppression entrepôt", e);
        }
    }
    
    // ========== GESTION PRODUITS ==========
    @Override
    public List<Produit> getAllProduits() throws RemoteException {
        try {
            return produitDAO.findAll();
        } catch (SQLException e) {
            throw new RemoteException("Erreur récupération produits", e);
        }
    }
    
    @Override
    public Produit getProduitById(int id) throws RemoteException {
        try {
            return produitDAO.findById(id);
        } catch (SQLException e) {
            throw new RemoteException("Erreur récupération produit", e);
        }
    }
    
    @Override
    public Produit getProduitByReference(String reference) throws RemoteException {
        try {
            return produitDAO.findByReference(reference);
        } catch (SQLException e) {
            throw new RemoteException("Erreur récupération produit par référence", e);
        }
    }
    
    @Override
    public Produit addProduit(Produit produit) throws RemoteException {
        try {
            return produitDAO.create(produit);
        } catch (SQLException e) {
            throw new RemoteException("Erreur création produit", e);
        }
    }
    
    @Override
    public Produit updateProduit(Produit produit) throws RemoteException {
        try {
            return produitDAO.update(produit);
        } catch (SQLException e) {
            throw new RemoteException("Erreur mise à jour produit", e);
        }
    }
    
    @Override
    public boolean deleteProduit(int id) throws RemoteException {
        try {
            return produitDAO.delete(id);
        } catch (SQLException e) {
            throw new RemoteException("Erreur suppression produit", e);
        }
    }
    
    // ========== STATISTIQUES ==========
    @Override
    public int getStockTotal() throws RemoteException {
        try {
            List<Stock> stocks = stockDAO.getAllStocks();
            return stocks.stream().mapToInt(Stock::getQuantite).sum();
        } catch (SQLException e) {
            throw new RemoteException("Erreur calcul stock total", e);
        }
    }
    
    public double getValeurStockTotal() throws RemoteException {
        try {
            List<Stock> stocks = stockDAO.getAllStocks();
            double total = 0;
            for (Stock stock : stocks) {
                Produit produit = (Produit) produitDAO.findById(stock.getProduitId());
                if (produit != null) {
                    total += stock.getQuantite() * produit.getPrixUnitaire();
                }
            }
            return total;
        } catch (SQLException e) {
            throw new RemoteException("Erreur calcul valeur stock", e);
        }
    }
}