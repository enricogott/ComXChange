package it.unipd.dei.webapp.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * DAO (Data Access Object) class to check the existence of a user in the database by their username.
 * This class checks if a user with the specified username exists in the database.
 */

public class GetUserExistenceDAO extends AbstractDAO<Boolean>{

    // SQL statement to check user existence by username
    private static final String STATEMENT_user_EXISTENCE = "SELECT id, username, mail, psw, name,surname, province, city from comXchange.appUser where username = ?;";


    private final String username;

    /**
     * Constructs a new GetUserExistenceDAO object.
     *
     * @param con      The database connection.
     * @param username The username to check for existence.
     */

    public GetUserExistenceDAO(final Connection con, final String username) {
        super(con);
        this.username = username;
    }


    /**
     * Checks the existence of the user in the database by their username.
     *
     * @throws Exception if a database access error occurs.
     */

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt = null;
        ResultSet rs = null;
        boolean found = false;  // Flag to indicate if the user is found


        try {
            // Execute the query to check user existence
            stmnt = con.prepareStatement(STATEMENT_user_EXISTENCE);
            stmnt.setString(1, username);

            rs = stmnt.executeQuery();
            // If a user with the specified username is found, set found flag to true
            if(rs.next()){
                found = true;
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
        // Set the output parameter to indicate whether the user exists or not
        this.outputParam = found;
    }
}
