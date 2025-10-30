package it.unipd.dei.webapp.dao;
import it.unipd.dei.webapp.resources.MexFromApp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;

/**
 * Data Access Object (DAO) responsible for sending requests in the comXchange system.
 */

public class SendRequestDAO extends AbstractDAO<ArrayList<Boolean>>{
    //We need to be sure that the user sends only as many requests as the ones he can supports considering
    //the number of coins he owns

    //from the counter we exclude the negotiations that have been already completed --> coins have been already removed
    //from the user's coins counter

   /* private static final String STATEMENT_NECESSARY_CONDITION =
            "SELECT (COUNT(n.ID) * 3 + 3) <= u.coins_counter AS possible " +
                    "FROM comXchange.negotiation n " +
                    "right JOIN comXchange.appUser u ON u.ID = n.borrower " +
                    "WHERE u.ID = ? AND (n.ID is null OR not(n.exchange_completed is not NULL OR n.comic_delivery is FALSE OR n.delivery_ack is FALSE or n.approval_status is FALSE )) " +
                    "GROUP BY u.coins_counter;";*/

    // SQL statement to check the number of ongoing negotiations not yet completed by the borrower
    private static final String STATEMENT_NEG_NOT_FINISHED_YET = "SELECT COUNT(*) as not_completed " +
           "from comXchange.negotiation n " +
           "where ((n.comic_delivery is not FALSE) AND (n.approval_status is not FALSE) AND (n.delivery_ack is not FALSE) " +
           "AND (n.exchange_completed is NULL)) and n.borrower = ?;";
    // SQL statement to get the current coins counter of the borrower
    private static final String STATEMENT_GET_COINS_COUNTER = "SELECT u.coins_counter " +
                                                                "FROM comXchange.appUser u " +
                                                                 "WHERE u.ID = ? ";

    // SQL statement to check if a negotiation already exists for a comic between a borrower and a lender
    private static final String STATEMENT_NEG_ALREADY_EXIST = "SELECT n.ID from comXchange.negotiation n " +
            "where ((n.comic_delivery is not FALSE) AND (n.approval_status is not FALSE) AND (n.delivery_ack is not FALSE) " +
            "AND (n.exchange_completed is NULL)) and n.comic=? and n.borrower = ? and n.lender=?;";

    // SQL statement to send a request for a comic from a borrower to a lender
    private static final String STATEMENT_SEND_REQUEST = "INSERT INTO comXchange.negotiation (sending_time, approval_status, comic_delivery, delivery_ack," +
            " exchange_completed, comic_review, borrower_review,   lender_review , borrower_penalty ,lender_penalty ,comic , borrower ,lender) " +
            "VALUES (CURRENT_TIMESTAMP, NULL, NULL, NULL, NULL, NULL, NULL,NULL, FALSE, FALSE, ?, ?, ?)";

    // IDs of the comic, lender, and borrower involved in the request
    private final int comic_id;
    private final int lender_id;
    private final int borrower_id;

    /**
     * Constructs a SendRequestDAO object with the given parameters.
     *
     * @param con        The database connection
     * @param id_comic   The ID of the comic for which the request is being sent
     * @param id_lender  The ID of the lender to whom the request is being sent
     * @param id_borrower The ID of the borrower sending the request
     */

    public SendRequestDAO(final Connection con, final int id_comic,final int id_lender, final int id_borrower) {
        super(con);
        this.comic_id = id_comic;
        this.lender_id = id_lender;
        this.borrower_id = id_borrower;
    }

    /**
     * Executes the logic to send a request from the borrower to the lender for a comic.
     */

    @Override
    protected void doAccess() throws Exception {
        ArrayList results = new ArrayList<>();
        PreparedStatement not_completed = null;
        PreparedStatement coins_counter = null;
        PreparedStatement check_neg = null;
        PreparedStatement stmnt = null;
        ResultSet nc = null;
        ResultSet counter = null;
        ResultSet check = null;
        boolean possible = false;
        boolean already_exist = false;
        int num_not_completed = Integer.MIN_VALUE;
        int current_coins = Integer.MIN_VALUE;
        //you can't send a request to yourself
        if (lender_id != borrower_id) {
            try {
                // Check the number of ongoing negotiations not yet completed by the borrower
                not_completed = con.prepareStatement(STATEMENT_NEG_NOT_FINISHED_YET);
                not_completed.setInt(1, borrower_id);
                nc = not_completed.executeQuery();
                if (nc.next()) {
                    num_not_completed = nc.getInt("not_completed");
                    // Get the current coins counter of the borrower
                    coins_counter = con.prepareStatement(STATEMENT_GET_COINS_COUNTER);
                    coins_counter.setInt(1, borrower_id);
                    counter = coins_counter.executeQuery();
                    if (counter.next()) {
                        current_coins = counter.getInt("coins_counter");
                        // Determine if the borrower can support sending another request based on available coins
                        possible = (3 * num_not_completed + 3 <= current_coins);
                        if (possible) {
                            // Check if a negotiation already exists for the same comic between the same borrower and lender
                            check_neg=con.prepareStatement(STATEMENT_NEG_ALREADY_EXIST);
                            check_neg.setInt(1, comic_id);
                            check_neg.setInt(2, borrower_id);
                            check_neg.setInt(3, lender_id);
                            check = check_neg.executeQuery();
                            if(!check.next()){
                                // If negotiation does not already exist, send the request
                                stmnt = con.prepareStatement(STATEMENT_SEND_REQUEST);
                                stmnt.setInt(1, comic_id);
                                stmnt.setInt(2, borrower_id);
                                stmnt.setInt(3, lender_id);
                                stmnt.execute();

                                LOGGER.info("Borrower  has sent a request to lender\n. Coins counter of borrower = " + current_coins);
                                LOGGER.info("Num sent not completed " + num_not_completed);
                            }else{
                                already_exist = true;
                                LOGGER.info("Negotiation already exist " + check.getInt("ID"));
                            }


                        } else {

                            LOGGER.warn("REQUEST NOT SENT from borrower {} to {}", borrower_id, lender_id);
                            LOGGER.info("Coins counter of borrower = " + current_coins);
                            LOGGER.info("Num sent not completed " + num_not_completed);
                        }

                    }
                }

            } finally {
                if (not_completed != null) {
                    not_completed.close();
                }
                if (coins_counter != null) {
                    coins_counter.close();
                }
                if (stmnt != null) {
                    stmnt.close();
                }
                if (nc != null) {
                    nc.close();
                }
                if (counter != null) {
                    counter.close();
                }
            }
        }
        // Add the results (possibility of sending request and existence of negotiation) to the output parameter
        results.add(possible);
        results.add(already_exist);
        this.outputParam = results;
    }
}
