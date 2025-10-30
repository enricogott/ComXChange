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


/**
 * DAO class for retrieving user information along with visible comics from the database.
 */
public class GetUserInfoAndVisibleComicsDAO extends AbstractDAO<ArrayList<Comic>> {
    private static final String STATEMENT_USER_PERSONAL_INFO = "SELECT u.username, u.name, u.surname, u.mail, " +
            "u.province, u.city, u.photo as user_photo, u.photoMediaType as user_media_type, c.title, c.ID as comic_id " +
            "FROM comXchange.appUser u LEFT JOIN comXchange.comic c ON u.ID = c.appUser " +
            "WHERE u.ID = ? AND c.visible is TRUE;";

    //private static final String STATEMENT_COMIC_ALBUM = "SELECT i.ID, i.photo, i.photoMediaType from comXchange.comicImage as i JOIN comXchange.comic as c ON c.ID = i.comic where c.appUser = ?;";
    private static final String STATEMENT_COMIC_ALBUM = "SELECT * from comXchange.comicImage c where c.comic = ?;";
    private final int id_user;
    public GetUserInfoAndVisibleComicsDAO(final Connection con, final int id) {
        super(con);
        this.id_user = id;
    }

    /**
     * Performs the database access operation to retrieve user information
     * and visible comics associated with the specified user ID.
     * @throws Exception if an error occurs during database access.
     */

    @Override

    protected void doAccess() throws Exception {
        // Initialize prepared statements and result sets
        PreparedStatement get_personal_info_and_comics = null;
        ResultSet rs = null;
        PreparedStatement get_images = null;
        ResultSet im = null;
        // Initialize variables to hold user information and visible comics
        User user;
        ArrayList<Comic> visible_comics = new ArrayList<>();

        try {
            // Prepare statement to fetch user personal information and visible comics
            get_personal_info_and_comics = con.prepareStatement(STATEMENT_USER_PERSONAL_INFO);
            get_personal_info_and_comics.setInt(1, id_user);
            // Execute the query to retrieve user information and visible comics
            rs = get_personal_info_and_comics.executeQuery();
            // Iterate over the result set to process each user and associated visible comics
            while(rs.next()){
                // Create a new User object with fetched user information
                user=new User(id_user, rs.getString("name"), rs.getString("surname"), rs.getString("username"),
                        null, rs.getString("province"), rs.getString("city"), null, rs.getString("mail"),
                        null, rs.getBytes("user_photo"), rs.getString("user_media_type"), Integer.MIN_VALUE, Integer.MIN_VALUE);

                // Log the username of the user being processed
                LOGGER.info("lender username" + user.getUsername());
                // Extract the comic ID associated with the user
                int comic_id=rs.getInt("comic_id");
                ArrayList<Image> images = new ArrayList<>();
                // Prepare statement to fetch images associated with the current comic
                get_images = con.prepareStatement((STATEMENT_COMIC_ALBUM));
                //get_images.setInt(1, id_user);
                get_images.setInt(1, comic_id);
                im = get_images.executeQuery();
                // Iterate over the result set of images to create Image objects
                while(im.next()){
                    // Create a new Image object with fetched image information
                    Image img=new Image(im.getInt("ID"), im.getBytes("photo"), im.getString("photoMediaType"));
                    // Log the ID of the image being added
                    LOGGER.info("id image added " + im.getInt("ID"));
                    // Add the Image object to the list of images associated with the comic
                    images.add(img);
                }

                // Create a new Comic object with fetched comic information, user, and associated images
                Comic comic = new Comic(comic_id, rs.getString("Title"), null, null,null, user, images );
                // Add the Comic object to the list of visible comics
                visible_comics.add(comic);
            }

        } finally {
            // Close result set, prepared statements, and connection in a final block to ensure resources are released
            if (rs != null) {
                rs.close();
            }

            if (get_personal_info_and_comics != null) {
                get_personal_info_and_comics.close();
            }
            if (get_images != null) {
                get_images.close();
            }
            if (im != null) {
                im.close();
            }

            con.close();
        }
        // Set the output parameter to the list of visible comics
        this.outputParam = visible_comics;
        // Log that visible comics have been returned
        LOGGER.info("visible comics returned");
    }
}

