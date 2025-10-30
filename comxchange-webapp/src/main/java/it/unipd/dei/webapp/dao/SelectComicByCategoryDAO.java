package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Image;
import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

//DA SISTEMARE

/**
 * This class implements the DAO responsible to retrieve comics filtered by category.
 */
public class SelectComicByCategoryDAO extends AbstractDAO<ArrayList<ArrayList<Comic>>> {
    private static final String SELECT_BY_CATEGORY = "SELECT  c.ID, c.title,  u.username, u.province, u.city " +
            "FROM comXchange.comic c " +
            "JOIN comXchange.appUser u ON c.appUser = u.ID " +
            "WHERE c.category = CAST(? AS comXchange.COMIC_CATEGORY) AND c.visible = TRUE";

    private static final String GET_IMAGES = "SELECT  i.ID, i.photo, i.photoMediaType " +
            "FROM comXchange.comicImage i " +
            "WHERE i.comic= ?";


    /**
     * Constructor for this DAO class.
     *
     * @param con The connection to the database.
     */
    public SelectComicByCategoryDAO(final Connection con) {
        super(con);

    }

    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement stmnt = null, im_stmnt=null;
        ResultSet rs = null, rs1=null;
        ArrayList<ArrayList<Comic>> home=new ArrayList<>();

        String[] categories={"comic", "manga", "graphic novel"};
        try {
            for(int i=0;i<3;i++){
                ArrayList<Comic> comics = new ArrayList<>();
                stmnt = con.prepareStatement(SELECT_BY_CATEGORY);
                stmnt.setString(1, categories[i]);
                LOGGER.info("For category {categories[i]}");

                rs = stmnt.executeQuery();
                while (rs.next()) {
                    LOGGER.info("C'è qualcosa");
                    ArrayList<Image> images=new ArrayList<>();
                    int id=rs.getInt("ID");
                    im_stmnt = con.prepareStatement(GET_IMAGES);
                    im_stmnt.setInt(1, id);

                    rs1 = im_stmnt.executeQuery();
                    while(rs1.next()){
                        Image img=new Image(rs1.getInt("ID"), rs1.getBytes("photo"), rs1.getString("photoMediaType"));
                        images.add(img);
                    }
                    User user = new User(rs.getString("username"),rs.getString("province"), rs.getString("city"));
                    Comic comic = new Comic(rs.getInt("ID"), null, rs.getString("title"), null, Integer.MIN_VALUE, null,Integer.MIN_VALUE, Double.MIN_VALUE, false, null,  categories[i], false, images,user);
                    comics.add(comic);
                }
                LOGGER.info("For category found %d.", comics.size());
                home.add(comics);
            }


        } finally {
            if (rs != null) {
                rs.close();
            }

            if (stmnt != null) {
                stmnt.close();
            }

            if (rs1 != null) {
                rs.close();
            }

            if (im_stmnt != null) {
                stmnt.close();
            }


        }
        this.outputParam = home;

    }
}
