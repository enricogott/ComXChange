package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Image;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;

/**
 * Data Access Object (DAO) for updating comic information in the database.
 */
public class UpdateComicDAO extends AbstractDAO {

    // SQL statement to update comic information
    private static final String STATEMENT_UPDATE = "UPDATE comXchange.Comic SET ISBN = ?, title = ?," +
            "publishing_house = ?,  publishing_year = ?, collection = ?, comic_number = ?, category = ?, wear_state=? WHERE id = ?;";

    // SQL statement to remove images associated with a comic
    private static final String STATEMENT_REMOVE_IMAGES = "DELETE FROM comXchange.comicImage WHERE comic = ?;";

    //private static final String STATEMENT_UPDATE_IMAGES = "UPDATE comXchange.comicImage SET photo = ?, photoMediaType = ? WHERE comic = ?";

    // SQL statement to insert images associated with a comic
    private static final String STATEMENT_INSERT_IMAGES = "INSERT INTO comXchange.comicImage (photo, photoMediaType, comic) VALUES (?, ?, ?)";

    // The comic object to be updated
    private final Comic comic;

    // The ID of the comic to be updated
    private final int comic_id;

    /**
     * Constructs a new UpdateComicDAO with the specified connection, comic object, and comic ID.
     *
     * @param con      the database connection
     * @param comic    the comic object containing updated information
     * @param comic_id the ID of the comic to be updated
     */
    public UpdateComicDAO(final Connection con, final Comic comic, final int comic_id) {
        super(con);
        this.comic = comic;
        this.comic_id=comic_id;
    }

    /**
     * Performs the update operation on the database.
     *
     * @throws Exception if an error occurs during database access
     */
    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt = null, add_i_stmnt = null, rmv_i_stmnt = null;

        try {

            // Update comic information
            stmnt = con.prepareStatement(STATEMENT_UPDATE);
            stmnt.setString(1, comic.getIsbn());
            stmnt.setString(2, comic.getTitle());
            stmnt.setString(3, comic.getPublishingHouse());
            stmnt.setInt(4, comic.getYear());
            stmnt.setString(5, comic.getCollection());
            stmnt.setInt(6, comic.getComic_number());
            stmnt.setObject(7, comic.getCategory(), Types.OTHER);
            stmnt.setObject(8, comic.getWearState(), Types.OTHER);
            stmnt.setInt(9, comic_id);

            stmnt.execute();
            if( ! this.comic.getAlbum().isEmpty() ) {
                // Remove existing images associated with the comic
                rmv_i_stmnt = con.prepareStatement(STATEMENT_REMOVE_IMAGES);
                rmv_i_stmnt.setInt(1, comic_id);
                rmv_i_stmnt.execute();

                // Insert new images associated with the comic
                for (Image image : this.comic.getAlbum()) {
                    add_i_stmnt = con.prepareStatement(STATEMENT_INSERT_IMAGES);
                    add_i_stmnt.setBytes(1, image.getPhoto());
                    add_i_stmnt.setString(2, image.getPhotoMediaType());
                    add_i_stmnt.setInt(3, comic_id);
                    add_i_stmnt.execute();
                }
            }

            LOGGER.info("Comic information updated {}.", comic.getId());
        } finally {

            if (stmnt != null) {
                stmnt.close();
            }

            if (rmv_i_stmnt != null) {
                rmv_i_stmnt.close();
            }

            if (add_i_stmnt != null) {
                add_i_stmnt.close();
            }

        }
    }
}
