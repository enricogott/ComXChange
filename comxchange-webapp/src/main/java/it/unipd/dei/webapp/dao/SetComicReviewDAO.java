package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object (DAO) responsible for setting the review of a comic from the borrower-side
 * when the exchange is successfully completed.
 *
 * NB: A comic can't be reviewed if the exchange has not been successfully completed: if the borrower has not received it,
 * he can't read it; if he hasn't given it back, he can't review neither the comic nor the lender.
 */
public class SetComicReviewDAO extends AbstractDAO{
    // SQL statement to review the comic in the negotiation
    private static final String STATEMENT_REVIEW_COMIC = "UPDATE comXchange.negotiation n SET comic_review = ? WHERE n.ID = ? " +
                                                                 "AND n.exchange_completed is TRUE;";
    // SQL statement to compute the new score of the comic
    private static final String STATEMENT_GET_ACTUAL_SCORE = "    SELECT ((SUM(n.comic_review) + ?)/ COUNT(*)) AS new_score" +
                                                            "    FROM comXchange.negotiation n" +
                                                            "    WHERE c.ID = (SELECT neg.comic FROM comXchange.negotiation neg WHERE neg.ID = ?) AND n.exchange_completed is TRUE;";
    // SQL statement to update the score of the comic
    private static final String STATEMENT_UPDATE_COMIC_SCORE = "UPDATE comXchange.comic c SET c.score = ?" +
            " WHERE c.ID = (SELECT neg.comic FROM comXchange.negotiation neg WHERE neg.ID = ?); " +
            "AND n.exchange_completed is TRUE;";

    // ID of the negotiation
    private final int id_negotiation;

    // Score given by the borrower as the review
    private final int review_score;

    /**
     * Constructs a SetComicReviewDAO object with the given parameters.
     *
     * @param con          The database connection
     * @param id_neg       The ID of the negotiation
     * @param score        The score given by the borrower as the review
     * @throws SQLException    If a SQL exception occurs
     */

    public SetComicReviewDAO(final Connection con, final int id_neg, final int score) throws SQLException {
        super(con);
        con.setAutoCommit(false);  // Set auto-commit  false to handle transaction manually
        this.id_negotiation = id_neg;
        this.review_score = score;
    }

    /**
     * Executes the logic to set the review of the comic from the borrower-side and update the comic's score.
     */

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt_assign_review = null;
        PreparedStatement stmnt_compute_score = null;
        ResultSet rs = null;
        PreparedStatement stmnt_update_score = null;
        int new_score = 0;

        try {
            // Assign the review score to the comic in the negotiation
            stmnt_assign_review = con.prepareStatement(STATEMENT_REVIEW_COMIC);
            stmnt_assign_review.setInt(1, review_score);
            stmnt_assign_review.setInt(2, id_negotiation);
            stmnt_assign_review.execute();
            LOGGER.info("In negotiation {}  comic's reviewed with score = {}", id_negotiation, review_score);
            // Compute the new score of the comic based on all reviews
            stmnt_compute_score = con.prepareStatement(STATEMENT_GET_ACTUAL_SCORE);
            stmnt_compute_score.setInt(1,review_score);
            stmnt_compute_score.setInt(2, id_negotiation);
            rs = stmnt_compute_score.executeQuery();
            if (rs.next()) {
                new_score = rs.getInt("new_score");
                LOGGER.info("The new score of the comic of negotiation {} has been computed ", id_negotiation);
            } else {
                LOGGER.warn("The new score of the comic of negotiation {} has NOT been computed ", id_negotiation);
            }

            // Update the score of the comic with the new computed score
            stmnt_update_score = con.prepareStatement(STATEMENT_UPDATE_COMIC_SCORE);
            stmnt_update_score.setInt(1, new_score);
            stmnt_update_score.setInt(2, id_negotiation);
            stmnt_update_score.execute();
            LOGGER.info("The score of the comic of negotiation {} has been updated ", id_negotiation);

            con.commit();  // Commit transaction if successful
        } catch(SQLException e){

            con.rollback();     // If something wrong happens, rollback changes
            throw e;            // And pass the exception to upper caller
        }
        finally {

            // Close resources
            con.setAutoCommit(true);
            if (stmnt_assign_review != null) {
                stmnt_assign_review.close();
            }
            if (stmnt_compute_score != null) {
                stmnt_compute_score.close();
            }
            if (stmnt_update_score != null) {
                stmnt_update_score.close();
            }
            if (rs != null) {
                rs.close();
            }
        }
    }
}
