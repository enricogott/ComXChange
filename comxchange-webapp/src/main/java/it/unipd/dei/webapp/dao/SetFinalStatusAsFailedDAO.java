package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.User;
import it.unipd.dei.webapp.servlet.LogContext;

import java.sql.*;

/**
 * Data Access Object (DAO) responsible for setting the final status of a negotiation as failed,
 * updating the comic's on_loan status, adding penalties to the borrower, updating the borrower's penalty counter,
 * rejecting all pending requests if the borrower reaches the maximum number of penalties,
 * and adjusting the coins counter of the borrower and the lender.
 */
public class SetFinalStatusAsFailedDAO extends AbstractDAO{

    // SQL statement to set the exchange status as failed
    private static final String STATEMENT_SET_EXCHANGE_STATUS = "UPDATE comXchange.negotiation SET exchange_completed = FALSE WHERE ID = ? AND delivery_ack is TRUE RETURNING *;";

    // SQL statement to set the comic as not on loan
    private static final String STATEMENT_NOT_ON_LOAN = "UPDATE comXchange.comic c SET on_loan = FALSE WHERE c.ID IN " +
            "(SELECT c.ID " +
            "FROM comXchange.comic c JOIN comXchange.negotiation n  "+
            "ON n.comic = c.ID " +
            "WHERE n.ID = ? );";
    // SQL statement to add penalty to the borrower
    private static final String STATEMENT_ADD_PENALTY = "UPDATE comXchange.negotiation n SET borrower_penalty = TRUE " +
            " WHERE n.ID = ? AND exchange_completed is FALSE; ";
    // SQL statement to update the borrower's penalty counter
    private static final String STATEMENT_UPDATE_BORROWER_PENALTY_COUNTER = "UPDATE comXchange.appUser u SET penalty_counter = u.penalty_counter+1 " +
            " WHERE u.ID = (SELECT n.borrower FROM comXchange.negotiation n WHERE n.ID = ?) returning penalty_counter ";

    // SQL statement to reject all pending requests if the borrower reaches the maximum number of penalties
    private static final String STATEMENT_REJECT_ALL_PENDING_REQUESTS = "UPDATE comXchange.negotiation n SET approval_status = false " +
            " WHERE n.approval_status is null and n.borrower = (SELECT this_n.borrower FROM comXchange.negotiation this_n WHERE this_n.ID = ?); ";

    // SQL statement to update the coins counter of the borrower and the lender
    private static final String STATEMENT_UPDATE_COINS_COUNTER = "UPDATE comXchange.appUser  " +
            "SET coins_counter = " +
            "    CASE " +
            "        WHEN ID = (SELECT n.lender FROM comXchange.negotiation n WHERE n.ID = ?) THEN coins_counter + 5 " +
            "        WHEN ID = (SELECT n.borrower FROM comXchange.negotiation n WHERE n.ID = ?) THEN coins_counter - 3 " +
            "        ELSE coins_counter " +
            "    END " +
            "WHERE ID IN ((SELECT n.lender FROM comXchange.negotiation n WHERE n.ID = ? AND n.exchange_completed = FALSE), " +
            "             (SELECT n.borrower FROM comXchange.negotiation n WHERE n.ID = ? AND n.exchange_completed = FALSE)); ";

    // ID of the negotiation
    private final int id_negotiation;

    /**
     * Constructs a SetFinalStatusAsFailedDAO object with the given parameters.
     *
     * @param con          The database connection
     * @param id_neg       The ID of the negotiation
     * @throws SQLException    If a SQL exception occurs
     */

    public SetFinalStatusAsFailedDAO(final Connection con,  final int id_neg) throws SQLException {
        super(con);
        con.setAutoCommit(false); // Set auto-commit false to handle transaction manually
        this.id_negotiation = id_neg;
    }

    /**
     * Executes the logic to set the final status of a negotiation as failed,
     * update the comic's on_loan status, add penalties to the borrower,
     * update the borrower's penalty counter, reject all pending requests if the borrower reaches the maximum number of penalties,
     * and adjust the coins counter of the borrower and the lender.
     */

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement set_exchange_completed = null;
        ResultSet neg_data = null;
        PreparedStatement add_penalty = null;
        PreparedStatement update_penalty_counter = null;
        ResultSet current_pen_counter = null;
        PreparedStatement reject_all_pending = null;
        PreparedStatement update_coins_counter = null;
        PreparedStatement not_loan_stmnt = null;
        Negotiation n = null;
        try {
            // Set the exchange status as failed
            set_exchange_completed = con.prepareStatement(STATEMENT_SET_EXCHANGE_STATUS);
            set_exchange_completed.setInt(1, id_negotiation);
            neg_data = set_exchange_completed.executeQuery();
            LOGGER.info("In negotiation {}  exchange_completed updated to FALSE", id_negotiation);
            if (neg_data.next()) {
                Integer neg_id = neg_data.getInt("id");
                Integer comic = neg_data.getInt("comic");
                Integer lender = neg_data.getInt("lender");
                Integer borrower = neg_data.getInt("borrower");
                Boolean approval_status =  neg_data.getObject("approval_status", Boolean.class);
                Timestamp sendtime = neg_data.getTimestamp("sending_time");
                Boolean comic_delivery = neg_data.getObject("comic_delivery", Boolean.class);
                Boolean delivery_ack = neg_data.getObject("delivery_ack", Boolean.class);
                Boolean exchange_completed = neg_data.getObject("exchange_completed", Boolean.class);
                n = new Negotiation(neg_id, new User(borrower), new User(lender), approval_status, sendtime, comic_delivery, delivery_ack, exchange_completed, null, null, null, false, false, new Comic(comic));
            }


            // Set the comic as not on loan
            not_loan_stmnt = con.prepareStatement(STATEMENT_NOT_ON_LOAN);
            not_loan_stmnt.setInt(1, id_negotiation);
            not_loan_stmnt.execute();

            // Add penalty to the borrower
            add_penalty = con.prepareStatement(STATEMENT_ADD_PENALTY);
            add_penalty.setInt(1,id_negotiation);
            add_penalty.execute();
            LOGGER.info("In negotiation %d a penalty to borrower has been given", id_negotiation);

            // Update the borrower's penalty counter
            update_penalty_counter = con.prepareStatement(STATEMENT_UPDATE_BORROWER_PENALTY_COUNTER);
            update_penalty_counter.setInt(1,id_negotiation);
            update_penalty_counter.execute();
            LOGGER.info("The penalty's counter of the borrower of negotiation %d has been updated", id_negotiation);

            // Check if the borrower has reached the maximum number of penalties and reject all pending requests if true
            current_pen_counter = update_penalty_counter.getResultSet();
            if(current_pen_counter.next()) {
                if (current_pen_counter.getInt(1) == 3) {
                    //user has reached the maximum number of penalties
                    reject_all_pending = con.prepareStatement(STATEMENT_REJECT_ALL_PENDING_REQUESTS);
                    reject_all_pending.setInt(1, id_negotiation);
                    reject_all_pending.execute();
                    LOGGER.info("All requests rejected because 3 penalties reached");
                }
            }

            // Update the coins counter of the borrower and the lender
            update_coins_counter = con.prepareStatement(STATEMENT_UPDATE_COINS_COUNTER);
            for(int i = 1; i <= 4;i = i+1) {
                update_coins_counter.setInt(i, id_negotiation);
            }
            update_coins_counter.execute();
            LOGGER.info("The coins counters of the borrower and of the lender of negotiation %d have been updated", id_negotiation);

            con.commit();  // Commit transaction if successful

        } catch(SQLException e){

            con.rollback();     // If something wrong happens, rollback changes
            throw e;            // And pass the exception to upper caller
        }
        finally {

            con.setAutoCommit(true);  // Restore auto-commit  true
            // Close prepared statements and result set
            if (set_exchange_completed != null) {
                set_exchange_completed.close();
            }

            if (add_penalty != null) {
                add_penalty.close();
            }

            if (update_penalty_counter != null) {
                update_penalty_counter.close();
            }

            if (update_coins_counter != null) {
                update_coins_counter.close();
            }
            if(not_loan_stmnt != null) {
                not_loan_stmnt.close();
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
