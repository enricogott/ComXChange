package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) class to retrieve the requests received by a user for a specific comic,
 * which have not been rejected and are awaiting response or have been accepted.
 * The user can view details such as the borrower's username, the time the request was received,
 * and has options to reject the request or manage the exchange if accepted.
 */
public class GetRequestsReceivedDAO extends AbstractDAO<ArrayList<Negotiation>> {

    // SQL query to retrieve the requests received by a user for a specific comic
    private static final String GET_REQUESTS_RECEIVED = "SELECT borrower.username AS borrower_username, borrower.id as borrower_id, " +
            "n.ID as ID_negotiation, n.sending_time, n.approval_status, n.comic_delivery, " +
            "n.delivery_ack, n.exchange_completed " +
            "FROM comXchange.appUser borrower JOIN comXchange.negotiation n ON n.borrower = borrower.ID " +
            "WHERE n.lender = ? AND n.comic = ? AND n.approval_status is not FALSE " +
            "AND (n.exchange_completed is NULL and n.comic_delivery is not FALSE and n.delivery_ack is not FALSE);";

    // ID of the comic
    private final int id_comic;
    // ID of the lender
    private final int id_lender;

    /**
     * Constructor for GetRequestsReceivedDAO.
     * @param con The database connection.
     * @param comic The ID of the comic for which requests are to be retrieved.
     * @param lender The ID of the lender who received the requests.
     */
    public GetRequestsReceivedDAO(final Connection con, final int comic, final int lender) {
        super(con);
        this.id_comic = comic;
        this.id_lender = lender;
    }

    /**
     * Retrieves the requests received by a user for a specific comic from the database.
     * @throws SQLException if a database access error occurs.
     */
    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement stmnt = null;
        ResultSet rs = null;
        ArrayList<Negotiation> requests_received = new ArrayList<>();

        try {
            LOGGER.info("Trying to retrieve the requests related to comic {} of user {}", id_comic, id_lender);
            stmnt = con.prepareStatement(GET_REQUESTS_RECEIVED);
            stmnt.setInt(1, id_lender);
            stmnt.setInt(2, id_comic);
            rs = stmnt.executeQuery();

            // Iterate through the result set and create Negotiation objects for each request received
            while (rs.next()) {
                User borrower = new User(rs.getInt("borrower_id"),rs.getString("borrower_username"));
                Negotiation req = new Negotiation(
                        rs.getInt("ID_negotiation"),
                        borrower,
                        new User(id_lender),
                        rs.getObject("approval_status", Boolean.class),
                        rs.getTimestamp("sending_time"),
                        rs.getObject("comic_delivery", Boolean.class),
                        rs.getObject("delivery_ack", Boolean.class),
                        rs.getObject("exchange_completed", Boolean.class),
                        Integer.MIN_VALUE,
                        Integer.MIN_VALUE,
                        Integer.MIN_VALUE,
                        false,
                        false,
                        new Comic(id_comic));
                requests_received.add(req);
            }
            LOGGER.info("{} requests received.", requests_received.size());
        } finally {
            // Close the result set and prepared statement
            if (rs != null) {
                rs.close();
            }

            if (stmnt != null) {
                stmnt.close();
            }
        }

        // Set the output parameter to the list of requests received
        this.outputParam = requests_received;
    }
}

