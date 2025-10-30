package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.dao.GetRequestsReceivedDAO;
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
 * REST resource for displaying requests received by a user for a specific comic.
 */

public class DisplayRequestsReceivedRR  extends AbstractRR {
    /**
     * Creates a new REST resource for searching {@code user}s by salary.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public DisplayRequestsReceivedRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super("GET_REQUESTS_RECEIVED", req, res, con);
    }

    /**
     * Handles the HTTP GET request to display requests received by a user for a specific comic.
     *
     * @throws IOException if an I/O error occurs while processing the request.
     */

    @Override
    protected void doServe() throws IOException {

        ArrayList<Negotiation> n=null;  // List of negotiations
        MexFromApp m = null;  // Message from the application

        try {
            // parse the URI path to extract the salary

            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("received") + 9);
            Integer user_id = Integer.parseInt(path.split("/")[0]);
            Integer comic_id = Integer.parseInt(path.split("/")[1]);

            // Set the resource path for logging context
            LogContext.setResource(path);

            // creates a new DAO for accessing the database and searches the user
            n = new GetRequestsReceivedDAO(con,comic_id,user_id).access().getOutputParam();
            LOGGER.info("user %d, comic %d",user_id, comic_id);

            if (n != null & n.size()>0) {
                LOGGER.info("Requests received by user %d for comic %dsuccessfully retrieved",user_id, comic_id);
                // Send JSON response with list of negotiations
                res.setStatus(HttpServletResponse.SC_OK);
                new ResourceList(n).toJSON(res.getOutputStream());
            }
            else if (n.size() == 0){
                LOGGER.error("No requests found for user %d for comic %d.",user_id, comic_id);
                // Send JSON response with error message
                m = new MexFromApp("No requests found for this user and comic", "E4B5", null );
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                m.toJSON(res.getOutputStream());
            }
            else { // it should not happen
                LOGGER.error("Fatal error while searching Requests of user  %d.,",user_id);
                // Send JSON response with error message
                m = new MexFromApp("Requests not found.", "E5A1", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (IndexOutOfBoundsException | NumberFormatException ex) {
            LOGGER.warn("Cannot search Requests(s): wrong format for URI /negotiation/received/{userid}/{comicid}.", ex);
            // Send JSON response with error message
            m = new MexFromApp("Cannot search Requests(s): wrong format for URI /negotiation/received/{userid}/{comicid}.", "E4A8",
                    ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            LOGGER.error("Cannot search Requests(s): unexpected database error.", ex);
            // Send JSON response with error message
            m = new MexFromApp("Cannot search Requests(s): unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}



