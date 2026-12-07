import activeRecord.DBCConnection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class PersonneTest {

    @BeforeEach
    void setUp() throws SQLException {
        DBCConnection.setNomDB("testpersonne2");
        Connection connection = DBCConnection.getInstance().getConnection();
        assertNotNull(connection, "La connexion à la base de données doit être établie");

        try {
            connection.createStatement().executeUpdate("DROP TABLE IF EXISTS Film");
            Personne.deleteTable();
        } catch (SQLException ignored) {
        }
        Personne.createTable();
    }

    @AfterEach
    void tearDown() {
        try {
            Personne.deleteTable();
        } catch (SQLException ignored) {
        }
    }

    @Test
    void setId() {
        Personne p = new Personne("Jean", "Dupont");
        assertEquals(-1, p.getId());

        p.setId(42);
        assertEquals(42, p.getId());
    }

    @Test
    void createTable() throws SQLException {
        Personne.deleteTable();
        assertDoesNotThrow(Personne::createTable);
        assertTrue(Personne.findALL().isEmpty());
    }

    @Test
    void deleteTable() throws SQLException {
        assertDoesNotThrow(Personne::deleteTable);
        assertThrows(SQLException.class, Personne::findALL);
    }

    @Test
    void delete() throws SQLException {
        // Cas 1 : personne non sauvegardée (id == -1) -> aucune action
        Personne nonEnregistree = new Personne("Test", "SansId");
        assertDoesNotThrow(nonEnregistree::delete);

        // Cas 2 : personne présente en base
        Personne p = new Personne("Camille", "Claudel");
        p.save();
        assertNotEquals(-1, p.getId());

        p.delete();
        assertEquals(-1, p.getId());
        assertTrue(Personne.findALL().isEmpty());
    }

    @Test
    void save() throws SQLException {
        // Cas 1 : insertion d'une nouvelle personne (id == -1)
        Personne p = new Personne("Lucas", "Bernard");
        p.save();

        assertNotEquals(-1, p.getId(), "L'id doit être mis à jour après l'insertion");
        ArrayList<Personne> liste = Personne.findALL();
        assertEquals(1, liste.size());
        assertEquals("Bernard", liste.get(0).getNom());
        assertEquals("Lucas", liste.get(0).getPrenom());

        // Cas 2 : mise à jour d'une personne existante (id != -1)
        p.setNom("Durand");
        p.setPrenom("Léo");
        p.save();

        ArrayList<Personne> listeApresMaj = Personne.findALL();
        assertEquals(1, listeApresMaj.size(), "La mise à jour ne doit pas créer de doublon");
        assertEquals("Durand", listeApresMaj.get(0).getNom());
        assertEquals("Léo", listeApresMaj.get(0).getPrenom());
    }

    @Test
    void findALL() throws SQLException {
        assertTrue(Personne.findALL().isEmpty());

        Personne p1 = new Personne("Jean", "Dupont");
        Personne p2 = new Personne("Marie", "Curie");
        p1.save();
        p2.save();

        ArrayList<Personne> resultat = Personne.findALL();
        assertEquals(2, resultat.size());
        assertEquals("Dupont", resultat.get(0).getNom());
        assertEquals("Jean", resultat.get(0).getPrenom());
        assertEquals("Curie", resultat.get(1).getNom());
        assertEquals("Marie", resultat.get(1).getPrenom());
    }

    @Test
    void findById() throws SQLException {
        Personne p = new Personne("Paul", "Verlaine");
        p.save();

        Personne trouve = Personne.findById(p.getId());
        assertNotNull(trouve);
        assertEquals(p.getId(), trouve.getId());
        assertEquals("Verlaine", trouve.getNom());
        assertEquals("Paul", trouve.getPrenom());

        assertNull(Personne.findById(999), "Un id inexistant doit retourner null");
    }

    @Test
    void findByName() throws SQLException {
        Personne p = new Personne("Victor", "Hugo");
        p.save();

        Personne trouve = Personne.findByName("Hugo");
        assertNotNull(trouve);
        assertEquals(p.getId(), trouve.getId());
        assertEquals("Hugo", trouve.getNom());
        assertEquals("Victor", trouve.getPrenom());

        assertNull(Personne.findByName("Inconnu"), "Un nom inexistant doit retourner null");
    }
}