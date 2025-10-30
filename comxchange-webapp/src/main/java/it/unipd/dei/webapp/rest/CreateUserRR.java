package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.dao.UserSignupDAO;
import it.unipd.dei.webapp.resources.User;
import it.unipd.dei.webapp.resources.MexFromApp;
import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.EOFException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * A REST resource for creating {@link User}s.
 * This class handles the creation of new users by processing incoming requests.
 * It extends {@link AbstractRR} to inherit common functionality for handling REST resources.
 *
 * @author comXchange group
 * @version 1.00
 * @since 1.00
 */
public final class CreateUserRR extends AbstractRR {

    /**
     * Creates a new REST resource for creating {@code User}s.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public CreateUserRR(final HttpServletRequest req, final HttpServletResponse res, Connection con) {
        super("CREATE_USER", req, res, con);
    }

    /**
     * Handles the logic for serving the REST request to create a new user.
     * Parses the incoming JSON request, validates it, and creates a new user if conditions are met.
     * Handles various error scenarios and sends appropriate responses.
     *
     * @throws IOException if an error occurs in the client/server communication.
     */
    @Override
    protected void doServe() throws IOException {
        // Initialize User and MexFromApp objects
        User u = null;
        MexFromApp m = null;

        try {
            // Parse the incoming JSON request into a User object
            final User user = User.fromJSON(req.getInputStream());
            // Set LogContext resource for logging
            LogContext.setResource(user.getUsername());

            // creates a new DAO for accessing the database and stores the User
            u = new UserSignupDAO(con, user).access().getOutputParam();

            if (u != null) {
                // User creation successful
                LOGGER.info("User successfully created.");
                res.setStatus(HttpServletResponse.SC_CREATED);
                u.toJSON(res.getOutputStream());
            } else { // it should not happen
                // Unexpected error
                LOGGER.error("Fatal error while creating User.");
                m = new MexFromApp("Cannot create the User: unexpected error.", "E5A1", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (EOFException ex) {
            // No User JSON object found in the request
            LOGGER.warn("Cannot create the User: no User JSON object found in the request.", ex);
            m = new MexFromApp("Cannot create the User: no User JSON object found in the request.", "E4B9",
                    ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            // Handle different SQL error scenarios
            if ("23505".equals(ex.getSQLState())) {
                // User already exists in the database
                LOGGER.warn("Cannot create the User: it already exists.");
                m = new MexFromApp("Cannot create the User: it already exists.", "E4B6", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_CONFLICT);
                m.toJSON(res.getOutputStream());
            } else {
                // Unexpected database error
                LOGGER.error("Cannot create the User: unexpected database error.", ex);
                m = new MexFromApp("Cannot create the User: unexpected database error.", "E5A1", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        }
    }


}

