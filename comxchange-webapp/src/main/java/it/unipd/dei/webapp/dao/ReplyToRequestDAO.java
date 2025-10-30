package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Negotiation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * DAO class for replying to a request in the database.
 */
public class ReplyToRequestDAO extends AbstractDAO {
    // SQL statement to check if there are ongoing negotiations for a comic
    private static final String STATEMENT_NEG_NOT_FINISHED_YET = "SELECT n.ID as not_completed " +
            "from comXchange.negotiation n " +
            "where ((n.comic_delivery is not FALSE) AND (n.approval_status is TRUE) AND (n.delivery_ack is not FALSE) " +
            "AND (n.exchange_completed is NULL)) and n.comic = ?;";
    // SQL statement to update the approval status of a negotiation
    private static final String STATEMENT_REPLYTO_REQUEST = "UPDATE comXchange.negotiation n SET approval_status = ? WHERE n.ID = ? RETURNING *;";
    private final int id_negotiation; // Negotiation ID

    private final int id_comic;  // Comic ID
    private final Boolean reply; // User's reply to the request

    /**
     * Constructs a new ReplyToRequestDAO object with the given connection, response, negotiation ID, and comic ID.
     *
     * @param con       The database connection.
     * @param response  The user's response to the request (true for approval, false for rejection).
     * @param id_neg    The ID of the negotiation.
     * @param id_comic  The ID of the comic.
     */
    public ReplyToRequestDAO(final Connection con, final Boolean response, final int id_neg, final int id_comic) {
        super(con);
        this.reply = response;
        this.id_comic=id_comic;
        this.id_negotiation = id_neg;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt = null, stmnt_not_finished=null;
        ResultSet rs=null;
        boolean possible=false;  // Flag indicating if it's possible to reply to the request
        Negotiation n = null;
        try {
            // Check if there are ongoing negotiations for the comic
            stmnt_not_finished = con.prepareStatement(STATEMENT_NEG_NOT_FINISHED_YET);
            stmnt_not_finished.setInt(1, id_comic);
            rs = stmnt_not_finished.executeQuery();
            // If there are no ongoing negotiations or the user is rejecting the request, update the approval status
            if(rs.next() & !reply)  {
                stmnt = con.prepareStatement(STATEMENT_REPLYTO_REQUEST);
                stmnt.setBoolean(1, reply);
                stmnt.setInt(2, id_negotiation);
                stmnt.execute();
                possible=true;
                LOGGER.info("In negotiation {} approval status updated to {}",  id_negotiation, reply);
            }
            //if there is already a negotiation in progress, the user cannot accept a new negotiation
            rs = stmnt_not_finished.executeQuery();
            if(!rs.next()){
                stmnt = con.prepareStatement(STATEMENT_REPLYTO_REQUEST);
                stmnt.setBoolean(1, reply);
                stmnt.setInt(2, id_negotiation);
                stmnt.execute();
                possible=true;
                LOGGER.info("In negotiation {} approval status updated to {}",  id_negotiation, reply);
            }else{
                LOGGER.info("Negotiation %d in progress", rs.getInt("not_completed"));
            }


        } finally {
            if (stmnt != null) {
                stmnt.close();
            }
        }
        this.outputParam = possible;  // Set the output parameter to indicate if it's possible to reply to the request
    }
}
