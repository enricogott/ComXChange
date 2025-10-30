package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * DAO (Data Access Object) class to retrieve the users involved in a negotiation by their roles (lender and borrower).
 * This class fetches the details of the lender and borrower based on the negotiation ID.
 */
public class GetUserByNegotiationDAO extends AbstractDAO<Map<String, User>> {

    // SQL statement to retrieve lender details by negotiation ID
    private static final String STATEMENT_LENDER = "SELECT a.* FROM comXchange.negotiation n JOIN comXchange.appuser a ON n.lender = a.id WHERE n.id= ?;";

    // SQL statement to retrieve borrower details by negotiation ID
    private static final String STATEMENT_BORROWER = "SELECT a.* FROM comXchange.negotiation n JOIN comXchange.appuser a ON n.borrower = a.id WHERE n.id= ?;";

    private final int id_negotiation;

    /**
     * Constructs a new GetUserByNegotiationDAO object.
     *
     * @param con The database connection.
     * @param id  The ID of the negotiation.
     */
    public GetUserByNegotiationDAO(final Connection con, final int id) {
        super(con);
        this.id_negotiation = id;
    }

    /**
     * Retrieves the lender and borrower involved in the negotiation from the database.
     *
     * @throws SQLException if a database access error occurs.
     */
    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement stmnt = null;
        ResultSet rs = null, rs1 = null;
        User lender = null;
        User borrower = null;
        Map<String, User> users = new HashMap<>();

        try {
            // Execute query to retrieve lender details
            stmnt = con.prepareStatement(STATEMENT_LENDER);
            stmnt.setInt(1, id_negotiation);
            rs = stmnt.executeQuery();

            // Execute query to retrieve borrower details
            stmnt = con.prepareStatement(STATEMENT_BORROWER);
            stmnt.setInt(1, id_negotiation);
            rs1 = stmnt.executeQuery();

            // Map lender details to User object
            if (rs.next()) {
                lender = mapToUser(rs);
            }

            // Map borrower details to User object
            if (rs1.next()) {
                borrower = mapToUser(rs1);
            }

            // Put lender and borrower in a map
            users.put("lender", lender);
            users.put("borrower", borrower);

        } finally {
            // Close resources
            if (rs != null) {
                rs.close();
            }
            if (rs1 != null) {
                rs1.close();
            }
            if (stmnt != null) {
                stmnt.close();
            }
            con.close();
        }

        // Set the output parameter to the map of users
        this.outputParam = users;
    }

    /**
     * Maps the ResultSet to a User object.
     *
     * @param rs The ResultSet containing user details.
     * @return User object with mapped details.
     * @throws SQLException if a database access error occurs.
     */
    private User mapToUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("surname"),
                rs.getString("username"),
                null,
                rs.getString("province"),
                rs.getString("city"),
                rs.getString("cap"),
                rs.getString("mail"),
                rs.getString("phone"),
                rs.getBytes("photo"),
                rs.getString("photoMediaType"),
                6,
                0
        );
    }
}