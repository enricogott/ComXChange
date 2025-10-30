package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.dao.ReviewAsBorrowerDAO;
import it.unipd.dei.webapp.resources.MexFromApp;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.rest.AbstractRR;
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
    public final class ReviewAsBorrowerRR extends AbstractRR {

    /**
     * Creates a new REST resource for setting the review borrower-side of a  request {@code Negotiation}.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public ReviewAsBorrowerRR(final HttpServletRequest req, final HttpServletResponse res, Connection con) {
        super("REVIEW AS BORROWER", req, res, con);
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
            // --> rest/negotiation/review/{user_id}/{neg_id}/asBorrower/{target}/...
            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("review") + 7);
            String[] splitted_path = path.split("/");

            Integer user_id = Integer.parseInt(path.split("/")[0]);
            Integer neg_id = Integer.parseInt(path.split("/")[1]);
            String target = path.split("/")[3];

            // the request URL could be:
            // --> rest/negotiation/review/{user_id}/{neg_id}/asBorrower/forLender/{lender_score}
            // --> rest/negotiation/review/{user_id}/{neg_id}/asBorrower/forComic/{comic_score}
            // --> rest/negotiation/review/{user_id}/{neg_id}/asBorrower/forLender/{lender_score}/forComic/{comic_score}
            if (target.equals("forComic")) {

                // (1) review only for the comic
                Integer score_comic =Integer.parseInt(path.split("/")[4]);
                n = (Negotiation) new ReviewAsBorrowerDAO(con, neg_id,null, score_comic).access().getOutputParam();

            } else if (target.equals("forLender")) {
                if (splitted_path.length == 5) {

                    // (2) review only for the lender
                    Integer score_lender =Integer.parseInt(path.split("/")[4]);
                    n = (Negotiation) new ReviewAsBorrowerDAO(con, neg_id,score_lender, null).access().getOutputParam();

                } else {

                    // (3) it will be 7 --> (check done by the restDispatchlerServlet) review for both
                    Integer score_lender =Integer.parseInt(path.split("/")[4]);
                    String target2 = path.split("/")[5];
                    if (target2.equals("forComic")) {
                        Integer score_comic = Integer.parseInt(path.split("/")[6]);
                        n = (Negotiation) new ReviewAsBorrowerDAO(con, neg_id,score_lender, score_comic).access().getOutputParam();
                    } else {
                        LOGGER.warn("Wrong format for URI rest/negotiation/review/{user_id}/{neg_id}/asBorrower/etc...: wrong url specified. Requested URI: %s.", req.getRequestURI());

                        m = new MexFromApp("Wrong format for URI  /rest/negotiation/review/{userid}/{neg_id}/asBorrower/etc...: wrong url specified.", "E4A8",
                                String.format("Requested URI: %s.", req.getRequestURI()));
                        res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        m.toJSON(res.getOutputStream());
                    }
                }
            } else {
                LOGGER.warn("Wrong format for URI rest/negotiation/review/{user_id}/{neg_id}/{field}/etc...: wrong url specified. Requested URI: %s.", req.getRequestURI());

                m = new MexFromApp("Wrong format for URI  /rest/negotiation/review/{userid}/{neg_id}/{field}/{status}: wrong url specified.", "E4A8",
                        String.format("Requested URI: %s.", req.getRequestURI()));
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                m.toJSON(res.getOutputStream());
            }

            //CHECK IF DAO HAS RETURNED THE NEGOTIATION
            if (n != null ) {
                LOGGER.info("Request %d successfully updated - reviewAsBorrower set",neg_id);
                LOGGER.info("neg id %d", n.getId());
                res.setStatus(HttpServletResponse.SC_OK);
                n.toJSON(res.getOutputStream());
            }

            else {
                // Negotiation not found, should not happen
                LOGGER.error("Fatal error while setting reviewAsBorrower of Negotiation %d.,",neg_id);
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
            LOGGER.error("Cannot set the reviewAsBorrower field: unexpected database error.", ex);
            m = new MexFromApp("Cannot set the reviewAsLender field: unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }


}

