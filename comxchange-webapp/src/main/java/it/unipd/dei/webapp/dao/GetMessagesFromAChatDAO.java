package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Message;
import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

/**
 * Data Access Object (DAO) to retrieve messages from a specific chat (negotiation).
 * This DAO retrieves all the messages exchanged between two users in a particular negotiation.
 */
public class GetMessagesFromAChatDAO extends AbstractDAO<ArrayList<Message>>{

    /**
     * SQL statement to retrieve messages from a specific chat (negotiation).
     */
    private static final String STATEMENT_GET_MESSAGES = "SELECT m.*\n" +
            "FROM comXchange.negotiation n JOIN  comXchange.message m\n" +
            "    ON ((n.lender = m.sender AND n.borrower = m.receiver) OR (n.lender = m.receiver AND n.borrower = m.sender))\n" +
            "WHERE n.ID = ?\n" +
            "ORDER BY m.timestamp;";

    private final int negotiation_id;

    /**
     * Constructs a new GetMessagesFromAChatDAO.
     *
     * @param con             The database connection.
     * @param negotiation_id  The ID of the negotiation (chat) for which to retrieve messages.
     */
    public GetMessagesFromAChatDAO(final Connection con, final int negotiation_id) {
        super(con);
        this.negotiation_id = negotiation_id;
    }

    /**
     * Retrieves messages from the specified chat (negotiation) from the database
     * and populates the outputParam with the results.
     *
     * @throws Exception if a database access error occurs.
     */
    @Override
    protected void doAccess() throws Exception {
        PreparedStatement get_messages= null;
        ResultSet rs = null;
        ArrayList<Message> messages = new ArrayList<>();
        try {
            // Prepare and execute the SQL query to retrieve messages
            get_messages = con.prepareStatement(STATEMENT_GET_MESSAGES);
            get_messages.setInt(1, negotiation_id);
            rs = get_messages.executeQuery();

            // Process each row of the result set
            while(rs.next()){
                // Create User objects for sender and receiver
                User sender = new User(rs.getInt("sender"));
                User receiver = new User(rs.getInt("receiver"));

                // Create a Message object and add it to the ArrayList
                Message m = new Message(rs.getInt("ID"),rs.getString("text"),rs.getTimestamp("timestamp"), sender,receiver);
                messages.add(m);
            }

            // Log the number of messages found
            if(messages.isEmpty()) {
                LOGGER.warn("No messages found related to negotiation {}",negotiation_id);
            } else {
                LOGGER.info("{} messages found related to negotiation  {}", messages.size(), negotiation_id);
            }
        } finally {
            // Close result set, statement, and connection
            if (rs != null) {
                rs.close();
            }
            if (get_messages != null) {
                get_messages.close();
            }
            con.close();
        }
        this.outputParam = messages; // Set the output parameter to the list of messages
    }
}

