package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * DAO class for loading the photo of a user from the database.
 */
public class LoadUserPhotoDAO extends AbstractDAO<User> {

    // SQL statement to retrieve the photo and media type of a user
    private static final String STATEMENT_USER_PERSONAL_INFO = "SELECT u.photo, u.photoMediaType " +
            "FROM comXchange.appUser u " +
            "WHERE u.ID = ?";

    private final int id; // User ID

    /**
     * Constructs a new LoadUserPhotoDAO object with the given connection and user ID.
     *
     * @param con The database connection.
     * @param id  The ID of the user whose photo is to be loaded.
     */
    public LoadUserPhotoDAO(final Connection con, final int id) {
        super(con);
        this.id = id;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt = null;
        ResultSet rs = null;
        User user = null; // User object to hold the loaded user

        try {
            // Prepare statement to execute the SQL query
            stmnt = con.prepareStatement(STATEMENT_USER_PERSONAL_INFO);
            stmnt.setInt(1, id);

            // Execute the query and retrieve the result set
            rs = stmnt.executeQuery();

            // Check if the result set contains any rows
            if (rs.next()) {
                // Create a new User object with the loaded photo data
                user = new User(id, null, null, null,
                        null, null, null, null, null,
                        null, rs.getBytes("photo"), rs.getString("photoMediaType"), Integer.MIN_VALUE, Integer.MIN_VALUE);
                LOGGER.info("User successfully found - ID: " + user.getId());
            }
        } finally {
            // Close the result set and prepared statement
            if (rs != null) {
                rs.close();
            }
            if (stmnt != null) {
                stmnt.close();
            }
            // Close the database connection
            con.close();
        }

        // Set the output parameter to the loaded user
        this.outputParam = user;
    }
}



