package it.unipd.dei.webapp.dao;

import java.sql.*;

/**
 * DAO (Data Access Object) class for adding a comic to a user's saved favorites in the database.
 * This class extends AbstractDAO and provides functionality to insert a comic into the 'saved' table
 * in the comXchange database, indicating that it has been saved by a specific user.
 *
 * @author comXchange Group
 * @version 1.0
 * @since 1.0
 */
public class AddSavedDAO extends AbstractDAO {
    private static final String STATEMENT_SAVE_COMIC = "INSERT INTO comXchange.saved(appUser, comic) " +
            "VALUES (?, ?)";


    //private static final String STATEMENT_COMIC_ALBUM = "SELECT * from comXchange.comicImage c where c.comic = ?;";

    private final int user_id;
    private final int comic_id;

    /**
     * Creates a new object for storing an employee into the database.
     *
     * @param con the connection to the database.
     * @param comic_id the id of the comic to be saved into favourites.
     * @param user_id the id of the user adding the comic to favourites
     * @throws SQLException if a database access error occurs or this method is called on a closed connection.
     */

    public AddSavedDAO(final Connection con, final int user_id, final int comic_id) throws SQLException {
        super(con);
        this.comic_id = comic_id;
        this.user_id = user_id;
    }

    /**
     * Inserts the comic into the user's saved favorites in the database.
     *
     * @throws SQLException if a database access error occurs or this method is called on a closed connection.
     */
    @Override
    protected final void doAccess() throws SQLException{
        PreparedStatement stmnt=null;
        ResultSet rs=null ;

        try {
            stmnt = con.prepareStatement(STATEMENT_SAVE_COMIC);
            stmnt.setInt(1, user_id);
            stmnt.setInt(2, comic_id);

            rs = stmnt.executeQuery();

        } catch(SQLException e){

            con.rollback();     // If something wrong happens, rollback changes
            throw e;            // And pass the exception to upper caller
        }

       finally {
            if (rs != null) {
                rs.close();
            }

            if (stmnt != null) {
                stmnt.close();
            }

            con.close();
        }
    }
}

