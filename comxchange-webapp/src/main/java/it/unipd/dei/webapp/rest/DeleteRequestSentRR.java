package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.dao.RemoveRequestSentDAO;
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
 * A REST resource for deleting a sent request {@link Negotiation}.
 * This class handles the deletion of a sent negotiation request by processing incoming requests.
 * It extends {@link AbstractRR} to inherit common functionality for handling REST resources.
 * The deletion is based on the negotiation ID and user ID provided in the URI path.
 *
 * @author comXchange group
 * @version 1.00
 * @since 1.00
 */
public final class DeleteRequestSentRR extends AbstractRR {

    /**
     * Creates a new REST resource for deleting a  request {@code Negotiation}.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public DeleteRequestSentRR(final HttpServletRequest req, final HttpServletResponse res, Connection con) {
        super("DELETE_REQUEST_SENT", req, res, con);
    }

    /**
     * Handles the logic for serving the REST request to delete a sent negotiation request.
     * Parses the URI path to extract the user ID and negotiation ID.
     * Deletes the negotiation request from the database.
     * Handles various error scenarios and sends appropriate responses.
     *
     * @throws IOException if an error occurs in the client/server communication.
     */
    @Override
    protected void doServe() throws IOException {
        // Initialize Negotiation and MexFromApp objects
        Negotiation n = null;
        MexFromApp m = null;

        try {
            // parse the URI path to extract the user and negotiation id

            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("sent") + 5);
            Integer user_id = Integer.parseInt(path.split("/")[0]);
            Integer neg_id = Integer.parseInt(path.split("/")[1]);
            // Set LogContext resource for logging
            LogContext.setResource(path);
            LogContext.setResource(path.split("/")[1]);

            // creates a new DAO for accessing the database and search for negotiations
            n = (Negotiation) new RemoveRequestSentDAO(con, neg_id).access().getOutputParam();




            if (n != null ) {
                // Negotiation request successfully deleted
                LOGGER.info("Request %d successfully deleted",neg_id);
                LOGGER.info("neg id %d", n.getId());
                res.setStatus(HttpServletResponse.SC_OK);
                n.toJSON(res.getOutputStream());
            }

            else {
                // Negotiation not found, should not happen
                LOGGER.error("Fatal error while deleting Negotiation %d.,",neg_id);
                m = new MexFromApp("Negotiation not found.", "E5A5", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (IndexOutOfBoundsException | NumberFormatException ex) {
            // Wrong format for URI
            LOGGER.warn("Cannot search Negotiation(s): wrong format for URI /negotiation/sent/{user_id}/{neg_id}.", ex);
            m = new MexFromApp("Cannot search Negotiation(s): wrong format for URI /negotiation/sent/{user_id}/{neg_id}.", "E4A8",
                    ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            //Database error
            LOGGER.error("Cannot delete the Negotiation(s): unexpected database error.", ex);
            m = new MexFromApp("Cannot delete the Negotiation(s): unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }


}

