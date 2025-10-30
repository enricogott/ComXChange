package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.User;
import org.eclipse.tags.shaded.org.apache.xpath.operations.Bool;

import java.sql.*;

/**
 * Data Access Object (DAO) responsible for setting the delivery status of a comic in a negotiation.
 */

public class SetComicDeliveryStatusDAO extends AbstractDAO {
    // SQL statement to check if the comic associated with the negotiation is already on loan
    private static final String CHECK_SET_ON_LOAN = "SELECT c.on_loan FROM comXchange.comic c " +
            "WHERE ID IN (SELECT c.ID " +
            "FROM comXchange.comic c JOIN comXchange.negotiation n "+
            "ON n.comic = c.ID WHERE n.ID = ? );";

    // SQL statement to update the delivery status of the comic in the negotiation
    private static final String STATEMENT_SET_DELIVERY_STATUS = "UPDATE comXchange.negotiation n SET comic_delivery = ? WHERE n.ID = ? AND n.approval_status is TRUE RETURNING *;";
    // SQL statement to set the comic as on loan if delivery status is true
    private static final String STATEMENT_SET_ON_LOAN = "UPDATE comXchange.comic c SET on_loan = TRUE WHERE c.ID IN " +
            "(SELECT c.ID " +
            "FROM comXchange.comic c JOIN comXchange.negotiation n "+
            "ON n.comic = c.ID WHERE n.ID = ? );";

    // SQL statement to set the comic as on loan if delivery status is true
    private final int id_negotiation;

    // Delivery status of the comic
    private final Boolean comic_delivered;

    /**
     * Constructs a SetComicDeliveryStatusDAO object with the given parameters.
     *
     * @param con              The database connection
     * @param delivery_status  The delivery status of the comic
     * @param id_neg           The ID of the negotiation
     * @throws SQLException    If a SQL exception occurs
     */

    public SetComicDeliveryStatusDAO(final Connection con, final Boolean delivery_status, final int id_neg) throws SQLException {
        super(con);
        con.setAutoCommit(false);  // Set auto-commit false to handle transaction manually
        this.comic_delivered = delivery_status;
        this.id_negotiation = id_neg;
        LOGGER.info("id negotiation  " + this.id_negotiation);
    }

    /**
     * Executes the logic to set the delivery status of the comic in the negotiation.
     */
    @Override
    protected void doAccess() throws Exception {
        PreparedStatement check  = null;
        ResultSet rs = null;
        ResultSet neg_data = null;
        boolean already_on_loan = false;
        PreparedStatement stmnt = null;
        PreparedStatement on_loan_stmnt = null;

        Negotiation n=null;
        try {

            // Check if the comic associated with the negotiation is already on loan
            check = con.prepareStatement(CHECK_SET_ON_LOAN);
            check.setInt(1,id_negotiation);
            rs = check.executeQuery();
            if(rs.next()) {
                    already_on_loan = rs.getBoolean("on_loan");
                    LOGGER.info("already on_loan = " + already_on_loan);
            }
            if(!already_on_loan) {
                // Update the delivery status of the comic in the negotiation
                stmnt = con.prepareStatement(STATEMENT_SET_DELIVERY_STATUS);
                stmnt.setBoolean(1, comic_delivered);
                stmnt.setInt(2, id_negotiation);
                //after having set the comicDelivery status, retrieves the data of the negotiation
                neg_data=stmnt.executeQuery();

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

                LOGGER.info("In negotiation %d  comic's delivery updated to %d",  id_negotiation, comic_delivered);
                if (comic_delivered) {
                    // If the comic is delivered, set it as on loan
                    on_loan_stmnt = con.prepareStatement(STATEMENT_SET_ON_LOAN);
                    on_loan_stmnt.setInt(1, id_negotiation);
                    on_loan_stmnt.execute();
                }
            }
            con.commit(); // Commit transaction if successful
        } catch(SQLException e){

            con.rollback();     // If something wrong happens, rollback changes
            throw e;            // And pass the exception to upper caller
        }
        finally {
            // Close resources

            if (check != null) {
                check.close();
            }
            if (rs != null) {
                rs.close();
            }
            if (stmnt != null) {
                stmnt.close();
            }
            if (on_loan_stmnt != null) {
                on_loan_stmnt.close();
            }
        }
        this.outputParam=n;
    }
}