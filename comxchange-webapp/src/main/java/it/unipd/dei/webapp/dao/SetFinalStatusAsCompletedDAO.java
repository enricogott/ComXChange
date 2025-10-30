package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.User;

import java.sql.*;

/**
 * Data Access Object (DAO) responsible for setting the final status of a negotiation as completed,
 * updating the comic's on_loan status, and adjusting the coins counter of the borrower and the lender.
 */

public class SetFinalStatusAsCompletedDAO extends AbstractDAO{
    // SQL statement to set the exchange status as completed
    private static final String STATEMENT_SET_EXCHANGE_STATUS = "UPDATE comXchange.negotiation SET exchange_completed = TRUE WHERE ID = ? AND delivery_ack is TRUE RETURNING *;";

    // SQL statement to set the comic as not on loan
    private static final String STATEMENT_NOT_ON_LOAN = "UPDATE comXchange.comic c SET on_loan = FALSE WHERE c.ID IN " +
            "(SELECT c.ID " +
            "FROM comXchange.comic c JOIN comXchange.negotiation n  "+
            "ON n.comic = c.ID " +
            "WHERE n.ID = ? );";
    // SQL statement to update the coins counter of the borrower and the lender
    private static final String STATEMENT_UPDATE_COINS_COUNTER = "UPDATE comXchange.appUser  " +
            "SET coins_counter = " +
            "    CASE " +
            "        WHEN ID = (SELECT n.lender FROM comXchange.negotiation n WHERE n.ID = ?) THEN coins_counter + 5 " +
            "        WHEN ID = (SELECT n.borrower FROM comXchange.negotiation n WHERE n.ID = ?) THEN coins_counter - 3 " +
            "        ELSE coins_counter " +
            "    END " +
            "WHERE ID IN ((SELECT n.lender FROM comXchange.negotiation n WHERE n.ID = ? AND n.exchange_completed = TRUE), " +
            "             (SELECT n.borrower FROM comXchange.negotiation n WHERE n.ID = ? AND n.exchange_completed = TRUE)); ";

    // ID of the negotiation
    private final int id_negotiation;

    /**
     * Constructs a SetFinalStatusAsCompletedDAO object with the given parameters.
     *
     * @param con          The database connection
     * @param id_neg       The ID of the negotiation
     * @throws SQLException    If a SQL exception occurs
     */

    public SetFinalStatusAsCompletedDAO(final Connection con, final int id_neg) throws SQLException {
        super(con);
        con.setAutoCommit(false);  // Set auto-commit  false to handle transaction manually
        this.id_negotiation = id_neg;
    }

    /**
     * Executes the logic to set the final status of a negotiation as completed,
     * update the comic's on_loan status, and adjust the coins counter of the borrower and the lender.
     */

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement set_exchange_completed = null;
        PreparedStatement update_coins_counter = null;
        PreparedStatement not_loan_stmnt = null;
        ResultSet neg_data = null;
        Negotiation n = null;

        try {
            // Set the exchange status as completed
            set_exchange_completed = con.prepareStatement(STATEMENT_SET_EXCHANGE_STATUS);
            set_exchange_completed.setInt(1, id_negotiation);
            neg_data = set_exchange_completed.executeQuery();
            LOGGER.info("In negotiation {}  exchange_completed updated to TRUE", id_negotiation);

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
            // Update the coins counter of the borrower and the lender
            update_coins_counter = con.prepareStatement(STATEMENT_UPDATE_COINS_COUNTER);
            for(int i = 1; i <= 4;i = i+1) {
                update_coins_counter.setInt(i, id_negotiation);
            }
            update_coins_counter.execute();
            LOGGER.info("The coins counters of the borrower and of the lender of negotiation {} have been updated", id_negotiation);

            con.commit(); // Commit transaction if successful
        }catch(SQLException e){

            con.rollback();     // If something wrong happens, rollback changes
            throw e;            // And pass the exception to upper caller
        }
        finally {
            // Close prepared statements
            con.setAutoCommit(true);
            if (set_exchange_completed != null) {
                set_exchange_completed.close();
            }
            if(not_loan_stmnt != null) {
                not_loan_stmnt.close();
            }
            if (update_coins_counter != null) {
                update_coins_counter.close();
            }
        }

        this.outputParam=n;
    }
}
