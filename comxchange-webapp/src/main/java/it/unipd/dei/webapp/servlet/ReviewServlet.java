package it.unipd.dei.webapp.servlet;


import it.unipd.dei.webapp.dao.*;
import it.unipd.dei.webapp.resources.*;
import it.unipd.dei.webapp.filter.UserFilter;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.message.StringFormattedMessage;
import java.sql.SQLException;


import static java.lang.Integer.parseInt;

/**
 * Servlet for handling reviews submitted by users.
 */

public class ReviewServlet extends AbstractDatabaseServlet{

    /**
     * Handles HTTP POST requests for submitting reviews.
     *
     * @param request  the HttpServletRequest object
     * @param response the HttpServletResponse object
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LogContext.setIPAddress(request.getRemoteAddr());
        LogContext.setResource(request.getRequestURI());
        LogContext.setAction("REQUESTS");
        MexFromApp m= null;
        String op=request.getParameter("operation");
        Integer score_for_lender = null;
        Integer score_for_comic = null;
        Integer score_for_borrower=null;
        int id_negotiation = parseInt(request.getParameter("finished_exchange_id"));
        switch (op){
            case "reviewAsLender":
                String scoreBorrowerParameter = request.getParameter("score_borrower");
                if (scoreBorrowerParameter != null && !scoreBorrowerParameter.equals("")) {
                    score_for_borrower = parseInt(scoreBorrowerParameter);
                    LOGGER.info("review as lender present %d", score_for_borrower);
                }
                reviewAsLender(request, response, id_negotiation, score_for_borrower);
                break;
            case "reviewAsBorrowerLender":
                String scoreLenderParameter = request.getParameter("score_lender");
                if (scoreLenderParameter != null && !scoreLenderParameter.equals("")) {
                    score_for_lender = parseInt(scoreLenderParameter);
                    LOGGER.info("review of lender present %d", score_for_lender);
                }
                reviewAsBorrower(request, response, id_negotiation, score_for_lender, score_for_comic);
                break;
            case "reviewAsBorrower":
                scoreLenderParameter = request.getParameter("score_lender");
                if (scoreLenderParameter != null && !scoreLenderParameter.equals("")) {
                    score_for_lender = parseInt(scoreLenderParameter);
                    LOGGER.info("review of lender present %d", score_for_lender);
                }
                String scoreComicParameter = request.getParameter("score_comic");
                if (scoreComicParameter != null && !scoreComicParameter.equals("")) {
                    score_for_comic = parseInt(scoreComicParameter);
                    LOGGER.info("review of comic present %d", score_for_comic);
                }

                reviewAsBorrower(request, response, id_negotiation, score_for_lender, score_for_comic);
                break;
            default:
                m=new MexFromApp("Unknown operation: ","E4A7", "Unknown operation");

        }
    }

    /**
     * Handles the review submission process when the user is acting as a lender.
     *
     * @param request          the HttpServletRequest object
     * @param response         the HttpServletResponse object
     * @param id_negotiation   the ID of the negotiation
     * @param score_for_borrower the score given to the borrower
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs
     */
    private void reviewAsLender(HttpServletRequest request, HttpServletResponse response, int id_negotiation, Integer score_for_borrower) throws ServletException, IOException {
        // model
        MexFromApp m = null;
        Negotiation neg = null;
        int user_id = Integer.MIN_VALUE;

        //review
        try {
            neg = (Negotiation) new ReviewAsLenderDAO(getConnection(), id_negotiation,score_for_borrower).access();
            if(neg != null) {
                user_id = neg.getLender().getId();
            }
        } catch (SQLException e) {
            m = new MexFromApp("Borrower can't review: unexpected error while accessing the database.", "E5A1",
                    e.getMessage());
            LOGGER.error("Borrower can't review:unexpected error while accessing the database.", e);
        }

        //set the mex
        try {
            request.setAttribute("message", m);
            request.setAttribute("update_negotiation", neg);
            LOGGER.info("user id from review servlet" + user_id);
            request.setAttribute("user_id", user_id); //the user in this case is the logged person = lender

        } catch (Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to review"));
            throw ex;
        } finally {
            // Clean up and forward request
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();

            request.getRequestDispatcher("/jsp/loans_completed.jsp").forward(request, response);
        }
    }

    /**
     * Handles the review submission process when the user is acting as a borrower.
     *
     * @param request          the HttpServletRequest object
     * @param response         the HttpServletResponse object
     * @param id_negotiation   the ID of the negotiation
     * @param score_for_lender the score given to the lender
     * @param score_for_comic  the score given to the comic
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs
     */
    private void reviewAsBorrower(HttpServletRequest request, HttpServletResponse response, int id_negotiation, Integer score_for_lender, Integer score_for_comic) throws ServletException, IOException {

        // model
        MexFromApp m = null;

        //review
        try {
            new ReviewAsBorrowerDAO(getConnection(), id_negotiation,score_for_lender, score_for_comic).access();


        } catch (SQLException e) {
            m = new MexFromApp("Borrower can't review: unexpected error while accessing the database.", "E5A1",
                    e.getMessage());
            LOGGER.error("Borrower can't review:unexpected error while accessing the database.", e);
        }

        //set the mex
        try {
            request.setAttribute("message", m);

        } catch (Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to review"));
            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();

            request.getRequestDispatcher("/jsp/final_status.jsp").forward(request, response);
        }
    }
}
