package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.User;

import java.sql.*;

/**
 * DAO class for reviewing the exchange as a lender (from the lender's side) when the exchange is finished
 * successfully completed, or when it fails due to the borrower. In the latter case, the lender can give a negative
 * review to the borrower if the comic hasn't been returned but the borrower has declared otherwise.
 */
public class ReviewAsLenderDAO extends AbstractDAO{

    // SQL statement to update the review as a lender
    private static final String STATEMENT_REVIEW_AS_LENDER = "UPDATE comXchange.negotiation n SET lender_review = ? WHERE n.ID = ? " +
            "AND (n.exchange_completed is not NULL) RETURNING *;";
    private final int id_negotiation; // Negotiation ID
    private final Integer review_as_lender;  // Score given by the lender

    /**
     * Constructs a new ReviewAsLenderDAO object with the given connection, negotiation ID, and lender review.
     *
     * @param con             The database connection.
     * @param id_neg          The ID of the negotiation.
     * @param review          The review given by the lender.
     * @throws SQLException   If a SQL exception occurs.
     */
    public ReviewAsLenderDAO(final Connection con, final int id_neg, final Integer review) throws SQLException {
        super(con);
        this.id_negotiation = id_neg;
        this.review_as_lender = review;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt_assign_review = null;
        Negotiation n=null;
        ResultSet neg_data = null;

        try {
            // Prepare statement to execute the SQL query
            stmnt_assign_review = con.prepareStatement(STATEMENT_REVIEW_AS_LENDER);
            // Set the lender review parameter in the SQL statement
            stmnt_assign_review.setInt( 1,review_as_lender);
            // Set the negotiation ID parameter in the SQL statement
            stmnt_assign_review.setInt(2, id_negotiation);
            // Execute the SQL query to update the review
            neg_data = stmnt_assign_review.executeQuery();
            if (neg_data.next()) {
                int neg_id = neg_data.getInt("id");
                int comic = neg_data.getInt("comic");
                int  lender = neg_data.getInt("lender");
                int borrower = neg_data.getInt("borrower");
                Boolean approval_status =  neg_data.getObject("approval_status", Boolean.class);
                Timestamp sendtime = neg_data.getTimestamp("sending_time");
                Boolean comic_delivery = neg_data.getObject("comic_delivery", Boolean.class);
                Boolean delivery_ack = neg_data.getObject("delivery_ack", Boolean.class);
                Boolean exchange_completed = neg_data.getObject("exchange_completed", Boolean.class);
                n = new Negotiation(neg_id, new User(borrower), new User(lender), approval_status, sendtime, comic_delivery, delivery_ack, exchange_completed, null, null, null, false, false, new Comic(comic));
            }

            LOGGER.info("In negotiation" + id_negotiation + "the lender has given a score = " + review_as_lender);
        } finally {
            // Close the prepared statement
            if (stmnt_assign_review != null) {
                stmnt_assign_review.close();
            }
        }
        this.outputParam = n;
    }
}
