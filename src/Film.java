import activeRecord.DBCConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Film {
    private String titre;
    private int id;
    private int id_real;

    public Film(String titre, Personne personne) {
        this.titre = titre;
        this.id = -1;
        this.id_real = personne.getId();
    }

    private Film(String titre, int id, int id_real) {
        this.titre = titre;
        this.id = id;
        this.id_real = id_real;
    }

    static public Film findById(int id) throws SQLException {
        Film film = null;

        System.out.println("***** AFFICHE FILM ***** ");
        String SQLPrep = "SELECT * FROM Film WHERE id=?;";
        PreparedStatement prep1 = DBCConnection.getInstance().getConnection().prepareStatement(SQLPrep);
        prep1.setInt(1, id);
        prep1.execute();
        ResultSet rs = prep1.getResultSet();
        // s'il y a un resultat
        if (rs.next()) {
            String titre = rs.getString("titre");
            int id_real = rs.getInt("id_real");
            film = new Film(titre, id, id_real);

        }
        return film;
    }

    public Personne getRealisateur(int id_real) throws SQLException {
        Personne personne = Personne.findById(id_real);
        return personne;
    }

    public static void createTable() throws SQLException {
        String createString = "CREATE TABLE Film ( "
                + "id INTEGER AUTO_INCREMENT, "
                + "titre VARCHAR(40) NOT NULL, "
                + "id_rea INTEGER DEFAULT NULL, "
                + "PRIMARY KEY (id), "
                + "FOREIGN KEY (id_rea) REFERENCES Personne(id))";
        Statement stmt = DBCConnection.getInstance().getConnection().createStatement();
        stmt.executeUpdate(createString);
    }

    public static void deleteTable() throws SQLException {
        // suppression de la table personne
        String drop = "DROP TABLE Film";
        Statement stmt = DBCConnection.getInstance().getConnection().createStatement();
        stmt.executeUpdate(drop);
    }
}
