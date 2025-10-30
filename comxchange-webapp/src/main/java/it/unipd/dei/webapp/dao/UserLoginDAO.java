package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Data Access Object for user login authentication.
 */

public class UserLoginDAO extends AbstractDAO<User> {

    // SQL statement for user login
    private static final String STATEMENT_LOGIN = "SELECT username, psw FROM comXchange.appUser WHERE username=? AND psw=md5(?);";

    private final User user; // User attempting to log in

    /**
     * Constructs a UserLoginDAO object.
     *
     * @param con  The database connection
     * @param user The user attempting to log in
     */

    public UserLoginDAO(final Connection con, final User user) {
        super(con);
        this.user = user;
    }

    /**
     * Performs the user login authentication in the database.
     *
     * @throws Exception if any error occurs during the database access
     */

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt = null;
        ResultSet rs = null;
        // the results of the search
        User user_new = null;  // Stores the logged-in user
        try {
            // Prepare the SQL statement
            stmnt = con.prepareStatement(STATEMENT_LOGIN);
            // Set parameters for the SQL statement
            stmnt.setString(1, user.getUsername());
            stmnt.setString(2, user.getPassword());
            // Execute the SQL statement
            rs = stmnt.executeQuery();

            // Check if a matching user is found
            if (rs.next()) {
                // If found, create a new User object with the username
                user_new = new User(user.getUsername(), rs.getString(2));
                // Log the successful login attempt
                LOGGER.info("user logged in {}.", user_new.getUsername());

            } else {
                // If no matching user is found, log an error
                LOGGER.error("error logging in the user {}", user.getUsername());

            }

//            return null;


        } finally {
            // Close the ResultSet and PreparedStatement
            if (rs != null) {
                rs.close();
            }

            if (stmnt != null) {
                stmnt.close();
            }

        }
        // Store the logged-in user in the output parameter
        this.outputParam = user_new;

    }
}