package it.unipd.dei.webapp.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO (Data Access Object) class to retrieve the penalty counter for a user from the database.
 */
public class GetPenaltyCounterDAO extends AbstractDAO<Integer> {

    // SQL statement to retrieve the penalty counter for a user
    private static final String STATEMENT_PENALTY_COUNTER = "SELECT u.penalty_counter FROM comXchange.appuser u  WHERE u.id = ?;";

    // User ID for whom the penalty counter is being retrieved
    private final int user;

    /**
     * Constructor for GetPenaltyCounterDAO.
     * @param con The database connection.
     * @param user The ID of the user whose penalty counter is to be retrieved.
     */
    public GetPenaltyCounterDAO(final Connection con, final int user) {
        super(con);
        this.user = user;
    }

    /**
     * Retrieves the penalty counter for the specified user from the database.
     * @throws SQLException if a database access error occurs.
     */
    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement stmnt = null;
        ResultSet rs = null;
        int counter = Integer.MIN_VALUE; // Initialize the counter with a default value

        try {
            // Prepare the SQL statement
            stmnt = con.prepareStatement(STATEMENT_PENALTY_COUNTER);
            stmnt.setInt(1, user); // Set the user ID parameter

            // Execute the query
            rs = stmnt.executeQuery();

            // Check if a result is obtained
            if (rs.next()) {
                // Retrieve the penalty counter from the result set
                counter = rs.getInt("penalty_counter");
                // Log the penalty counter
                LOGGER.info("penalty counter = {}", counter);
            } else {
                // Log a warning if no penalty counter is found for the user
                LOGGER.warn("No penalty counter found for user {}", user);
            }

            // Log the penalty counter (whether found or default)
            LOGGER.info("penalty counter = {}", counter);

        } finally {
            // Close the result set and prepared statement
            if (rs != null) {
                rs.close();
            }

            if (stmnt != null) {
                stmnt.close();
            }
        }

        // Set the output parameter to the retrieved penalty counter
        this.outputParam = counter;
    }
}

