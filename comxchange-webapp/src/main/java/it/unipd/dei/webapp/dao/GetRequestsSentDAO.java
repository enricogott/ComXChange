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

import static java.lang.Boolean.TRUE;
/**
 * Class to get the requests sent by a user, that have not been accepted/rejected yet
 * The user can see the username of the lender, the title and photo of the comic
 **/


public class GetRequestsSentDAO extends AbstractDAO<ArrayList<Negotiation>> {

    /**
     * SQL statement to retrieve requests sent by the specified borrower.
     */
    private static final String GET_REQUESTS_SENT = "SELECT lender.username AS lender_username, lender.id as lender_id, n.ID as ID_negotiation, c.title, c.ID as comic_id " +
            "FROM comXchange.negotiation as n " +
            "JOIN comXchange.appUser as lender ON n.lender = lender.ID " +
            "JOIN comXchange.comic as c ON n.comic = c.ID " +
            "WHERE n.borrower = ? AND n.approval_status is null;";

    /**
     * SQL statement to retrieve comic images associated with a specific comic.
     */
    private static final String STATEMENT_COMIC_ALBUM = "SELECT * from comXchange.comicImage as i JOIN comXchange.negotiation as n ON n.comic = i.comic where i.comic = ?;";

    /**
     * The ID of the borrower for whom the requests are to be retrieved.
     */
    private final int id_borrower;

    /**
     * Constructs a new GetRequestsSentDAO object with the specified database connection and borrower ID.
     *
     * @param con       The database connection.
     * @param borrower  The ID of the borrower for whom requests are to be retrieved.
     */
    public GetRequestsSentDAO(final Connection con, final int borrower) {
        super(con);
        this.id_borrower = borrower;
    }

    /**
     * Executes the retrieval of requests sent by the borrower.
     * Populates an ArrayList of Negotiation objects containing the requested information.
     *
     * @throws SQLException if a database access error occurs.
     */

    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement stmnt = null;
        ResultSet rs = null;
        PreparedStatement get_images = null;
        ResultSet im = null;
        ArrayList<Negotiation>  requests_sent = new ArrayList<>();



        try {
            stmnt = con.prepareStatement(GET_REQUESTS_SENT);
            stmnt.setInt(1, id_borrower);
            rs = stmnt.executeQuery();

            while (rs.next()) {
                User lender = new User(rs.getInt("lender_id"),rs.getString("lender_username"));
                LOGGER.info("lender username" + lender.getUsername());

                int comic_id=rs.getInt("comic_id");
                ArrayList<Image> images = new ArrayList<>();
                get_images = con.prepareStatement((STATEMENT_COMIC_ALBUM));
                get_images.setInt(1, comic_id);

                im = get_images.executeQuery();
                while(im.next()){
                    Image img=new Image(im.getInt("ID"), im.getBytes("photo"), im.getString("photoMediaType"));
                    images.add(img);
                }

                Comic comic_wanted = new Comic(rs.getInt("comic_id"),rs.getString("title"),null, null, null,lender,images);
                Negotiation req = new Negotiation(
                        rs.getInt("ID_negotiation"),
                        new User(id_borrower),
                        lender,
                        null,
                        null,null,null,null,
                        Integer.MIN_VALUE,
                        Integer.MIN_VALUE,
                        Integer.MIN_VALUE,
                        false,
                        false,
                        comic_wanted);
                requests_sent.add(req);
            }
            LOGGER.info("%d requests sent.", requests_sent.size());
        } finally {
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
        this.outputParam = requests_sent;

    }

}
