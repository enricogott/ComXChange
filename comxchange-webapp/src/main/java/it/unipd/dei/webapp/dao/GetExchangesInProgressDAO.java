package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Image;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Data Access Object (DAO) for retrieving exchanges in progress from the database.
 * This DAO retrieves information about ongoing negotiations between users for comic exchanges.
 */
public class GetExchangesInProgressDAO extends AbstractDAO<ArrayList<Negotiation>> {

    /**
     * SQL query to retrieve ongoing exchanges.
     */
    private static final String GET_EXCHANGES_INPROGRESS = "SELECT lender.username AS lender_username, n.lender as ID_lender, n.ID AS ID_negotiation, " +
            " n.comic_delivery, n.delivery_ack, n.exchange_completed, c.ID as comic_id, c.title " +
            "FROM comXchange.appUser lender " +
            "JOIN comXchange.negotiation n ON n.lender = lender.ID " +
            "JOIN comXchange.comic c ON n.comic = c.ID " +
            "WHERE n.borrower = ?  AND n.exchange_completed is NULL AND n.delivery_ack is not false and n.comic_delivery is not False AND n.approval_status is TRUE;";

    /**
     * SQL statement to retrieve images related to a comic in an exchange.
     */
    private static final String STATEMENT_COMIC_ALBUM = "SELECT * from comXchange.comicImage i JOIN comXchange.negotiation n ON i.comic = n.comic WHERE i.comic = ?;";

    private final int id_borrower;

    /**
     * Constructs a new GetExchangesInProgressDAO.
     *
     * @param con       The database connection.
     * @param borrower  The ID of the borrower for whom to retrieve ongoing exchanges.
     */
    public GetExchangesInProgressDAO(final Connection con, final int borrower) {
        super(con);
        this.id_borrower = borrower;
    }

    /**
     * Retrieves ongoing exchanges from the database and populates the outputParam with the results.
     *
     * @throws SQLException if a database access error occurs.
     */
    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement stmnt = null;
        ResultSet rs = null;
        PreparedStatement get_images = null;
        ResultSet im = null;
        ArrayList<Negotiation> exchanges_inprogress = new ArrayList<>();
        try {
            // Prepare and execute the SQL query to retrieve ongoing exchanges
            stmnt = con.prepareStatement(GET_EXCHANGES_INPROGRESS);
            stmnt.setInt(1, id_borrower);
            rs = stmnt.executeQuery();

            // Process each row of the result set
            while (rs.next()) {
                // Create a User object for the lender
                User lender = new User(rs.getInt("ID_lender"), rs.getString("lender_username"));

                // Log lender username
                LOGGER.info("lender username" + lender.getUsername());

                // Retrieve comic ID
                int comic_id = rs.getInt("comic_id");

                // Create an ArrayList to store images related to the comic
                ArrayList<Image> images = new ArrayList<>();

                // Prepare and execute the SQL statement to retrieve images for the comic
                get_images = con.prepareStatement((STATEMENT_COMIC_ALBUM));
                get_images.setInt(1, comic_id);
                im = get_images.executeQuery();

                // Process each image row and add it to the ArrayList
                while (im.next()) {
                    Image img = new Image(im.getInt("ID"), im.getBytes("photo"), im.getString("photoMediaType"));
                    images.add(img);
                }

                // Create a Comic object for the comic in the exchange
                Comic comic = new Comic(comic_id, rs.getString("title"), null, null, null, lender, images);

                // Create a Negotiation object for the ongoing exchange
                Negotiation neg = new Negotiation(
                        rs.getInt("ID_negotiation"),
                        null,
                        lender,
                        true,
                        null,
                        rs.getObject("comic_delivery", Boolean.class),
                        rs.getObject("delivery_ack", Boolean.class),
                        rs.getObject("exchange_completed", Boolean.class),
                        null,
                        null,
                        Integer.MIN_VALUE,
                        false,
                        false,
                        comic);
                exchanges_inprogress.add(neg); // Add the negotiation to the ArrayList
            }
            LOGGER.info("{} exchanges in progress", exchanges_inprogress.size()); // Log the number of ongoing exchanges
        } finally {
            // Close result set, statements, and connections
            if (rs != null) {
                rs.close();
            }
            if (stmnt != null) {
                stmnt.close();
            }
            if (get_images != null) {
                get_images.close();
            }
            if (im != null) {
                im.close();
            }
        }
        this.outputParam = exchanges_inprogress; // Set the output parameter to the list of ongoing exchanges
    }
}

