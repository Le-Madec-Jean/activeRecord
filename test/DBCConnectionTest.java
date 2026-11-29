import activeRecord.DBCConnection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class DBCConnectionTest {

    @BeforeEach
    void setUp() throws SQLException {
        DBCConnection.setNomDB("testpersonne");
    }

    @AfterEach
    void tearDown() throws SQLException {
        DBCConnection.setNomDB("testpersonne");
    }

    @Test
    void getInstance() {
    }

    @Test
    void getConnection() {
    }
}