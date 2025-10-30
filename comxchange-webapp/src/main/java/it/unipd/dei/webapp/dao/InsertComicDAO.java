package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.Image;

import java.sql.*;

/**
 * Class that allow to do operations about Comics in the database.
 *
 * @author comXchange Group
 * @version 1.0
 * @since 1.0
 */

/**
 * DAO class for inserting a comic and its associated images into the database.
 */
public class InsertComicDAO extends AbstractDAO {
    // SQL statement for creating a new comic entry and returning its ID
    private static final String STATEMENT_COMIC_CREATION = "INSERT INTO comXchange.Comic (ISBN, title, publishing_house, publishing_year, collection, comic_number, category, wear_state, appUser) VALUES (?, ?, ?, ?, ?, ?, ?, ?,?) RETURNING ID";
    // SQL statement for adding images associated with a comic
    private static final String STATEMENT_ADD_IMAGES = "insert into comXchange.comicImage (comic, photo, photoMediaType) " +
            "values (?,?,?)";

    private final Comic comic;  // Comic to be inserted into the database

    /**
     * Creates a new object for storing a comic into the database.
     *
     * @param con   the connection to the database.
     * @param comic the comic to be stored into the database.
     * @throws SQLException if a database access error occurs.
     */
    public InsertComicDAO(final Connection con, final Comic comic) throws SQLException {
        super(con);
        con.setAutoCommit(false);  // Set auto-commit to false for transaction control
        // Validate input: comic must not be null
        if (comic == null) {
            LOGGER.error("The comic cannot be null.");
            throw new NullPointerException("The comic cannot be null.");
        }

        this.comic = comic;
    }


    @Override
    protected final void doAccess() throws SQLException{

        PreparedStatement com_stmt = null, im_stmt=null;
        ResultSet generatedKeys = null;

        try {
            // Prepare statement to insert comic into the database
            com_stmt = con.prepareStatement(STATEMENT_COMIC_CREATION);
            com_stmt.setString(1, comic.getIsbn());
            com_stmt.setString(2, comic.getTitle());
            com_stmt.setString(3, comic.getPublishingHouse());
            com_stmt.setInt(4, comic.getYear());
            com_stmt.setString(5, comic.getCollection());
            // Check if comic_number is Integer.MIN_VALUE, if so, set it to null in the database
            if (comic.getComic_number() == Integer.MIN_VALUE) {
                com_stmt.setNull(6, Types.INTEGER);
            } else {
                com_stmt.setInt(6, comic.getComic_number());
            }

            com_stmt.setObject(7, comic.getCategory(), Types.OTHER);
            com_stmt.setObject(8, comic.getWearState(), Types.OTHER);
            com_stmt.setInt(9, comic.getUser().getId());

            // Execute the statement to insert the comic
            com_stmt.execute();

            // Retrieve the generated comic ID
            LOGGER.info("Comic %d successfully stored in the database.", comic.getId());
            generatedKeys = com_stmt.getResultSet();
            int comicId = -1;
            if (generatedKeys.next()) {
                //comicId = generatedKeys.getInt(1);
                comicId = generatedKeys.getInt(1);

            } else {
                throw new SQLException("Failed to retrieve generated comic ID");
            }
            // Iterate over the comic's images and add them to the database
            for(Image image:this.comic.getAlbum()){
                im_stmt=con.prepareStatement(STATEMENT_ADD_IMAGES);
                im_stmt.setInt(1, comicId);
                im_stmt.setBytes(2, image.getPhoto());
                im_stmt.setString(3, image.getPhotoMediaType());
                im_stmt.execute();
            }
            // Commit the transaction
            con.commit();


        } catch(SQLException e){
            // If an error occurs, rollback changes and propagate the exception
            con.rollback();     // If something wrong happens, rollback changes
            throw e;            // And pass the exception to upper caller
        }
        finally {

            // Restore auto-commit to true and close resources
            con.setAutoCommit(true);
            if (com_stmt != null) {
                com_stmt.close();
            }
            if (im_stmt != null) {
                im_stmt.close();
            }
            if (generatedKeys != null) {
                generatedKeys.close();
            }
        }
    }
}
