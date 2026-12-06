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
        Personne.createTable();
    }

    @AfterEach
    void tearDown() throws SQLException {

       try {
           Personne.deleteTable();
       } catch (SQLException e) {

       }
    }

    @Test
    void setId() {
        Personne p = new Personne("Jean", "Dupont");
        assertEquals(-1, p.id);

        p.setId(42);
        assertEquals(42, p.id);
    }

    @Test
    void findALL() throws SQLException {
        Personne dao = new Personne("", "");
        assertTrue(dao.findALL().isEmpty());

        Personne p1 = new Personne("Jean", "Dupont");
        Personne p2 = new Personne("Marie", "Curie");
        p1.save();
        p2.save();

        ArrayList<Personne> resultat = dao.findALL();
        assertEquals(2, resultat.size());
        assertEquals("Dupont", resultat.get(0).nom);
        assertEquals("Jean", resultat.get(0).prenom);
        assertEquals("Curie", resultat.get(1).nom);
        assertEquals("Marie", resultat.get(1).prenom);
    }

    @Test
    void createTable() throws SQLException {
        Personne.deleteTable();
        assertDoesNotThrow(Personne::createTable);

        Personne dao = new Personne("", "");
        assertTrue(dao.findALL().isEmpty());
    }

    @Test
    void deleteTable() throws SQLException {
        assertDoesNotThrow(Personne::deleteTable);

        Personne dao = new Personne("", "");
        assertThrows(SQLException.class, dao::findALL);
    }

    @Test
    void delete() throws SQLException {
        // Cas 1 : personne non sauvegardée (id == -1) -> aucune action
        Personne nonEnregistree = new Personne("Test", "SansId");
        assertDoesNotThrow(nonEnregistree::delete);

        // Cas 2 : personne présente en base
        Personne p = new Personne("Camille", "Claudel");
        p.save();
        if (p.id == -1) {
            p.setId(1);
        }

        p.delete();
        assertEquals(-1, p.id);
        assertTrue(p.findALL().isEmpty());
    }

    @Test
    void save() throws SQLException {
        // Cas 1 : insertion d'une nouvelle personne (id == -1)
        Personne p = new Personne("Lucas", "Bernard");
        p.save();

        assertNotEquals(-1, p.id, "L'id doit être mis à jour après l'insertion");
        ArrayList<Personne> liste = p.findALL();
        assertEquals(1, liste.size());
        assertEquals("Bernard", liste.get(0).nom);
        assertEquals("Lucas", liste.get(0).prenom);

        // Cas 2 : mise à jour d'une personne existante (id != -1)
        p.nom = "Durand";
        p.save();

        ArrayList<Personne> listeApresMaj = p.findALL();
        assertEquals(1, listeApresMaj.size(), "La mise à jour ne doit pas créer de doublon");
        assertEquals("Durand", listeApresMaj.get(0).nom);
    }

    @Test
    void findById() throws SQLException {
        Personne p = new Personne("Paul", "Verlaine");
        p.save();

        Personne trouve = p.findById(1);
        assertNotNull(trouve);
        assertEquals(1, trouve.id);
        assertEquals("Verlaine", trouve.nom);
        assertEquals("Paul", trouve.prenom);

        assertNull(p.findById(999), "Un id inexistant doit retourner null");
    }

    @Test
    void findByName() throws SQLException {
        Personne p = new Personne("Victor", "Hugo");
        p.save();

        Personne trouve = p.findByName("Hugo");
        assertNotNull(trouve);
        assertEquals(1, trouve.id);
        assertEquals("Hugo", trouve.nom);
        assertEquals("Victor", trouve.prenom);

        assertNull(p.findByName("Inconnu"), "Un nom inexistant doit retourner null");
    }
}