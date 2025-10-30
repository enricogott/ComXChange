package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object (DAO) responsible for setting the delivery acknowledgment status as false in a negotiation.
 * If the comic delivery was acknowledged but not received by the borrower, this DAO handles the penalties for the lender.
 */

public class SetDeliveryAckStatusAsFalseDAO extends AbstractDAO {

    // SQL statement to set the delivery acknowledgment status as false
    private static final String STATEMENT_SET_ACK_STATUS = "UPDATE comXchange.negotiation n SET delivery_ack = FALSE WHERE n.ID = ? AND n.comic_delivery is TRUE RETURNING *";

    // SQL statement to set the comic as not on loan
    private static final String STATEMENT_NOT_ON_LOAN = "UPDATE comXchange.comic c SET on_loan = FALSE WHERE c.ID IN " +
            "(SELECT c.ID " +
            "FROM comXchange.comic c JOIN comXchange.negotiation n  "+
            "ON n.comic = c.ID " +
            "WHERE n.ID = ? );";

    // SQL statement to add a penalty to the lender
    private static final String STATEMENT_ADD_PENALTY = "UPDATE comXchange.negotiation n SET lender_penalty = TRUE" +
            " WHERE n.ID = ? AND n.delivery_ack is FALSE; ";

    // SQL statement to update the penalty counter of the lender
    private static final String STATEMENT_UPDATE_LENDER_PENALTY_COUNTER = "UPDATE comXchange.appUser u SET penalty_counter = penalty_counter+1" +
            " WHERE u.ID = (SELECT n.lender FROM comXchange.negotiation n WHERE n.ID = ?) returning penalty_counter ;";

    // SQL statement to reject all pending requests if the lender reaches three penalties
    private static final String STATEMENT_REJECT_ALL_PENDING_REQUESTS = "UPDATE comXchange.negotiation n SET approval_status = false " +
            " WHERE n.approval_status is null and n.lender = (SELECT this_n.lender FROM comXchange.negotiation this_n WHERE this_n.ID = ?);";

    // ID of the negotiation
    private final int id_negotiation;

    /**
     * Constructs a SetDeliveryAckStatusAsFalseDAO object with the given parameters.
     *
     * @param con          The database connection
     * @param id_neg       The ID of the negotiation
     * @throws SQLException    If a SQL exception occurs
     */

    public SetDeliveryAckStatusAsFalseDAO(final Connection con, final int id_neg) throws SQLException {
        super(con);
        con.setAutoCommit(false); // Set auto-commit  false to handle transaction manually
        this.id_negotiation = id_neg;
    }

    /**
     * Executes the logic to set the delivery acknowledgment status as false in a negotiation
     * and handle penalties for the lender if necessary.
     */

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement set_delivery_ack = null;
        PreparedStatement add_penalty = null;
        PreparedStatement update_counter = null;
        ResultSet rs=null;
        ResultSet current_pen_counter = null;
        PreparedStatement reject_all_pending = null;
        PreparedStatement not_loan_stmnt = null;

        Negotiation n=null;

        try {
            // Set the delivery acknowledgment status as false
            set_delivery_ack = con.prepareStatement(STATEMENT_SET_ACK_STATUS);
            set_delivery_ack.setInt(1, id_negotiation);
            rs=set_delivery_ack.executeQuery();
            LOGGER.info("In negotiation {}  delivery_ack updated to FALSE", id_negotiation);
            if (rs.next()) {
                Integer neg_id = rs.getInt("id");
                Integer comic = rs.getInt("comic");
                Integer lender = rs.getInt("lender");
                Integer borrower = rs.getInt("borrower");
                n = new Negotiation(neg_id, new User(borrower), new User(lender), null, null, null, null, null, null, null, null, false, false, new Comic(comic));
            }
            // Set the comic as not on loan
            not_loan_stmnt = con.prepareStatement(STATEMENT_NOT_ON_LOAN);
            not_loan_stmnt.setInt(1, id_negotiation);
            not_loan_stmnt.execute();

            // Add a penalty to the lender
            add_penalty = con.prepareStatement(STATEMENT_ADD_PENALTY);
            add_penalty.setInt(1,id_negotiation);
            add_penalty.execute();
            LOGGER.info("In negotiation {} a penalty to lender has been given", id_negotiation);

            // Update the penalty counter of the lender
            update_counter = con.prepareStatement(STATEMENT_UPDATE_LENDER_PENALTY_COUNTER);
            update_counter.setInt(1,id_negotiation);
            update_counter.execute();
            LOGGER.info("The penalty's counter of the lender of negotiation {} has been updated", id_negotiation);
            current_pen_counter = update_counter.getResultSet();

            if(current_pen_counter.next()) {
                if (current_pen_counter.getInt(1) == 3) {
                    //user has reached the maximum number of penalties
                    reject_all_pending = con.prepareStatement(STATEMENT_REJECT_ALL_PENDING_REQUESTS);
                    reject_all_pending.setInt(1, id_negotiation);
                    reject_all_pending.execute();
                    LOGGER.info("All requests rejected because 3 penalties reached");
                }
            }
            con.commit();  // Commit transaction if successful
        } catch(SQLException e){

            con.rollback();     // If something wrong happens, rollback changes
            throw e;            // And pass the exception to upper caller
        }
        finally {
            // Close resources

            con.setAutoCommit(true);
            if (set_delivery_ack != null) {
                set_delivery_ack.close();
            }
            if(not_loan_stmnt != null) {
                not_loan_stmnt.close();
            }
            if (add_penalty != null) {
                add_penalty.close();
            }
            if (update_counter != null) {
                update_counter.close();
            }
            if(current_pen_counter != null) {
                current_pen_counter.close();
            }
            if(reject_all_pending != null) {
                reject_all_pending.close();
            }

        }
        this.outputParam=n;
    }
}