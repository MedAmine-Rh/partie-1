package faune.Marine.tests;

import faune.Marine.tools.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class TestConnexion {
    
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
            e.printStackTrace();
        }
        System.out.println();
    }
    
    private static void testTables() {
        System.out.println("3. Vérification des tables:");
        
        String[] tables = {"faune_marine", "observation"};
        
        try (Connection cnx = DataSource.getInstance().getCnx()) {
            for (String table : tables) {
                try {
                    String query = "SELECT 1 FROM " + table + " LIMIT 1";
                    try (Statement stmt = cnx.createStatement();
                         ResultSet rs = stmt.executeQuery(query)) {
                        System.out.println("   ✅ Table '" + table + "' existe");
                    }
                } catch (SQLException e) {
                    System.out.println("   ❌ Table '" + table + "' n'existe pas: " + e.getMessage());
                    
                    // Tentative de création de la table si elle n'existe pas
                    if (table.equals("faune_marine")) {
                        createFauneMarineTable(cnx);
                    } else if (table.equals("observation")) {
                        createObservationTable(cnx);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("   ❌ Erreur lors de la vérification des tables: " + e.getMessage());
        }
        System.out.println();
    }
    
    private static void createFauneMarineTable(Connection cnx) {
        try (Statement stmt = cnx.createStatement()) {
            String createTableSQL = "CREATE TABLE IF NOT EXISTS faune_marine (" +
                    "id_animal INT AUTO_INCREMENT PRIMARY KEY, " +
                    "espece VARCHAR(100) NOT NULL, " +
                    "etat VARCHAR(50), " +
                    "description TEXT)";
            stmt.executeUpdate(createTableSQL);
            System.out.println("   📝 Table 'faune_marine' créée avec succès!");
        } catch (SQLException e) {
            System.out.println("   ❌ Erreur création table faune_marine: " + e.getMessage());
        }
    }
    
    private static void createObservationTable(Connection cnx) {
        try (Statement stmt = cnx.createStatement()) {
            String createTableSQL = "CREATE TABLE IF NOT EXISTS observation (" +
                    "id_observation INT AUTO_INCREMENT PRIMARY KEY, " +
                    "date_observation DATE NOT NULL, " +
                    "temperature DOUBLE, " +
                    "meteo VARCHAR(50), " +
                    "id_animal INT, " +
                    "FOREIGN KEY (id_animal) REFERENCES faune_marine(id_animal) ON DELETE CASCADE)";
            stmt.executeUpdate(createTableSQL);
            System.out.println("   📝 Table 'observation' créée avec succès!");
        } catch (SQLException e) {
            System.out.println("   ❌ Erreur création table observation: " + e.getMessage());
        }
    }
    
    private static void testSimpleCRUD() {
        System.out.println("4. Test CRUD simple:");
        
        try (Connection cnx = DataSource.getInstance().getCnx();
             Statement stmt = cnx.createStatement()) {
            
            // INSERT
            String insertSQL = "INSERT INTO faune_marine (espece, etat, description) VALUES " +
                              "('Dauphin', 'Bon', 'Dauphin observé près de la côte')";
            int rowsInserted = stmt.executeUpdate(insertSQL);
            System.out.println("   ✅ Insertion: " + rowsInserted + " ligne(s) ajoutée(s)");
            
            // SELECT
            String selectSQL = "SELECT * FROM faune_marine";
            try (ResultSet rs = stmt.executeQuery(selectSQL)) {
                int rowCount = 0;
                while (rs.next()) {
                    rowCount++;
                    System.out.println("      - Enregistrement " + rowCount + 
                                     ": ID=" + rs.getInt("id_animal") + 
                                     ", Espèce=" + rs.getString("espece"));
                }
                System.out.println("   ✅ Sélection: " + rowCount + " enregistrement(s) trouvé(s)");
            }
            
        } catch (SQLException e) {
            System.out.println("   ❌ Erreur CRUD: " + e.getMessage());
        }
        System.out.println();
    }
}