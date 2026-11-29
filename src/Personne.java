import activeRecord.DBCConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class Personne {
    int id;
    String nom;
    String prenom;

    public Personne(String prenom, String nom) {
        this.prenom = prenom;
        this.nom = nom;
        this.id =-1;
    }

    public void setId(int id) {
        this.id = id;
    }

    public ArrayList<Personne> findALL() throws SQLException {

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
            Personne personne = new Personne(nom, prenom);
            personne.setId(id);
            listes_personnes.add(personne);

        }

        return listes_personnes;
    }

    public Personne findById(int id) throws SQLException {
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
            personne = new Personne(nom, prenom);
            personne.setId(id);

        }
        return personne;
    }

    public Personne findByName(String nom){
        Personne personne = null;
        String SQLPrep = "SELECT * FROM Personne WHERE nom=?;";
        PreparedStatement prep1 = DBCConnection.getInstance().getConnection().prepareStatement(SQLPrep);
        prep1.setInt(1, id);
        prep1.execute();
        ResultSet rs = prep1.getResultSet();
        // s'il y a un resultat
        if (rs.next()) {
            String nom = rs.getString("nom");
            String prenom = rs.getString("prenom");
            personne = new Personne(nom, prenom);
            personne.setId(id);

        }
        return personne;
    }
}
