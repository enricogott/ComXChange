package it.unipd.dei.webapp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.sql.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import it.unipd.dei.webapp.resources.User;

/**
 * Data Access Object for user registration.
 */

public class UserSignupDAO extends AbstractDAO<User>{

    // SQL statement for user registration
    private static final String STATEMENET_REGISTRATION = "insert into comXchange.appUser(name, surname, username" +
            ", psw, province, city, CAP, mail, phone, photo, photoMediaType) values (?, ?, ?, md5(?), ?, ?, ?, ?, ?, ?, ?) RETURNING *";
    private final User user;  // User to be registered

    /**
     * Constructs a UserSignupDAO object.
     *
     * @param con  The database connection
     * @param user The user to be registered
     */
    public UserSignupDAO(final Connection con, final User user) {
        super(con);
        this.user = user;
    }

    /**
     * Performs the user registration operation in the database.
     *
     * @throws Exception if any error occurs during the database access
     */

    @Override
    protected void doAccess() throws Exception {
        PreparedStatement stmnt = null;
        ResultSet rs1 = null;
        User u=null;
        // the results of the search

        try {
            // Prepare the SQL statement
            stmnt = con.prepareStatement(STATEMENET_REGISTRATION);
            // Set parameters for the SQL statement
            stmnt.setString(1, user.getName());
            stmnt.setString(2, user.getSurname());
            stmnt.setString(3, user.getUsername());
            stmnt.setString(4, user.getPassword());  // Assuming the password is already hashed
            stmnt.setObject(5, user.getProvince(), Types.OTHER);
            stmnt.setString(6, user.getCity());
            stmnt.setString(7, user.getCAP());
            stmnt.setString(8, user.getMail());
            if (user.getPhone() != null && !user.getPhone().equals("")) {
                LOGGER.info("Phone value before setting in PreparedStatement: {}", user.getPhone());
                stmnt.setString(9, user.getPhone());
            } else {
                LOGGER.info("Phone value before setting in PreparedStatement: {}", user.getPhone());
                stmnt.setNull(9, Types.VARCHAR);
            }
            stmnt.setBytes(10, user.getPhoto());
            stmnt.setString(11, user.getPhotoMediaType());

            // Execute the SQL statement
            rs1=stmnt.executeQuery();
            // Log the successful registration
            LOGGER.info("User registered {}.", user.getUsername());
            // If registration is successful, create a User object with the retrieved data
            if (rs1.next()) {
                u=new User(rs1.getInt("ID"), rs1.getString("name"), rs1.getString("surname"),rs1.getString("username"),
                        rs1.getString("psw"), rs1.getString("province"), rs1.getString("city"), rs1.getString("cap"), rs1.getString("mail"),
                        rs1.getString("phone"), null, null, rs1.getInt("coins_counter"), rs1.getInt("penalty_counter"));
            }


        } finally {
            // Close the PreparedStatement
            if (stmnt != null) {
                stmnt.close();
            }


        }
        // Store the registered user in the output parameter
        this.outputParam = u;
    }

    }




