package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.dao.ReviewAsLenderDAO;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.MexFromApp;
import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
/**
 * A REST resource for updating the review lender-size of a request {@link Negotiation}.
 * It extends {@link AbstractRR} to inherit common functionality for handling REST resources.
 * The update is based on the negotiation ID, the  score of the reviews and user ID provided in the URI path.
 *
 * @author comXchange group
 * @version 1.00
 * @since 1.00
 */
public final class ReviewAsLenderRR extends AbstractRR {

    /**
     * Creates a new REST resource for setting the review lender-side of a  request {@code Negotiation}.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public ReviewAsLenderRR(final HttpServletRequest req, final HttpServletResponse res, Connection con) {
        super("REVIEW AS LENDER", req, res, con);
    }

    /**
     * Parses the URI path to extract the user ID and negotiation ID and the status.
     * Update the negotiation review field from the database accordingly to the status.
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
            // parse the URI path to extract the user, the negotiation id and the status
            // the request URI is: /negotiation/review/{user_id}/{neg_id}/asLender/{score_borrower}

            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("review") + 7);
            Integer user_id = Integer.parseInt(path.split("/")[0]);
            Integer neg_id = Integer.parseInt(path.split("/")[1]);
            Integer score_borrower =Integer.parseInt(path.split("/")[3]);
            LOGGER.info("user %d neg %d  score %d ", user_id, neg_id, score_borrower);
            // Set LogContext resource for logging
            LogContext.setResource(path);
            LogContext.setResource(path.split("/")[1]);
            // creates a new DAO to set the comic delivery field
            n = (Negotiation) new ReviewAsLenderDAO(con, neg_id, score_borrower).access().getOutputParam();

            if (n != null ) {
                LOGGER.info("Request %d successfully updated - comicDelivery set",neg_id);
                LOGGER.info("neg id %d", n.getId());
                res.setStatus(HttpServletResponse.SC_OK);
                n.toJSON(res.getOutputStream());
            }

            else {
                // Negotiation not found, should not happen
                LOGGER.error("Fatal error while setting comicDelivery of Negotiation %d.,",neg_id);
                m = new MexFromApp("Negotiation not found.", "E5A5", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (IndexOutOfBoundsException | NumberFormatException ex) {
            // Wrong format for URI
            LOGGER.warn("Cannot search Negotiation(s): wrong format for URI /negotiation/review/{user_id}/{neg_id}/asLender/{score}.", ex);
            m = new MexFromApp("Cannot search Negotiation(s): wrong format for URI /negotiation/review/{user_id}/{neg_id}/asLender/{score}.", "E4A8",
                    ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            //Database error
            LOGGER.error("Cannot set the reviewAsLender field: unexpected database error.", ex);
            m = new MexFromApp("Cannot set the reviewAsLender field: unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }

}


