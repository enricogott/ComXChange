package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.resources.User;
import it.unipd.dei.webapp.resources.MexFromApp;
import it.unipd.dei.webapp.dao.GetUserPersonalInfoDAO;

import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;


/**
 * REST resource for displaying user profile information.
 */

public class DisplayUserProfileRR  extends AbstractRR {
    /**
     * Creates a new REST resource for searching {@code user}s by salary.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
public DisplayUserProfileRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
    super("GET_USER_PROFILE", req, res, con);
}
    /**
     * Serves the HTTP GET request for displaying user profile information.
     *
     * @throws IOException if an I/O error occurs.
     */
    @Override
    protected void doServe() throws IOException {

        User el = null;  // User object to hold retrieved user information
        MexFromApp m = null;  // MexFromApp object for sending error messages

        try {
            // parse the URI path to extract the salary

            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("profile") + 8);

            final Integer id_s = Integer.parseInt(path);

            LogContext.setResource(path);

            // creates a new DAO for accessing the database and searches the user
            el = new GetUserPersonalInfoDAO(con,id_s).access().getOutputParam();
            LOGGER.info("user",id_s);

            if (el != null) {
                // If user is found, send user information in JSON format
                LOGGER.info("User %d successfully retrieved",id_s);
                res.setStatus(HttpServletResponse.SC_OK);
                el.toJSON(res.getOutputStream());
            } else { // it should not happen
                // If user is not found, send an internal server error message
                LOGGER.error("Fatal error while searching User %d.",id_s);
                m = new MexFromApp("User not found.", "E4B5", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (IndexOutOfBoundsException | NumberFormatException ex) {
            // Handling invalid URI format errors
            LOGGER.warn("Cannot search User: wrong format for URI /user/{id}.", ex);
            m = new MexFromApp("Cannot search User: wrong format for URI /user/{id}.", "E4A8",
                    ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            // Handling unexpected database errors
            LOGGER.error("Cannot search user: unexpected database error.", ex);
            m = new MexFromApp("Cannot search user: unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}

