import activeRecord.DBCConnection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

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
    void findALL() {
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
    void delete() {
    }

    @Test
    void save() {
    }

    @Test
    void findById() {
    }

    @Test
    void findByName() {
    }
}