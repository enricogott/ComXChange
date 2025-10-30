package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.User;

import java.sql.*;

/**
 * DAO class for reviewing the exchange as a borrower (from the borrower's side) when the exchange is finished
 * successfully completed, or when it fails due to the lender. In the latter case, the borrower can give a negative
 * review to the lender if the comic hasn't been delivered but the lender has declared otherwise.
 */
public class ReviewAsBorrowerDAO extends AbstractDAO{

    // SQL statement to update the review as a borrower
    private static final String STATEMENT_REVIEW_AS_BORROWER = "UPDATE comXchange.negotiation n SET borrower_review = ? , comic_review = ? WHERE n.ID = ? " +
            "AND (n.exchange_completed=true OR n.delivery_ack=false) RETURNING *;";
    private final int id_negotiation;  // Negotiation ID
    private final Integer score_for_lender;  // Score given to the lender by the borrower

    private final Integer score_for_comic;  // Score given to the comic by the borrower

    /**
     * Constructs a new ReviewAsBorrowerDAO object with the given connection, negotiation ID, lender score, and comic score.
     *
     * @param con             The database connection.
     * @param id_neg          The ID of the negotiation.
     * @param score_lender    The score given to the lender by the borrower.
     * @param score_comic     The score given to the comic by the borrower.
     * @throws SQLException   If a SQL exception occurs.
     */
    public ReviewAsBorrowerDAO(final Connection con, final int id_neg, final Integer score_lender, final Integer score_comic) throws SQLException {
        super(con);
        this.id_negotiation = id_neg;
        this.score_for_lender = score_lender;
        this.score_for_comic = score_comic;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt_assign_review = null;
        Negotiation n = null;
        ResultSet neg_data = null;

        try {
            // Prepare statement to execute the SQL query
            stmnt_assign_review = con.prepareStatement(STATEMENT_REVIEW_AS_BORROWER);
            // Set the lender score parameter in the SQL statement
            if(score_for_lender==null){
                stmnt_assign_review.setNull(1, Types.INTEGER);
            }
            else{
            stmnt_assign_review.setInt(1,  score_for_lender);}
            // Set the comic score parameter in the SQL statement
            if(score_for_comic==null){
                stmnt_assign_review.setNull(2, Types.INTEGER);
            }
            else{
            stmnt_assign_review.setInt(2, score_for_comic);}
            // Set the negotiation ID parameter in the SQL statement
            stmnt_assign_review.setInt(3, id_negotiation);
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
            LOGGER.info("In negotiation %d  the borrower has given a score for lender = %d and a score for comic = %d", id_negotiation, score_for_lender, score_for_comic);
        } finally {
            // Close the prepared statement
            if (stmnt_assign_review != null) {
                stmnt_assign_review.close();
            }
        }
        this.outputParam = n;
    }
}
