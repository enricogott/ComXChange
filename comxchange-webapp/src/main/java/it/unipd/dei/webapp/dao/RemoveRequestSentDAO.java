package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.User;

import java.sql.*;
/**
 * Class that allow to remove a negotiation in the database.
 *
 * @author comXchange Group
 * @version 1.0
 * @since 1.0
 */

/**
 * DAO class for removing a negotiation from the database.
 */
public class RemoveRequestSentDAO extends AbstractDAO {

    private static final String STATEMENT_REMOVE = "DELETE FROM comXchange.negotiation WHERE ID = ?  RETURNING *;";
    private final int negotiation_id;
    /**
     * Creates a new object for storing a comic into the database.
     *
     * @param con   the connection to the database.
     * @param neg_id the negotiation to be removed.
     */
    public RemoveRequestSentDAO(final Connection con, final int neg_id) {
        super(con);
        this.negotiation_id = neg_id;
    }

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt = null;
        ResultSet rs=null;
        Negotiation n=null;

        try {
            stmnt = con.prepareStatement(STATEMENT_REMOVE);
            stmnt.setInt(1, negotiation_id);
            rs=stmnt.executeQuery();
            LOGGER.info("Negotiation {} has been removed",  negotiation_id);
            if(rs.next()){
                Integer neg_id=rs.getInt("id");
                Integer comic=rs.getInt("comic");
                Integer lender=rs.getInt("lender");
                Integer borrower=rs.getInt("borrower");
                n=new Negotiation(neg_id, new User(borrower), new User(lender), null, null, null, null, null, null, null, null, false, false, new Comic(comic));
            }
        } finally {
            if (stmnt != null) {
                stmnt.close();
            }
        }
        this.outputParam=n;
    }
}

