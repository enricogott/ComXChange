package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Image;
import it.unipd.dei.webapp.resources.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * This class implements the DAO responsible to retrieve the most rated comics.
 */
public class SelectMostRatedDAO extends AbstractDAO <ArrayList<Comic>> {

    private static final String SELECT_TOP_RATED = "SELECT c.title, u.username, u.province, u.city " +
            "FROM comXchange.comic c " +
            "JOIN comXchange.appUser u ON c.appUser = u.ID " +
            "JOIN comXchange.negotiation n ON c.ID = n.comic " +
            "WHERE n.exchange_completed = TRUE AND c.visible = TRUE " +
            "ORDER BY c.score DESC " +
            "LIMIT 20";
    private static final String GET_IMAGES = "SELECT  i.photo, i.photoMediaType " +
            "FROM comXchange.comicImage i " +
            "WHERE i.comic= ?";


    /**
     * Constructor for this DAO class.
     *
     * @param con The connection to the database.
     */
    public SelectMostRatedDAO(final Connection con) {
        super(con);
    }

    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement stmnt = null, im_stmnt=null;
        ResultSet rs = null, rs1=null;
        ArrayList<Comic> comics = new ArrayList<>();
        try {

            /*
              Prepare statement to retrieve top rated comics.
             */
            stmnt = con.prepareStatement(SELECT_TOP_RATED);
            rs = stmnt.executeQuery();
            while (rs.next()) {
                ArrayList<Image> images=new ArrayList<>();
                int id=rs.getInt("ID");
                /*
                 * Prepare statement to retrieve images for the current comic.
                 */
                im_stmnt = con.prepareStatement(GET_IMAGES);
                im_stmnt.setInt(1, id);

                rs1 = im_stmnt.executeQuery();
                while(rs1.next()){
                    Image img=new Image(rs1.getInt("ID"), rs1.getBytes("photo"), rs1.getString("photoMediaType"));
                    images.add(img);
                }
                User user = new User(rs.getString("username"), rs.getString("province"), rs.getString("city"));
                Comic comic = new Comic(rs.getString("title"), null, user, images);
                comics.add(comic);
            }
            LOGGER.info("%d top rated found.", comics.size());
        } finally {
            if (rs != null) {
                rs.close();
            }

            if (stmnt != null) {
                stmnt.close();
            }


        }
        this.outputParam = comics;

    }
}

