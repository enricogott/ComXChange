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
import java.util.List;

/**
 * Class to get the final status of the requests that have been sent
 * The borrower can see the final status: completed, failed or rejected; moreover, he can see the title of the comic and the username of the lender
 * it's possible to review both the lender and the comic
 **/
public class GetFinishedExchangesAsBorrowerDAO extends AbstractDAO<ArrayList<Negotiation>>{

    /**
     * SQL query to retrieve finished exchanges.
     */
    private static final String GET_FINISHED_EXCHANGES = "SELECT lender.username AS lender_username, n.ID AS ID_negotiation, " +
            "n.approval_status, n.comic_delivery, n.delivery_ack, n.exchange_completed, n.borrower_review, n.comic_review, " +
            "c.ID as comic_id, c.title " +
            "FROM comXchange.appUser lender " +
            "JOIN comXchange.negotiation n ON n.lender = lender.ID " +
            "JOIN comXchange.comic c ON n.comic = c.ID " +
            "WHERE n.borrower = ? AND (n.exchange_completed is not NULL OR n.comic_delivery is FALSE OR n.delivery_ack is FALSE or n.approval_status is FALSE );";

    /**
     * SQL statement to retrieve images related to a comic in an exchange.
     */
    private static final String STATEMENT_COMIC_ALBUM = "SELECT * from comXchange.comicImage i where i.comic = ?;";


    private final int id_borrower;

    /**
     * Constructs a new GetFinishedExchangesAsBorrowerDAO.
     *
     * @param con       The database connection.
     * @param borrower  The ID of the borrower for whom to retrieve finished exchanges.
     */
    public GetFinishedExchangesAsBorrowerDAO(final Connection con, final int borrower) {
        super(con);
        this.id_borrower = borrower;
    }

    /**
     * Retrieves finished exchanges from the database and populates the outputParam with the results.
     *
     * @throws SQLException if a database access error occurs.
     */
    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement stmnt = null;
        ResultSet rs = null;
        PreparedStatement get_images = null;
        ResultSet im = null;
        ArrayList<Negotiation> finished_exchanges = new ArrayList<>();
        try {

            // Prepare and execute the SQL query to retrieve finished exchanges
            stmnt = con.prepareStatement(GET_FINISHED_EXCHANGES);
            stmnt.setInt(1, id_borrower);
            rs = stmnt.executeQuery();

            // Process each row of the result set
            while (rs.next()) {

                // Create a User object for the lender
                User lender = new User(rs.getString("lender_username"));
                LOGGER.info("lender username" + lender.getUsername());

                // Retrieve comic ID
                int comic_id = rs.getInt("comic_id");
                ArrayList<Image> images = new ArrayList<>();

                // Prepare and execute the SQL statement to retrieve images for the comic
                get_images = con.prepareStatement((STATEMENT_COMIC_ALBUM));
                get_images.setInt(1, comic_id);

                im = get_images.executeQuery();

                // Process each image row and add it to the ArrayList
                int i=0;
                while(im.next()){
                    Image img=new Image(im.getInt("ID"), im.getBytes("photo"), im.getString("photoMediaType"));
                    images.add(img);
                    i++;
                }
                LOGGER.info("Comic id:%d",comic_id);
                LOGGER.info("Number of images:%d",i);

                // Create a Comic object for the comic in the exchange
                Comic comic = new Comic(comic_id, rs.getString("title"), null, null, null,lender, images );

                // Create a Negotiation object for the finished exchange
                Negotiation neg = new Negotiation(
                        rs.getInt("ID_negotiation"),
                        null,
                        lender,
                        rs.getObject("approval_status", Boolean.class),
                        null,
                        rs.getObject("comic_delivery", Boolean.class),
                        rs.getObject("delivery_ack", Boolean.class),
                        rs.getObject("exchange_completed", Boolean.class),
                        rs.getObject("comic_review", Integer.class),
                        rs.getObject("borrower_review", Integer.class),
                        Integer.MIN_VALUE,
                        false,
                        false,
                        comic);
                finished_exchanges.add(neg); // Add the negotiation to the ArrayList
            }
            LOGGER.info("# exchanges completed, successfully or not:" + finished_exchanges.size()); // Log the number of finished exchanges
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
        this.outputParam = finished_exchanges; // Set the output parameter to the list of finished exchanges

    }
}
