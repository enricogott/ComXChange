package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.dao.GetRequestsSentDAO;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.ResourceList;
import it.unipd.dei.webapp.resources.User;
import it.unipd.dei.webapp.resources.MexFromApp;


import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * REST resource for displaying requests sent by a user.
 */
public class DisplayRequestsSentRR  extends AbstractRR {
    /**
     * Creates a new REST resource for displaying requests sent by a user.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public DisplayRequestsSentRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super("GET_REQUESTS_SENT", req, res, con);
    }

    /**
     * Handles the HTTP GET request to display requests sent by a user.
     *
     * This method extracts the user ID from the URI, retrieves the requests sent by that user,
     * and sends the response with the list of requests or appropriate error messages.
     *
     * @throws IOException if an I/O error occurs while handling the request.
     */
    @Override
    protected void doServe() throws IOException {

        ArrayList<Negotiation> n=null;  // List of negotiations sent by the user
        MexFromApp m = null;  // Message to be sent as a response

        try {
            // parse the URI path to extract the salary

            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("sent") + 5);

            final Integer user_id = Integer.parseInt(path);
            // Set the resource for logging context
            LogContext.setResource(path);

            // creates a new DAO for accessing the database and searches the user
            n = new GetRequestsSentDAO(con,user_id).access().getOutputParam();
            LOGGER.info("user",user_id);

            if (n != null & n.size()>0) {
                LOGGER.info("Requests sent by user %d successfully retrieved",user_id);

                res.setStatus(HttpServletResponse.SC_OK);
                new ResourceList(n).toJSON(res.getOutputStream());
            }
            else if (n.size() == 0){
                LOGGER.error("No requests found for user %d.",user_id);
                // Send error response for no requests found
                m = new MexFromApp("No Requests found for this user", "E4B5", "");
                res.setStatus(HttpServletResponse.SC_OK);
                m.toJSON(res.getOutputStream());
            }
            else { // it should not happen
                LOGGER.error("Fatal error while searching Requests of user  %d.,",user_id);
                // Send internal server error response
                m = new MexFromApp("Request not found.", "E5A1", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (IndexOutOfBoundsException | NumberFormatException ex) {
            LOGGER.warn("Cannot search Request(s): wrong format for URI /negotiation/sent/{user_id}.", ex);
            // Send bad request response for invalid URI format
            m = new MexFromApp("Cannot search Request(s): wrong format for URI /negotiation/sent/{user_id}.", "E4A8",
                    ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            LOGGER.error("Cannot search Request(s): unexpected database error.", ex);
            // Send internal server error response for database error
            m = new MexFromApp("Cannot search Request(s): unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}



