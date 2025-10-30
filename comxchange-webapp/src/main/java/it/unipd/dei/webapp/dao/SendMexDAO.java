package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Message;
import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Data Access Object (DAO) responsible for sending messages in the comXchange system.
 */
public class SendMexDAO extends AbstractDAO<Message>{
    /**private static final String STATEMENT_SEND_AS_BORROWER = "INSERT INTO comXchange.message (text, timestamp, sender, receiver)\n" +
                                                                "SELECT ?, CURRENT_TIMESTAMP, ?, ?\n" +
                                                                "FROM comXchange.negotiation n\n" +
                                                                "WHERE EXISTS ( SELECT 1\n" +
                                                                "               FROM comXchange.negotiation n2\n" +
                                                                "               WHERE  n.borrower = ? AND n.lender = ?   AND approval_status = TRUE\n" +
                                                                "               AND ((n2.lender = n.lender AND n2.borrower = n.borrower) OR (n2.lender = n.borrower AND n2.borrower = n.lender)));";
     */

    // SQL statement to send a message from a borrower to a lender
    private static final String STATEMENT_SEND_AS_BORROWER = "INSERT INTO comXchange.message (text, timestamp, sender, receiver) " +
            "VALUES (?, CURRENT_TIMESTAMP, ?, ?) RETURNING * ; ";

    // IDs of the sender and receiver of the message
    private final int id_sender;
    private final int id_receiver;
    //private final int id_borrower;
    //private final int id_lender;

    // Text content of the message
    private String mex_text;

    /**
     * Constructs a SendMexDAO object with the given parameters.
     *
     * @param con         The database connection
     * @param text        The text content of the message
     * @param id_sender   The ID of the sender of the message
     * @param id_receiver The ID of the receiver of the message
     *
     * @param text        The message sent
     */

    public SendMexDAO(final Connection con, final String text, final int id_sender, final int id_receiver) {
        super(con);
        this.mex_text = text;
        this.id_sender = id_sender;
        this.id_receiver = id_receiver;
        //this.id_borrower = id_borrower;
        //this.id_lender = id_lender;
    }

    /**
     * Executes the logic to send the message from the sender to the receiver.
     */

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt = null;
        ResultSet rs=null;
        Message mex=null;

        try {
            // Prepare the SQL statement
            stmnt = con.prepareStatement(STATEMENT_SEND_AS_BORROWER);
            // Set parameters in the prepared statement
            stmnt.setString(1, mex_text);
            stmnt.setInt(2, id_sender);
            stmnt.setInt(3, id_receiver);
            // Execute the SQL statement
            rs=stmnt.executeQuery();
            if(rs.next()){
                mex=new Message(rs.getInt("id"), rs.getString("text"), rs.getTimestamp("timestamp"), new User(rs.getInt("sender")), new User(rs.getInt("receiver")));
            }
            // Log the successful message sending
            LOGGER.info("%d has sent a mex to %d\n ",  id_sender, id_receiver);
        } finally {
            // Close the prepared statement
            if (stmnt != null) {
                stmnt.close();
            }


        }
        this.outputParam=mex;
    }
}



