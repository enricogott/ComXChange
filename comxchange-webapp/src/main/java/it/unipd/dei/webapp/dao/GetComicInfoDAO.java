package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Image;
import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

/**
 * DAO (Data Access Object) class for retrieving information about a comic from the database.
 * This class extends AbstractDAO and provides functionality to fetch details of a comic including
 * its basic information, associated images, and the user who added it.
 *
 * @author comXchange Group
 * @version 1.0
 * @since 1.0
 */

public class GetComicInfoDAO extends AbstractDAO<Comic>{

    private static final String STATEMENT_COMIC_INFO = "SELECT c.ID, c.isbn, c.title, c.collection, c.category, c.publishing_house, c.publishing_year, c.comic_number, c.score, c.visible, c.on_loan, c.wear_state, c.appuser, u.username, u.photo as user_photo, u.photoMediaType as user_media_type, u.province, u.city" +
            "  from comXchange.comic c " +
            "JOIN comXchange.appUser u ON c.appUser = u.ID " +
            "where c.visible = TRUE AND c.id = ?;";
    private static final String STATEMENT_COMIC_ALBUM = "SELECT * from comXchange.comicImage c where c.comic = ?;";

    private final int id; // Unique identifier for the comic

    /**
     * Constructs a new GetComicInfoDAO with the specified database connection and comic ID.
     *
     * @param con The database connection to be used.
     * @param id  The unique identifier of the comic.
     */
    public GetComicInfoDAO(final Connection con, final int id) {
        super(con);
        this.id = id;
    }

    /**
     * Retrieves information about the comic from the database and populates a Comic object.
     *
     * @throws Exception if an error occurs during database access.
     */
    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt = null;
        PreparedStatement stmnt1 = null;
        ResultSet rs = null;
        ResultSet rs1 = null;
        Comic comic = null; // The Comic object to be populated
        ArrayList<Image> images = new ArrayList<>(); // List to store images associated with the comic

        User user; // User object associated with the comic

        try {
            // Retrieve basic comic information
            stmnt = con.prepareStatement(STATEMENT_COMIC_INFO);
            stmnt.setInt(1, id);
            rs = stmnt.executeQuery();

            if (rs.next()) {
                // Retrieve user information
                user = new User(rs.getInt("appUser"), null, null,rs.getString("username"),null,rs.getString("province"),rs.getString("city"),null,null,null, rs.getBytes("user_photo"), rs.getString("user_media_type"), Integer.MIN_VALUE, Integer.MIN_VALUE);

                // Retrieve images associated with the comic
                stmnt = con.prepareStatement(STATEMENT_COMIC_ALBUM);
                stmnt.setInt(1, id);
                rs1 = stmnt.executeQuery();
                while (rs1.next()) {
                    Image img = new Image(rs1.getInt("ID"), rs1.getBytes("photo"), rs1.getString("photoMediaType"));
                    images.add(img);
                }

                // Create Comic object with retrieved information
                comic = new Comic(rs.getInt("ID"), rs.getString("ISBN"), rs.getString("title"),
                        rs.getString("publishing_house"), rs.getInt("publishing_year"), rs.getString("collection"),
                        rs.getInt("comic_number"), rs.getObject("score", Double.class), rs.getBoolean("visible"),
                        rs.getString("wear_state"), rs.getString("category"), rs.getBoolean("on_loan"), images,
                        user);
            }

        } finally {
            // Close result sets and statements to free up resources
            if (rs != null) {
                rs.close();
            }
            if (rs1 != null) {
                rs1.close();
            }
            if (stmnt != null) {
                stmnt.close();
            }
            if (stmnt1 != null) {
                stmnt1.close();
            }
            con.close(); // Close the database connection
        }

        // Set the output parameter to the populated Comic object
        this.outputParam = comic;
    }
}
