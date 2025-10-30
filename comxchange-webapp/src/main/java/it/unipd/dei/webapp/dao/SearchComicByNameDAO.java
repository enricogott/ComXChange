package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Image;
import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class for searching comics by name in the database.
 */
public class SearchComicByNameDAO extends AbstractDAO<List<Comic>>{
    /**
     * The SQL statement to be executed
     */
    private static final String STATEMENT = "SELECT c.ID, c.title, c.collection, c.category, u.ID as user_id, u.province, u.city, u.username, c.wear_state " +
            "FROM comXchange.comic c " +
            "JOIN comXchange.appUser u ON c.appUser = u.ID" +
            " WHERE LOWER(c.title) LIKE LOWER(?) OR LOWER(c.collection) LIKE LOWER(?)";

    private static final String STATEMENT_COMIC_ALBUM = "SELECT * from comXchange.comicImage c where c.comic = ?;";


    /**
     * The string included in the title
     */
    private final String name;

    /**
     * Creates a new object for searching comics by name.
     *
     * @param con    the connection to the database.
     * @param name the name of the comic.
     */
    public SearchComicByNameDAO(final Connection con, final String name) {
        super(con);
        this.name = name;
    }

    /**
     * Performs database access to retrieve comics based on a provided name.
     * Populates an ArrayList with Comic objects containing related information.
     * @throws SQLException if a database access error occurs
     */
    @Override
    public final void doAccess() throws SQLException {
        // Initialize prepared statements and result sets
        PreparedStatement pstmt = null, im_stmnt=null;
        ResultSet rs = null, rs1=null;

        // the results of the search
        final ArrayList<Comic> comics = new ArrayList<Comic>();

        try {
            // Prepare the statement to search for comics containing the provided name
            pstmt = con.prepareStatement(STATEMENT);
            pstmt.setString(1, "%" + name + "%"); // Set name as parameter
            pstmt.setString(2, "%" + name + "%"); // Set name as parameter

            int id=Integer.MIN_VALUE;  // Initialize ID variable
            // Execute the query
            rs = pstmt.executeQuery();

            // Iterate through the result set
            while (rs.next()) {
                ArrayList<Image> images = new ArrayList<>();  // Initialize list to hold images for each comic
                // Create a User object based on the retrieved data
                User u=new User(rs.getInt("user_id"),null, null ,rs.getString("username"), null, rs.getString("province"), rs.getString("city"), null, null, null,null, null, Integer.MIN_VALUE, Integer.MIN_VALUE);
                id=rs.getInt("ID");  // Get the ID of the current comic

                // Prepare statement to retrieve images associated with the current comic
                im_stmnt = con.prepareStatement(STATEMENT_COMIC_ALBUM);
                im_stmnt.setInt(1, id);  // Set ID as parameter

                // Execute the query to retrieve images
                rs1 = im_stmnt.executeQuery();
                // Iterate through the result set of images
                while(rs1.next()){
                    // Create an Image object based on the retrieved data and add it to the list of images
                    Image img=new Image(rs1.getInt("ID"), rs1.getBytes("photo"), rs1.getString("photoMediaType"));
                    images.add(img);
                }
                // Create a Comic object based on the retrieved data and add it to the list of comics
                Comic com=new Comic(rs.getInt("ID"),rs.getString("title"),rs.getString("collection"),rs.getString("category") ,rs.getString("wear_state"), u, images);
                comics.add(com);
                // Log information about the comic
                LOGGER.info("Title: %s, Category:%s, id: %d", com.getTitle(), com.getCategory(), com.getId());
            }
            // Log the number of comics found
            LOGGER.info("Comic(s) whose title contains %s successfully listed, found %d.", name, comics.size());
        } finally {
            // Close the result set if not null
            if (rs != null) {
                rs.close();
            }
            // Close the prepared statement if not null
            if (pstmt != null) {
                pstmt.close();
            }

        }
        // Set the output parameter to the list of comics
        this.outputParam = comics;
    }

}
