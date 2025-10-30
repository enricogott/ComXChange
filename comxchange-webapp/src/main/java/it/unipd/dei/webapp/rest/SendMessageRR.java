package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.dao.GetUserByNegotiationDAO;
import it.unipd.dei.webapp.dao.SendMexDAO;
import it.unipd.dei.webapp.dao.SendRequestDAO;
import it.unipd.dei.webapp.resources.Message;
import it.unipd.dei.webapp.resources.MexFromApp;
import it.unipd.dei.webapp.resources.User;
import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.EOFException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;

import static java.lang.reflect.Array.get;

/**
 * A REST resource for creating {@link Message}s.
 * This class handles the creation of new messages by processing incoming requests.
 * It extends {@link AbstractRR} to inherit common functionality for handling REST resources.
 *
 * @author comXchange group
 * @version 1.00
 * @since 1.00
 */
public final class SendMessageRR extends AbstractRR {

    /**
     * Creates a new REST resource for sending {@code Message}s.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public SendMessageRR(final HttpServletRequest req, final HttpServletResponse res, Connection con) {
        super("CREATE_MESSAGE", req, res, con);
    }

    /**
     * Handles the logic for serving the REST request to create a new message.
     * Parses the incoming JSON request, validates it, and creates a new message if conditions are met.
     * Handles various error scenarios and sends appropriate responses.
     *
     * @throws IOException if an error occurs in the client/server communication.
     */
    @Override
    protected void doServe() throws IOException {

        //Message to store the output parameters from DAO
        Message n = null;
        // Initialize MexFromApp object
        MexFromApp m = null;
        Map actors = null;

        try {
            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("chat") + 5);

            Integer lender_id = Integer.parseInt(path.split("/")[0]);
            Integer borrower_id = Integer.parseInt(path.split("/")[1]);

            // Parse the incoming JSON request into a Message object
            final Message mex = Message.fromJSON(req.getInputStream());
            // Set LogContext resource for logging
            LogContext.setResource(mex.getId()+"");

            if((lender_id!=mex.getReceiver().getId() && lender_id!=mex.getSender().getId())||(borrower_id!=mex.getReceiver().getId() && borrower_id!=mex.getSender().getId())){
               LOGGER.error("Fatal error while creating Message: user not allowed.");

                m = new MexFromApp("Cannot create the Message: one of the two users is not involved in the negotiation.", "E4B4", null);
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                m.toJSON(res.getOutputStream());
            }else {
                // creates a new DAO for accessing the database and stores the Message
                n = new SendMexDAO(con, mex.getMessage(), mex.getSender().getId(), mex.getReceiver().getId()).access().getOutputParam();


                if (n != null) {
                    // User creation successful
                    LOGGER.info("Message successfully created.");
                    res.setStatus(HttpServletResponse.SC_CREATED);
                    n.toJSON(res.getOutputStream());
                } else { // it should not happen
                    // Unexpected error
                    LOGGER.error("Fatal error while creating Message.");
                    m = new MexFromApp("Cannot create the Message: unexpected error.", "E5A1", null);
                    res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    m.toJSON(res.getOutputStream());
                }
            }
        } catch (EOFException ex) {
            // No Message JSON object found in the request
            LOGGER.warn("Cannot create the Message: no Message JSON object found in the request.", ex);

            m = new MexFromApp("Cannot create the Message: no Message JSON object found in the request.", "E4B9",
                    ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            // Database error
            LOGGER.error("Cannot create the Message: unexpected database error.", ex);

            m = new MexFromApp("Cannot create the Message: unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());

        }
    }


}

