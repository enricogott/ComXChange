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
 * Class to implement the "user's library interface": all his comics are shown with title and the state "on loan=true/false"; moreover he can set the visibility of each comic
 **/
public class GetMyLibraryDAO extends AbstractDAO<ArrayList<Comic>> {
    private static final String GET_MY_COMICS = "SELECT c.ID, c.title, c.on_loan, c.visible FROM comXchange.comic c WHERE c.appUser = ?;";

    /**
     * SQL statement to retrieve comic images associated with a specific comic.
     */
    private static final String STATEMENT_COMIC_ALBUM = "SELECT * from comXchange.comicImage as i where i.comic = ?;";
    private final int id_lender;

    /**
     * Constructor for GetMyLibraryDAO.
     *
     * @param con     The database connection.
     * @param lender  The ID of the lender.
     */
    public GetMyLibraryDAO(final Connection con, final int lender) {
        super(con);
        this.id_lender = lender;
    }

    /**
     * Performs the database access to retrieve the comics in the lender's library.
     *
     * @throws SQLException if a database access error occurs.
     */

    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement stmnt=null, get_images = null;
        ResultSet rs=null, im = null;
        ArrayList<Comic>  my_comics = new ArrayList<>();
        try {
            // Prepare the SQL statement to retrieve comics belonging to the lender
            stmnt = con.prepareStatement(GET_MY_COMICS);
            stmnt.setInt(1, id_lender);
            rs = stmnt.executeQuery();

            // Iterate through the result set and create Comic objects for each entry
            while (rs.next()) {
                int comic_id=rs.getInt("ID");
                LOGGER.info("comic id: %d", comic_id);
                ArrayList<Image> images = new ArrayList<>();
                get_images = con.prepareStatement((STATEMENT_COMIC_ALBUM));
                get_images.setInt(1, comic_id);

                im = get_images.executeQuery();
                while(im.next()){
                    Image img=new Image(im.getInt("ID"), im.getBytes("photo"), im.getString("photoMediaType"));
                    images.add(img);
                }
                LOGGER.info(images.size());

                Comic c = new Comic(comic_id,null, rs.getString("title"),null, Integer.MIN_VALUE,null,Integer.MIN_VALUE, Double.MIN_VALUE, rs.getBoolean("visible"),null,null,rs.getBoolean("on_loan"), images, new User(id_lender));
                my_comics.add(c);
            }
            LOGGER.info("{} comics in my library.", my_comics.size());
        } finally {
            // Close the result set and prepared statement to release resources
            if (rs != null) {
                rs.close();
            }

            if (stmnt != null) {
                stmnt.close();
            }


        }
        this.outputParam = my_comics; // Set the output parameter to the list of retrieved comics


    }
}

