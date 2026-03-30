package faune.Marine.tests;

import faune.Marine.tools.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class test {
    
    public static void main(String[] args) {
        System.out.println("=== TEST DE CONNEXION À LA BASE DE DONNÉES ===\n");
        
        // Test 1: Vérifier l'instance unique (Singleton)
        testSingleton();
        
        // Test 2: Vérifier la connexion
        testConnection();
        
        // Test 3: Vérifier l'existence des tables
        testTables();
        
        // Test 4: Test CRUD simple
        testSimpleCRUD();
    }
    
    private static void testSingleton() {
        System.out.println("1. Test du pattern Singleton:");
        DataSource ds1 = DataSource.getInstance();
        DataSource ds2 = DataSource.getInstance();
        
        if (ds1 == ds2) {
            System.out.println("   ✅ Singleton fonctionne: même instance retournée");
        } else {
            System.out.println("   ❌ Erreur Singleton: instances différentes");
        }
        System.out.println();
    }
    
    private static void testConnection() {
        System.out.println("2. Test de la connexion:");
        try {
            Connection cnx = DataSource.getInstance().getCnx();
            
            if (cnx != null && !cnx.isClosed()) {
                System.out.println("   ✅ Connexion réussie à la base de données!");
                System.out.println("   📊 Informations:");
                System.out.println("      - Base de données: " + cnx.getCatalog());
                System.out.println("      - Driver: " + cnx.getMetaData().getDriverName());
                System.out.println("      - URL: " + cnx.getMetaData().getURL());
            } else {
                System.out.println("   ❌ Connexion échouée ou fermée");
            }
        } catch (SQLException e) {
            System.out.println("   ❌ Erreur de connexion: " + e.getMessage());
        }
        System.out.println();
    }
    
    private static void testTables() {
        System.out.println("3. Vérification des tables:");
        
        try (Connection cnx = DataSource.getInstance().getCnx()) {
            // Vérifier la table faune_marine
            try (Statement stmt = cnx.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT 1 FROM faune_marine LIMIT 1")) {
                System.out.println("   ✅ Table 'faune_marine' existe");
            } catch (SQLException e) {
                System.out.println("   ❌ Table 'faune_marine' n'existe pas: " + e.getMessage());
            }
            
            // Vérifier la table observation
            try (Statement stmt = cnx.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT 1 FROM observation LIMIT 1")) {
                System.out.println("   ✅ Table 'observation' existe");
            } catch (SQLException e) {
                System.out.println("   ❌ Table 'observation' n'existe pas: " + e.getMessage());
            }
            
        } catch (SQLException e) {
            System.out.println("   ❌ Erreur lors de la vérification des tables: " + e.getMessage());
        }
        System.out.println();
    }
    
    private static void testSimpleCRUD() {
        System.out.println("4. Test CRUD simple:");
        
        try (Connection cnx = DataSource.getInstance().getCnx()) {
            
            // INSERT
            String insertSQL = "INSERT INTO faune_marine (espece, etat, description) VALUES (?, ?, ?)";
            try (PreparedStatement pst = cnx.prepareStatement(insertSQL, Statement.RETURN_GENERATED_KEYS)) {
                pst.setString(1, "Dauphin");
                pst.setString(2, "Bon");
                pst.setString(3, "Dauphin observé près de la côte");
                
                int rowsInserted = pst.executeUpdate();
                System.out.println("   ✅ Insertion: " + rowsInserted + " ligne(s) ajoutée(s)");
                
                // Récupérer l'ID généré
                try (ResultSet generatedKeys = pst.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        System.out.println("      ID généré: " + id);
                    }
                }
            }
            
            // SELECT
            String selectSQL = "SELECT * FROM faune_marine";
            try (Statement stmt = cnx.createStatement();
                 ResultSet rs = stmt.executeQuery(selectSQL)) {
                
                int rowCount = 0;
                while (rs.next()) {
                    rowCount++;
                    System.out.println("      - Enregistrement " + rowCount + 
                                     ": ID=" + rs.getInt("id_animal") + 
                                     ", Espèce=" + rs.getString("espece"));
                }
                System.out.println("   ✅ Sélection: " + rowCount + " enregistrement(s) trouvé(s)");
            }
            
            // Nettoyage (supprimer les données de test)
            String deleteSQL = "DELETE FROM faune_marine WHERE espece=?";
            try (PreparedStatement pst = cnx.prepareStatement(deleteSQL)) {
                pst.setString(1, "Dauphin");
                int rowsDeleted = pst.executeUpdate();
                System.out.println("   ✅ Nettoyage: " + rowsDeleted + " ligne(s) supprimée(s)");
            }
            
        } catch (SQLException e) {
            System.out.println("   ❌ Erreur CRUD: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }
}