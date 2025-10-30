package it.unipd.dei.webapp.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO (Data Access Object) class to retrieve the ID of a user by their username from the database.
 * This class fetches the ID of the user associated with the specified username.
 */
public class GetUserIDbyUsernameDAO extends AbstractDAO<Integer> {

    // SQL query to retrieve user ID by username
    private static final String GET_USERID = "SELECT ID FROM comXchange.appUser WHERE username = ?";

    private String username;

    /**
     * Constructs a new GetUserIDbyUsernameDAO object.
     *
     * @param con      The database connection.
     * @param username The username for which to retrieve the user ID.
     */
    public GetUserIDbyUsernameDAO(final Connection con, final String username) {
        super(con);
        this.username = username;
    }

    /**
     * Retrieves the user ID from the database based on the specified username.
     *
     * @throws SQLException if a database access error occurs.
     */
    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement stmnt = null;
        ResultSet rs = null;
        int userID = Integer.MIN_VALUE; // Variable to store the user ID

        try {
            // Execute the SQL query to retrieve user ID
            stmnt = con.prepareStatement(GET_USERID);
            stmnt.setString(1, username);
            rs = stmnt.executeQuery();

            // If a user with the specified username is found, retrieve their ID
            if (rs.next()) {
                userID = rs.getInt(1);
                LOGGER.info("UserID found.");
            }

        } finally {
            // Close resources
            if (rs != null) {
                rs.close();
            }
            if (stmnt != null) {
                stmnt.close();
            }
        }
        // Set the output parameter to the retrieved user ID
        this.outputParam = userID;
    }
}

