package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.dao.SendRequestDAO;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.MexFromApp;
import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.EOFException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

import static java.lang.reflect.Array.get;

/**
 * A REST resource for creating {@link Negotiation}s.
 * This class handles the creation of new negotiations by processing incoming requests.
 * It extends {@link AbstractRR} to inherit common functionality for handling REST resources.
 *
 * @author comXchange group
 * @version 1.00
 * @since 1.00
 */
public final class CreateNegotiationRR extends AbstractRR {

    /**
     * Creates a new REST resource for creating {@code Negotiation}s.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public CreateNegotiationRR(final HttpServletRequest req, final HttpServletResponse res, Connection con) {
        super("CREATE_Negotiation", req, res, con);
    }

    /**
     * Handles the logic for serving the REST request to create a new negotiation.
     * Parses the incoming JSON request, validates it, and creates a new negotiation if conditions are met.
     * Handles various error scenarios and sends appropriate responses.
     *
     * @throws IOException if an error occurs in the client/server communication.
     */
    @Override
    protected void doServe() throws IOException {

        // ArrayList to store the output parameters from DAO
        ArrayList<Boolean> n = new ArrayList();
        // Initialize MexFromApp object
        MexFromApp m = null;

        try {
            // Parse the incoming JSON request into a Negotiation object
            final Negotiation negotiation = Negotiation.fromJSON(req.getInputStream());
            // Set LogContext resource for logging
            LogContext.setResource(negotiation.getId()+"");

            // creates a new DAO for accessing the database and stores the Negotiation
            n = new SendRequestDAO(con, negotiation.getComic().getId(), negotiation.getLender().getId(), negotiation.getBorrower().getId()).access().getOutputParam();

            //A Negotiation can be created only if the user has enough coins and no negotiation with these parameters already exists
            if (n.get(0) != false && n.get(1) != true) {
                LOGGER.info("Negotiation successfully created.");

                res.setStatus(HttpServletResponse.SC_CREATED);
                negotiation.toJSON(res.getOutputStream());
            } else if(n.get(0) == false){
                // Not enough coins to create negotiation
                LOGGER.error("Fatal error while creating Negotiation.");

                m = new MexFromApp("Cannot create the Negotiation: Not enough coins.", "E4B7", null);
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                m.toJSON(res.getOutputStream());
            }else if(n.get(1) == true){
                // Negotiation already exists
                LOGGER.error("Fatal error while creating Negotiation.");

                m = new MexFromApp("Cannot create the Negotiation: A negotiation already exists.", "E4B6", null);
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                m.toJSON(res.getOutputStream());
            }
            else { // it should not happen
                LOGGER.error("Fatal error while creating Negotiation.");

                m = new MexFromApp("Cannot create the Negotiation: unexpected error.", "E5A1", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (EOFException ex) {
            // No Negotiation JSON object found in the request
            LOGGER.warn("Cannot create the Negotiation: no Negotiation JSON object found in the request.", ex);

            m = new MexFromApp("Cannot create the Negotiation: no Negotiation JSON object found in the request.", "E4B9",
                    ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            // Database error
                LOGGER.error("Cannot create the Negotiation: unexpected database error.", ex);

                m = new MexFromApp("Cannot create the Negotiation: unexpected database error.", "E5A1", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());

        }
    }


}


