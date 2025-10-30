package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;


/**
 * Data Access Object for updating user information in the database.
 */
public class RemoveUserImageDAO extends AbstractDAO {

    // SQL statement for updating user information

    private static final String STATEMENT_REMOVE_IMG = "UPDATE comXchange.appUser SET photo = null, photomediatype = null WHERE id = ?";

    private final User user;  // User object to be updated
    private final int id;  // ID of the user to be updated


    /**
     * Constructs an UpdateUserDAO object.
     *
     * @param con  The database connection
     * @param user The user object with updated information
     * @param id   The ID of the user to be updated
     */
    public RemoveUserImageDAO(final Connection con, final User user, final int id) {
        super(con);
        this.user = user;
        this.id=id;
    }

    /**
     * Performs the update operation in the database.
     *
     * @throws Exception if any error occurs during the database access
     */
    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt = null;


        try {
            // Prepare the SQL statement
            stmnt = con.prepareStatement(STATEMENT_REMOVE_IMG);

            stmnt.setInt(1, id);

            // Execute the SQL statement
            stmnt.execute();
            // Log the successful update
            LOGGER.info("User {} information updated but no photo update.", user.getId());

        } finally {
            // Close the PreparedStatement
            if (stmnt != null) {
                stmnt.close();
            }

        }
    }
}
