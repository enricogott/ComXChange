package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
/**
 * DAO class for retrieving personal information of a user by their ID from the database.
 */
public class GetUserPersonalInfoDAO extends AbstractDAO<User>{

    // SQL statement to retrieve user personal information by ID
    private static final String STATEMENT_USER_PERSONAL_INFO = "SELECT u.username, u.psw, u.name, u.surname, u.mail, " +
            "u.province, u.city, u.cap, u.phone, u.coins_counter, u.photo, u.photoMediaType " +
            "FROM comXchange.appUser u " +
            "WHERE u.ID = ?";

    private final int id;  // User ID

    /**
     * Constructs a new GetUserPersonalInfoDAO object with the given connection and user ID.
     *
     * @param con The database connection.
     * @param id  The ID of the user whose personal information is to be retrieved.
     */
    public GetUserPersonalInfoDAO(final Connection con, final int id) {
        super(con);
        this.id = id;
    }
    @Override

    protected void doAccess() throws Exception {
        PreparedStatement stmnt = null;
        ResultSet rs = null;

        User user=null; // User object to hold retrieved personal information



        try {
            // Prepare statement to execute the SQL query
            stmnt = con.prepareStatement(STATEMENT_USER_PERSONAL_INFO);
            stmnt.setInt(1, id);
            // Execute the query and retrieve the result set
            rs = stmnt.executeQuery();


            // Check if there is a user with the given ID
            if(rs.next()){
                // Create a new User object with retrieved personal information
                user=new User(id, rs.getString("name"), rs.getString("surname"), rs.getString("username"),
                        null, rs.getString("province"), rs.getString("city"), rs.getString("cap"), rs.getString("mail"),
                        rs.getString("phone"), rs.getBytes("photo"), rs.getString("photoMediaType"), rs.getInt("coins_counter"), Integer.MIN_VALUE);
                // Log successful retrieval of user's information
                LOGGER.info("Username: %s successfully found", user.getUsername());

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
        // Set the output parameter to the retrieved User object
        this.outputParam = user;
    }
}
