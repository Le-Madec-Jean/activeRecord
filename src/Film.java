import activeRecord.DBCConnection;
import exception.RealisateurAbsentException;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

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
                + "id_real INTEGER DEFAULT NULL, "
                + "PRIMARY KEY (id), "
                + "FOREIGN KEY (id_real) REFERENCES Personne(id))";
        Statement stmt = DBCConnection.getInstance().getConnection().createStatement();
        stmt.executeUpdate(createString);
    }

    public static void deleteTable() throws SQLException {
        // suppression de la table Film
        String drop = "DROP TABLE Film";
        Statement stmt = DBCConnection.getInstance().getConnection().createStatement();
        stmt.executeUpdate(drop);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public int getId_real() {
        return id_real;
    }

    public void setId_real(int id_real) {
        this.id_real = id_real;
    }

    public void save() throws SQLException, RealisateurAbsentException {

        if (this.id_real == -1) {
            throw  new RealisateurAbsentException();
        }

        if (this.id == -1) {
            String SQLPrep = "INSERT INTO Film (titre, id_real) VALUES (?, ?)";
            PreparedStatement prep1 = DBCConnection.getInstance().getConnection().prepareStatement(SQLPrep, Statement.RETURN_GENERATED_KEYS);
            prep1.setString(1, this.titre);
            prep1.setInt(2, this.id_real);
            prep1.executeUpdate();

            // Récupération de l'id auto-incrémenté généré par MySQL
            ResultSet rs = prep1.getGeneratedKeys();
            if (rs.next()) {
                this.id = rs.getInt(1);
            }

        } else {
            // Personne déjà existante -> UPDATE sur son id
            String SQLPrepU = "UPDATE Film SET titre = ?, id_real = ? WHERE id = ?";
            PreparedStatement prep2 = DBCConnection.getInstance().getConnection().prepareStatement(SQLPrepU);
            prep2.setString(1, this.titre);
            prep2.setInt(2, this.id_real);
            prep2.setInt(3, this.id);
            prep2.executeUpdate();
        }
    }

    public static ArrayList<Film> findByRealisateur(Personne p) throws SQLException, RealisateurAbsentException {
        ArrayList<Film> films = new ArrayList<>();
        if (p == null || p.getId() == -1) {
            throw new RealisateurAbsentException();
        }

        String SQLPrep = "SELECT * FROM Film WHERE id_real = ?;";
        PreparedStatement prep = DBCConnection.getInstance().getConnection().prepareStatement(SQLPrep);
        prep.setInt(1, p.getId());
        ResultSet rs = prep.executeQuery();

        while (rs.next()) {
            int id = rs.getInt("id");
            String titre = rs.getString("titre");
            Film film = new Film(titre, p);
            film.setId(id);
            films.add(film);
        }

        return films;
    }
}
