package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

/**
 * DAO class for retrieving the reputations of a user by their ID from the database.
 */
public class GetUserReputationsDAO extends AbstractDAO<ArrayList<Double>> {

    // SQL statement to retrieve user reputations by ID
    private static final String STATEMENT_REPUTATIONS = "WITH reputations AS (" +
            " SELECT rb.user_id as user_id, reputation_as_borrower, reputation_as_lender FROM " +
            "(SELECT n.borrower AS user_id, COALESCE(AVG(n.borrower_review)::double precision) AS reputation_as_borrower" +
            " FROM comXchange.negotiation n " +
            "WHERE n.borrower_review IS NOT NULL " +
            "GROUP BY n.borrower) AS rb FULL JOIN " +
            "(SELECT n.lender AS user_id, COALESCE(AVG(n.borrower_review)::double precision) AS reputation_as_lender" +
            " FROM comXchange.negotiation n " +
            "WHERE n.lender_review IS NOT NULL GROUP BY n.lender) AS rl " +
            "ON rb.user_id = rl.user_id) " +
            "SELECT r.reputation_as_borrower, r.reputation_as_lender " +
            "FROM reputations r " +
            "WHERE r.user_id = ?;";

    private final int id_user; // User ID

    /**
     * Constructs a new GetUserReputationsDAO object with the given connection and user ID.
     *
     * @param con The database connection.
     * @param id  The ID of the user whose reputations are to be retrieved.
     */
    public GetUserReputationsDAO(final Connection con, final int id) {
        super(con);
        this.id_user = id;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement get_reputations = null;
        ResultSet rs = null;
        ArrayList<Double> reputations = new ArrayList<>(); // List to hold user reputations

        try {
            // Prepare statement to execute the SQL query
            get_reputations = con.prepareStatement(STATEMENT_REPUTATIONS);
            get_reputations.setInt(1, id_user);

            // Execute the query and retrieve the result set
            rs = get_reputations.executeQuery();

            if (rs.next()) {
                // Get borrower and lender reputations from the result set
                Double borrowerReputation = rs.getObject("reputation_as_borrower", Double.class);
                Double lenderReputation = rs.getObject("reputation_as_lender", Double.class);

                // Check if borrower reputation is null
                if (borrowerReputation == null) {
                    // If null, add -1.0 to represent no reviews
                    reputations.add(-1.0);
                    LOGGER.info("Current user has no reviews as borrower");
                } else {
                    // Otherwise, add the borrower reputation
                    reputations.add(borrowerReputation);
                    LOGGER.info("Current user has reviews as borrower");
                }

                // Check if lender reputation is null
                if (lenderReputation == null) {
                    // If null, add -1.0 to represent no reviews
                    reputations.add(-1.0);
                    LOGGER.info("Current user has no reviews as lender");
                } else {
                    // Otherwise, add the lender reputation
                    reputations.add(lenderReputation);
                    LOGGER.info("Current user has reviews as lender");
                }
            } else {
                // If no rows in the result set, add -1.0 for both values
                reputations.add(-1.0);
                reputations.add(-1.0);
                LOGGER.warn("No reputation computed for user {}", id_user);
            }
        } finally {
            // Close the result set and prepared statement
            if (rs != null) {
                rs.close();
            }
            if (get_reputations != null) {
                get_reputations.close();
            }
            // Close the database connection
            con.close();
        }
        // Set the output parameter to the list of reputations
        this.outputParam = reputations;
    }
}
