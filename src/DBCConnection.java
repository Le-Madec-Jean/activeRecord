package activeRecord;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBCConnection {
    private static DBCConnection instance;
    private Connection connection;
    private static   String nomBD;

    private DBCConnection() throws SQLException {

        // variables de connection
        String userName = "activeRecord";
        String password = "0";
        String serverName = "127.0.0.1";
        //String portNumber = "3306";
        String portNumber = "3306"; // Port par défaut sur MAMP
        String tableName = "personne";
        String dbName = "testpersonne";

        // creation de la connection
        Properties connectionProps = new Properties();
        connectionProps.put("user", userName);
        connectionProps.put("password", password);
        String urlDB = "jdbc:mysql://" + serverName + ":";
        urlDB += portNumber + "/" + dbName;
        this.connection = DriverManager.getConnection(urlDB, connectionProps);
    };

    public static synchronized DBCConnection getInstance() throws SQLException {
        if(instance == null) instance = new DBCConnection();
        return instance;
    }

    public Connection getConnection(){
        return this.connection;
    }

    public static void setNomDB(String nomBD) throws SQLException {
        if (nomBD != null && !nomBD.equals(DBCConnection.nomBD)) {
            DBCConnection.nomBD = nomBD;
            if (instance != null && instance.connection != null && !instance.connection.isClosed()) {
                instance.connection.close();
            }
            instance = null; // Force la recréation avec la nouvelle base au prochain getInstance()
        }
    }
}
