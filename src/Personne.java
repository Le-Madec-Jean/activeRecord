import activeRecord.DBCConnection;

import java.sql.*;
import java.util.ArrayList;

public class Personne {
    private int id;
    private String nom;
    private String prenom;

    public Personne(String prenom, String nom) {
        this.prenom = prenom;
        this.nom = nom;
        this.id = -1;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId(){
        return this.id;
    }

    public static ArrayList<Personne> findALL() throws SQLException {

        ArrayList<Personne> listes_personnes = new ArrayList<Personne>();

        // récupération de toutes les personnes + affichage
        System.out.println("***** AFFICHE TOUTES PERSONNES ***** ");
        String SQLPrep = "SELECT * FROM Personne;";
        PreparedStatement prep1 = DBCConnection.getInstance().getConnection().prepareStatement(SQLPrep);
        prep1.execute();
        ResultSet rs = prep1.getResultSet();
        // s'il y a un resultat
        while (rs.next()) {
            String nom = rs.getString("nom");
            String prenom = rs.getString("prenom");
            int id = rs.getInt("id");
            Personne personne = new Personne(prenom, nom);
            personne.setId(id);
            listes_personnes.add(personne);

        }

        return listes_personnes;
    }

    public static void createTable() throws SQLException {
        String createString = "CREATE TABLE Personne ( "
                + "ID INTEGER  AUTO_INCREMENT, " + "NOM varchar(40) NOT NULL, "
                + "PRENOM varchar(40) NOT NULL, " + "PRIMARY KEY (ID))";
        Statement stmt = DBCConnection.getInstance().getConnection().createStatement();
        stmt.executeUpdate(createString);
    }

    public static void deleteTable() throws SQLException {
        // suppression de la table personne
        String drop = "DROP TABLE Personne";
        Statement stmt = DBCConnection.getInstance().getConnection().createStatement();
        stmt.executeUpdate(drop);
    }

    public void delete() throws SQLException {
        if (this.id == -1) return;
        String SQLPrep = "DELETE FROM Personne WHERE id = ?;";
        PreparedStatement prep1 = DBCConnection.getInstance().getConnection().prepareStatement(SQLPrep);
        prep1.setInt(1, this.id);
        prep1.execute();
        this.id = -1;
        System.out.println("personne éffacé");
    }

    public void save() throws SQLException {
        if (this.id == -1) {
            String SQLPrep = "INSERT INTO Personne (nom, prenom) VALUES (?, ?)";
            PreparedStatement prep1 = DBCConnection.getInstance().getConnection().prepareStatement(SQLPrep, Statement.RETURN_GENERATED_KEYS);
            prep1.setString(1, this.nom);
            prep1.setString(2, this.prenom);
            prep1.executeUpdate();

            // Récupération de l'id auto-incrémenté généré par MySQL
            ResultSet rs = prep1.getGeneratedKeys();
                if (rs.next()) {
                    this.id = rs.getInt(1);
                }

        } else {
            // Personne déjà existante -> UPDATE sur son id
            String SQLPrepU = "UPDATE Personne SET nom = ?, prenom = ? WHERE id = ?";
            PreparedStatement prep2 = DBCConnection.getInstance().getConnection().prepareStatement(SQLPrepU);
            prep2.setString(1, this.nom);
            prep2.setString(2, this.prenom);
            prep2.setInt(3, this.id);
            prep2.executeUpdate();
        }
    }


    public static Personne findById(int id) throws SQLException {
        Personne personne = null;

        System.out.println("***** AFFICHE PERSONNE ***** ");
        String SQLPrep = "SELECT * FROM Personne WHERE id=?;";
        PreparedStatement prep1 = DBCConnection.getInstance().getConnection().prepareStatement(SQLPrep);
        prep1.setInt(1, id);
        prep1.execute();
        ResultSet rs = prep1.getResultSet();
        // s'il y a un resultat
        if (rs.next()) {
            String nom = rs.getString("nom");
            String prenom = rs.getString("prenom");
            personne = new Personne(prenom, nom);
            personne.setId(id);

        }
        return personne;
    }

     public static Personne findByName(String nom_para) throws SQLException {
        Personne personne = null;
        String SQLPrep = "SELECT * FROM Personne WHERE nom=?;";
        PreparedStatement prep1 = DBCConnection.getInstance().getConnection().prepareStatement(SQLPrep);
        prep1.setString(1, nom_para);
        prep1.execute();
        ResultSet rs = prep1.getResultSet();
        // s'il y a un resultat
        if (rs.next()) {
            int id = rs.getInt("id");
            String nom = rs.getString("nom");
            String prenom = rs.getString("prenom");
            personne = new Personne(prenom, nom);
            personne.setId(id);

        }
        return personne;
    }
}
