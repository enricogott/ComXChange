package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Data Access Object (DAO) responsible for setting the delivery acknowledgment status as true in a negotiation.
 */
public class SetDeliveryAckStatusAsTrueDAO extends AbstractDAO {

    // SQL statement to set the delivery acknowledgment status as true
    private static final String STATEMENT_SET_ACK_STATUS = "UPDATE comXchange.negotiation n SET delivery_ack = TRUE WHERE n.ID = ? AND n.comic_delivery is TRUE RETURNING *";
    // ID of the negotiation
    private final int id_negotiation;

    /**
     * Constructs a SetDeliveryAckStatusAsTrueDAO object with the given parameters.
     *
     * @param con    The database connection
     * @param id_neg The ID of the negotiation
     */

    public SetDeliveryAckStatusAsTrueDAO(final Connection con, final int id_neg) {
        super(con);
        this.id_negotiation = id_neg;
    }

    /**
     * Executes the logic to set the delivery acknowledgment status as true in a negotiation.
     */

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement set_delivery_ack = null;
        ResultSet rs = null;
        Negotiation n = null;

        try {
            // Set the delivery acknowledgment status as true
            set_delivery_ack = con.prepareStatement(STATEMENT_SET_ACK_STATUS);
            set_delivery_ack.setInt(1, id_negotiation);
            rs = set_delivery_ack.executeQuery();
            LOGGER.info("In negotiation {}  delivery_ack updated to TRUE", id_negotiation);

            if (rs.next()) {
                Integer neg_id = rs.getInt("id");
                Integer comic = rs.getInt("comic");
                Integer lender = rs.getInt("lender");
                Integer borrower = rs.getInt("borrower");
                n = new Negotiation(neg_id, new User(borrower), new User(lender), null, null, null, null, null, null, null, null, false, false, new Comic(comic));
            }
        } finally {
            if (set_delivery_ack != null) {
                set_delivery_ack.close();
            }
        }
        this.outputParam = n;
    }

}