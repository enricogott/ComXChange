package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Class to get the final status of the requests that have been accepted related to a specific comic.
 * The lender can see the final status: completed or failed, and the username of the borrower. He can also review the exchange.
 **/
public class GetFinishedExchangesAsLenderDAO extends AbstractDAO<ArrayList<Negotiation>> {

    /**
     * SQL query to retrieve finished exchanges related to a specific comic.
     */
    private static final String GET_FINISHED_EXCHANGES = "SELECT borrower.username AS borrower_username, n.ID AS ID_negotiation, " +
            "n.approval_status, n.comic_delivery, n.delivery_ack, n.exchange_completed, n.lender_review " +
            "FROM comXchange.appUser borrower JOIN comXchange.negotiation n ON n.borrower = borrower.ID " +
            "WHERE n.lender = ? AND n.comic = ? AND (n.approval_status is false or (n.approval_status is true and (n.exchange_completed is not NULL OR n.comic_delivery is FALSE OR n.delivery_ack is FALSE)));";

    private final int id_comic;
    private final int id_lender;

    /**
     * Constructs a new GetFinishedExchangesAsLenderDAO.
     *
     * @param con    The database connection.
     * @param comic  The ID of the comic for which to retrieve finished exchanges.
     * @param lender The ID of the lender.
     */
    public GetFinishedExchangesAsLenderDAO(final Connection con, final int comic, final int lender) {
        super(con);
        this.id_comic = comic;
        this.id_lender = lender;
    }

    /**
     * Retrieves finished exchanges related to the specified comic and lender from the database
     * and populates the outputParam with the results.
     *
     * @throws SQLException if a database access error occurs.
     */
    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement stmnt = null;
        ResultSet rs = null;
        ArrayList<Negotiation> exchanges = new ArrayList<>();
        try {
            // Prepare and execute the SQL query to retrieve finished exchanges
            stmnt = con.prepareStatement(GET_FINISHED_EXCHANGES);
            stmnt.setInt(1, id_lender);
            stmnt.setInt(2, id_comic);
            rs = stmnt.executeQuery();

            // Process each row of the result set
            while (rs.next()) {
                // Create a User object for the borrower
                User borrower = new User(rs.getString("borrower_username"));

                // Create a Negotiation object for the finished exchange
                Negotiation neg = new Negotiation(
                        rs.getInt("ID_negotiation"),
                        borrower,
                        null,
                        rs.getObject("approval_status", Boolean.class),
                        null,
                        rs.getObject("comic_delivery", Boolean.class),
                        rs.getObject("delivery_ack", Boolean.class),
                        rs.getObject("exchange_completed", Boolean.class),
                        Integer.MIN_VALUE,
                        Integer.MIN_VALUE,
                        rs.getObject("lender_review", Integer.class),
                        false,
                        false,
                        null);
                exchanges.add(neg); // Add the negotiation to the ArrayList
            }
            LOGGER.info("{} exchanges completed, successfully or not.", exchanges.size()); // Log the number of finished exchanges
        } finally {
            // Close result set and statement
            if (rs != null) {
                rs.close();
            }
            if (stmnt != null) {
                stmnt.close();
            }
        }
        this.outputParam = exchanges; // Set the output parameter to the list of finished exchanges
    }
}

