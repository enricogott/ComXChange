package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.Image;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO class for loading the photo of a comic from the database.
 */
public final class LoadComicImagesDAO extends AbstractDAO<Image> {

    /**
     * The SQL statement to be executed to load the images of a comic.
     */
    private static final String STATEMENT_LOAD_IMAGES = "SELECT * FROM comXchange.comicImage WHERE id = ?";

    /**
     * The ID of the comic whose images are to be loaded.
     */
    private final int id;

    /**
     * Constructs a new LoadComicImagesDAO object with the given connection and comic ID.
     *
     * @param con The database connection.
     * @param id  The ID of the comic whose images are to be loaded.
     */
    public LoadComicImagesDAO(final Connection con, final int id) {
        super(con);
        this.id = id;
    }

    @Override
    public final void doAccess() throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Image image = null; // Image object to hold the loaded image

        try {
            // Prepare statement to execute the SQL query
            pstmt = con.prepareStatement(STATEMENT_LOAD_IMAGES);
            pstmt.setInt(1, id);

            // Execute the query and retrieve the result set
            rs = pstmt.executeQuery();

            // Check if the result set contains any rows
            if (rs.next()) {
                // Create a new Image object with the loaded image data
                image = new Image(id, rs.getBytes("photo"), rs.getString("photoMediaType"));
                LOGGER.info("Image ID: " + id);
            } else {
                // If no rows found, throw an exception indicating that the image was not found
                throw new SQLException(String.format("Image %d not found.", id), "NOT_FOUND");
            }
        } finally {
            // Close the result set and prepared statement
            if (rs != null) {
                rs.close();
            }
            if (pstmt != null) {
                pstmt.close();
            }
        }

        // Set the output parameter to the loaded image
        this.outputParam = image;
    }
}
