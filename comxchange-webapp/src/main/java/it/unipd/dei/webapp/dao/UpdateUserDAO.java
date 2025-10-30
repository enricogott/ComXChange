package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.resources.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;


/**
 * Data Access Object for updating user information in the database.
 */
public class UpdateUserDAO extends AbstractDAO {

    // SQL statement for updating user information

    private static final String STATEMENT_REGISTRATION = "UPDATE comXchange.appUser SET username = ?, psw = md5(?)," +
            "province = ?,  city = ?, CAP = ?, mail = ?, phone = ?";
    private final User user;  // User object to be updated
    private final int id;  // ID of the user to be updated


    /**
     * Constructs an UpdateUserDAO object.
     *
     * @param con  The database connection
     * @param user The user object with updated information
     * @param id   The ID of the user to be updated
     */
        public UpdateUserDAO(final Connection con, final User user, final int id) {
            super(con);
            this.user = user;
            this.id=id;
        }

    /**
     * Performs the update operation in the database.
     *
     * @throws Exception if any error occurs during the database access
     */
        @Override
        protected void doAccess() throws Exception {
            PreparedStatement stmnt = null;
            PreparedStatement stmnt_no_photo_update = null;
            PreparedStatement stmnt_photo_update = null;
            // the results of the search

            try {
                // Prepare the SQL statement
                stmnt = con.prepareStatement(STATEMENT_REGISTRATION);

                if(user.getPhoto() == null) {
                    String STATEMENT_REGISTRATION_EXISTING_PHOTO = STATEMENT_REGISTRATION + " WHERE id = ?;";
                    stmnt_no_photo_update = con.prepareStatement(STATEMENT_REGISTRATION_EXISTING_PHOTO);

                    stmnt_no_photo_update.setString(1, user.getUsername());
                    stmnt_no_photo_update.setString(2, user.getPassword());  // Assuming the password is already hashed
                    stmnt_no_photo_update.setObject(3, user.getProvince(), Types.OTHER);
                    stmnt_no_photo_update.setString(4, user.getCity());
                    stmnt_no_photo_update.setString(5, user.getCAP());
                    stmnt_no_photo_update.setString(6, user.getMail());
                    stmnt_no_photo_update.setString(7, user.getPhone());
                    stmnt_no_photo_update.setInt(8, id);

                    // Execute the SQL statement
                    stmnt_no_photo_update.execute();
                    // Log the successful update
                    LOGGER.info("User {} information updated but no photo update.", user.getId());
                }

                if(user.getPhoto() != null){
                    String STATEMENT_REGISTRATION_WITHOUT_PHOTO = STATEMENT_REGISTRATION + ", photo=?, photoMediaType = ? WHERE id = ?;";
                    stmnt_photo_update = con.prepareStatement(STATEMENT_REGISTRATION_WITHOUT_PHOTO);

                    stmnt_photo_update.setString(1, user.getUsername());
                    stmnt_photo_update.setString(2, user.getPassword());  // Assuming the password is already hashed
                    stmnt_photo_update.setObject(3, user.getProvince(), Types.OTHER);
                    stmnt_photo_update.setString(4, user.getCity());
                    stmnt_photo_update.setString(5, user.getCAP());
                    stmnt_photo_update.setString(6, user.getMail());
                    stmnt_photo_update.setString(7, user.getPhone());
                    stmnt_photo_update.setBytes(8, user.getPhoto());
                    stmnt_photo_update.setString(9, user.getPhotoMediaType());
                    stmnt_photo_update.setInt(10, id);

                    // Execute the SQL statement
                    stmnt_photo_update.execute();
                    // Log the successful update
                    LOGGER.info("User {} information updated.", user.getId());
                }

            } finally {
                // Close the PreparedStatement
                if (stmnt != null) {
                    stmnt.close();
                }

                if (stmnt_no_photo_update != null){
                    stmnt_no_photo_update.close();
                }

                if(stmnt_photo_update != null){
                    stmnt_photo_update.close();
                }

            }
        }


    }
