package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Image;
import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * DAO class for retrieving saved comics along with their images from the database.
 */

public class GetSavedDAO extends AbstractDAO<ArrayList<Comic>>{
    /**
     * SQL statement to retrieve saved comics.
     */
    private static final String GET_SAVED="SELECT c.ID, c.title, c.collection, c.wear_state, u.province, u.city, u.username " +
            "FROM comXchange.saved s JOIN comXchange.comic c " +
            "ON s.comic = c.ID JOIN comXchange.appuser u " +
            "ON c.appUser = u.ID WHERE s.appUser = ? AND c.visible = TRUE";
    private static final String GET_SAVED_IMAGE = "SELECT  i.id, i.photo, i.photomediatype " +
            "FROM comXchange.comicimage i " +
            "WHERE i.comic= ?";


    private int user_id;

    /**
     * Constructs a new GetSavedDAO with the specified connection and user ID.
     *
     * @param con     the connection to the database.
     * @param user_id the ID of the user.
     */
    public GetSavedDAO(final Connection con, final int user_id) {
        super(con);
        this.user_id=user_id;
    }

    /**
     * Retrieves saved comics along with their images from the database.
     *
     * @throws SQLException if a database access error occurs.
     */
    @Override
    protected void doAccess() throws SQLException {
        LOGGER.info("DENTRO DAO");
        PreparedStatement stmnt_com = null, stmnt_im=null;
        ResultSet rs = null, rs1=null;
        ArrayList<Comic> comics = new ArrayList<>();

        int id=Integer.MIN_VALUE;

        try {

            stmnt_com = con.prepareStatement(GET_SAVED);
            stmnt_com.setInt(1, user_id);

            rs = stmnt_com.executeQuery();
            while (rs.next()) {
                ArrayList<Image> images = new ArrayList<>();
                User user = new User(rs.getString("username"), rs.getString("province"), rs.getString("city"));
                id=rs.getInt("ID");
                stmnt_im = con.prepareStatement(GET_SAVED_IMAGE);
                stmnt_im.setInt(1, id);
                rs1 = stmnt_im.executeQuery();
                while(rs1.next()){
                    LOGGER.info("ID {}",rs1.getInt("id"));
                    Image img=new Image(rs1.getInt("id"), rs1.getBytes("photo"), rs1.getString("photomediatype"));
                    images.add(img);
                }
                Comic comic = new Comic(rs.getInt("ID"),rs.getString("title"),rs.getString("collection"),null,rs.getString("wear_state"), user, images);
                comics.add(comic);
            }
        } finally {
            if (rs != null) {
                rs.close();
            }

            if (stmnt_com != null) {
                stmnt_com.close();
            }
            if (rs1 != null) {
                rs1.close();
            }

            if (stmnt_im != null) {
                stmnt_im.close();
            }
        }
        this.outputParam = comics;
    }
}