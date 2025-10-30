package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.dao.GetMessagesFromAChatDAO;
import it.unipd.dei.webapp.resources.Message;
import it.unipd.dei.webapp.resources.ResourceList;
import it.unipd.dei.webapp.resources.MexFromApp;


import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;

/**
 * REST resource for displaying the chat between two users.
 */
public class DisplayChatRR  extends AbstractRR {
    /**
     * Creates a new REST resource for displaying the chat between two {@code User}s.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public DisplayChatRR(HttpServletRequest req, HttpServletResponse res, Connection con) {
        super("GET_CHAT", req, res, con);
    }

    /**
     * Handles the HTTP GET request to display the chat of two users.
     *
     * This method extracts the user ID from the URI, retrieves the rchat,
     * and sends the response with the list of messages or appropriate error messages.
     *
     * @throws IOException if an I/O error occurs while handling the request.
     */
    @Override
    protected void doServe() throws IOException {

        ArrayList<Message> n = null;  // List of messages sent by the user
        MexFromApp m = null;  // Message to be sent as a response


        try {
            // parse the URI path to extract the salary
            res.setContentType("application/json");
            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("chat") + 5);


            final Integer neg_id = Integer.parseInt(path);
            // Set the resource for logging context
            LogContext.setResource(path);

            // creates a new DAO for accessing the database and searches the user
            n = new GetMessagesFromAChatDAO(con,neg_id).access().getOutputParam();
            LOGGER.info("negotiation %d",neg_id);

            if (n != null & n.size()>0) {
                LOGGER.info("Messages related to negotiation %d successfully retrieved",neg_id);

                res.setStatus(HttpServletResponse.SC_OK);
                new ResourceList(n).toJSON(res.getOutputStream());
            }
            else if (n.size() == 0){
                LOGGER.error("No messages found for users of negotiation %d.",neg_id);
                // Send error response for no messages found
                m = new MexFromApp("No Messages found for this user", "E5A3", null);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                m.toJSON(res.getOutputStream());
            }
            else { // it should not happen
                LOGGER.error("Fatal error while searching messages related to negotiation  %d.,",neg_id);
                // Send internal server error response
                m = new MexFromApp("Messages not found.", "E5A1", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (IndexOutOfBoundsException | NumberFormatException ex) {
            LOGGER.warn("Cannot search Message(s): wrong format for URI /chat/{neg_id}.", ex);
            // Send bad request response for invalid URI format
            m = new MexFromApp("Cannot search Message(s): wrong format for URI /chat/{neg_id}.", "E4A8",
                    ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            LOGGER.error("Cannot search Message(s): unexpected database error.", ex);
            // Send internal server error response for database error
            m = new MexFromApp("Cannot search Message(s): unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}




