package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.dao.*;
import it.unipd.dei.webapp.filter.UserFilter;
import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.MexFromApp;
import it.unipd.dei.webapp.resources.Negotiation;
import it.unipd.dei.webapp.resources.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.message.StringFormattedMessage;

import java.awt.datatransfer.MimeTypeParseException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static java.lang.Integer.parseInt;

/**
 * Servlet for managing user interests including requests sent, exchanges in progress, and exchanges final status.
 */

@WebServlet(name = "MyInterestsServlet", value = "/my-interests/*")
public class MyInterestsServlet extends AbstractDatabaseServlet {

    /**
     * Handles GET requests for managing user interests.
     *
     * @param request  the HTTP request from the client.
     * @param response the HTTP response from the server.
     * @throws ServletException if any error occurs while executing the servlet.
     * @throws IOException      if any error occurs in the client/server communication.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Set log context
        LogContext.setIPAddress(request.getRemoteAddr());
        LogContext.setResource(request.getRequestURI());
        LogContext.setAction("MY INTERESTS");

        String page = request.getRequestURI();
        page = page.substring(page.lastIndexOf("my-interests") + 13);
        LOGGER.info("page of my interests %s", page);

        // Process the request based on the page
        switch (page) {

            case "requests-sent":
                getRequestsSent(request, response);
                break;
            case "in-progress":
                getExchangesInProgress(request, response);
                break;
            case "final-status":
                getExchangesFinalStatus(request, response);
                break;

            default:
                MexFromApp m = new MexFromApp("Unknown operation", "E4A7", "Operation not implemented");
                LOGGER.error("stacktrace {}:", m.getMessage());
        }
    }

    /**
     * Handles POST requests for managing user interests.
     *
     * @param request  the HTTP request from the client.
     * @param response the HTTP response from the server.
     * @throws ServletException if any error occurs while executing the servlet.
     * @throws IOException      if any error occurs in the client/server communication.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Set log context
        LogContext.setIPAddress(request.getRemoteAddr());
        LogContext.setResource(request.getRequestURI());
        LogContext.setAction("MY INTERESTS");

        String page = request.getRequestURI();
        page = page.substring(page.lastIndexOf("my-interests") + 13);
        LOGGER.info("op {}", page);

        // Process the request based on the page
        switch (page) {

            case "requests-sent":
                String delete_request = request.getParameter("remove");
                if(delete_request.equalsIgnoreCase("True")){
                    removeRequestSent(request, response);
                }

            case "in-progress":
                String delivery_ack = request.getParameter("delivery_ack");
                try {
                    setDeliveryAck(request, response, delivery_ack);
                } catch (SQLException e) {
                    MexFromApp m = new MexFromApp("Cannot set the delivery ack: unexpected error while accessing the database.", "E5A1",
                            e.getMessage());
                    LOGGER.error("Cannot set the delivery ack: unexpected error while accessing the database.", e);
                    request.setAttribute("message", m);
                }


            /*case "final-status/review":
                reviewAsBorrower(request, response);
                break;*/

            default:
                MexFromApp m = new MexFromApp("Unknown operation", "E4A7", "Operation not implemented");
                LOGGER.error("stacktrace {}:", m.getMessage());
        }
    }

    /**
     * Retrieves the current user's ID.
     *
     * @param req  the HTTP request from the client.
     * @param res  the HTTP response from the server.
     * @return the ID of the current user.
     * @throws ServletException if any error occurs while executing the servlet.
     * @throws SQLException     if an SQL exception occurs.
     * @throws IOException      if any error occurs in the client/server communication.
     */

    private int getCurrentUserId(HttpServletRequest req, HttpServletResponse res) throws ServletException, SQLException, IOException {
        int user_id = -1;

        final HttpSession session = req.getSession(false);
        if (session == null) {
            LOGGER.error("No session. Cannot see the interests.");
            res.sendRedirect("/user/login.jsp");
            LogContext.removeIPAddress();
            LogContext.removeAction();
            return -1;
        }

        String user = (String) session.getAttribute(UserFilter.USER_ATTRIBUTE);
        LOGGER.info("username" + user);

        try {
            user_id = (int) new GetUserIDbyUsernameDAO(getConnection(), user).access().getOutputParam();
        } catch (SQLException e) {
            MexFromApp m = new MexFromApp("An error occurred SQL, SERVLET", "E5A1", e.getMessage());
            LOGGER.error("stacktrace:", e);
        }

        return user_id;
    }

    /**
     * Retrieves the requests sent by the current user.
     *
     * @param request  the HTTP request from the client.
     * @param response the HTTP response from the server.
     * @throws ServletException if any error occurs while executing the servlet.
     * @throws IOException      if any error occurs in the client/server communication.
     */

    private void getRequestsSent(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        // request parameter
        int id_borrower = Integer.MIN_VALUE;

        // model
        List<Negotiation> requests_sent = null;
        MexFromApp m = null;

        try {

            // retrieves the request parameter
            id_borrower = getCurrentUserId(request, response);
            // Retrieve requests sent by the current user
            requests_sent = new GetRequestsSentDAO(getConnection(), id_borrower).access().getOutputParam();
        } catch (SQLException e) {
            m = new MexFromApp("Cannot get requests sent: unexpected error while accessing the database.", "E5A1",
                    e.getMessage());

            LOGGER.error("Cannot get requests sent: unexpected error while accessing the database.", e);

        }
        try {
            // Set request attributes
            request.setAttribute("user_id", id_borrower);
            request.setAttribute("requestsList", requests_sent);
            request.setAttribute("message", m);

            // forwards the control to show the requests sent JSP
            request.getRequestDispatcher("/jsp/requests_sent.jsp").forward(request, response);
            LOGGER.info("Control forwarded");

        } catch (Exception ex) {
            m = new MexFromApp("Unexpected error while accessing the database.", "E5A1", "");
            LOGGER.error(new StringFormattedMessage("Unable to send response when creating the list of requests sent by user {}.", id_borrower), ex);
            throw ex;
        } finally {
            // Remove log context
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }
    }

    /**
     * Retrieves and processes exchanges currently in progress for the borrower.
     *
     * @param request  HTTP servlet request
     * @param response HTTP servlet response
     * @throws ServletException if there is a servlet-related issue
     * @throws IOException      if there is an I/O related issue
     */
    private void getExchangesInProgress(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Initialize borrower ID
        int id_borrower = Integer.MIN_VALUE;

        // model
        List<Negotiation> exchanges_inprogress = null; // List to hold in-progress exchanges
        MexFromApp m = null; // Message model

        try {

            // retrieves the request parameter
            id_borrower = getCurrentUserId(request, response);
            LOGGER.info("id_borrower: " + id_borrower);
            // Retrieve exchanges in progress for the borrower from the database
            exchanges_inprogress = new GetExchangesInProgressDAO(getConnection(), id_borrower).access().getOutputParam();
        } catch (SQLException e) {
            // If there's an error accessing the database, log and handle the exception
            m = new MexFromApp("Cannot get exchanges in progress: unexpected error while accessing the database.", "E5A1",
                    e.getMessage());

            LOGGER.error("Cannot get exchanges in progress: unexpected error while accessing the database.", e);

        }
        try {
            // Set attributes in the request for rendering in JSP
            request.setAttribute("user_id", id_borrower);
            request.setAttribute("inProgressList", exchanges_inprogress);
            request.setAttribute("message", m);

            // forwards the control to show the exchanges in progress JSP
            request.getRequestDispatcher("/jsp/in_progress.jsp").forward(request, response);
            LOGGER.info("Control forwarded");

        } catch (Exception ex) {
            // If there's an error forwarding the control, log and rethrow the exception
            LOGGER.error(new StringFormattedMessage("Unable to send response when creating the list of exchanges in progress of user {}.", id_borrower), ex);
            throw ex;
        } finally {
            // Clean up log context variables
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }

    }

    /**
     * Retrieves exchanges with final status for the borrower.
     *
     * @param request  HTTP servlet request
     * @param response HTTP servlet response
     * @throws ServletException if there is a servlet-related issue
     * @throws IOException      if there is an I/O related issue
     */

    private void getExchangesFinalStatus(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int id_borrower = Integer.MIN_VALUE; // Initialize borrower ID

        // model
        List<Negotiation> finished_exchanges = null; // List to hold finished exchanges
        MexFromApp m = null;  // Message model

        try {

            // retrieves the request parameter
            id_borrower = getCurrentUserId(request, response);
            // Retrieve exchanges with final status for the borrower from the database
            finished_exchanges = new GetFinishedExchangesAsBorrowerDAO(getConnection(), id_borrower).access().getOutputParam();
        } catch (SQLException e) {
            // If there's an error accessing the database, log and handle the exception
            m = new MexFromApp("Cannot get exchanges with final status: unexpected error while accessing the database.", "E5A1",
                    e.getMessage());

            LOGGER.error("Cannot get exchanges with final status: unexpected error while accessing the database.", e);

        }
        try {
            // Set attributes in the request for rendering in JSP
            request.setAttribute("user_id", id_borrower);
            request.setAttribute("finalStatusList", finished_exchanges);
            request.setAttribute("message", m);

            // forwards the control to show the final_status JSP
            request.getRequestDispatcher("/jsp/final_status.jsp").forward(request, response);
            LOGGER.info("Control forwarded");

        } catch(Exception ex) {
            // If there's an error forwarding the control, log and rethrow the exception
            m = new MexFromApp("unexpected error while accessing the database.", "E5A1","");

            LOGGER.error(new StringFormattedMessage("Unable to send response when creating the list of exchanges with final status of user {}.", id_borrower), ex);
            throw ex;
        } finally {
            // Clean up log context variables
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }

    }

    /**
     * Removes a sent request.
     *
     * @param request  HTTP servlet request
     * @param response HTTP servlet response
     * @throws ServletException if there is a servlet-related issue
     * @throws IOException      if there is an I/O related issue
     */


    private void removeRequestSent(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{

        // request parameter
        int id_borrower = Integer.MIN_VALUE;
        int id_negotiation = Integer.MIN_VALUE;

        // model
        List<Negotiation> updated_list = null;
        MexFromApp m = null;

        try {

            // Retrieve negotiation ID from request parameter
            id_negotiation = parseInt(request.getParameter("request_id"));
            // Retrieves the current user's ID from the request
            id_borrower = getCurrentUserId(request, response);

            // Remove the sent request from the database
            new RemoveRequestSentDAO(getConnection(), id_negotiation).access();
            m = new MexFromApp("You've deleted the request");

            try {
                // Retrieve the updated list of requests sent by the borrower from the database
                updated_list = new GetRequestsSentDAO(getConnection(), id_borrower).access().getOutputParam();
            } catch (SQLException e) {
                // If there's an error accessing the database, log and handle the exception
                m = new MexFromApp("Cannot get the new list of requests sent: unexpected error while accessing the database.", "E5A5",
                        e.getMessage());
                LOGGER.error("Cannot get the new list of requests sent:  unexpected error while accessing the database.", e);

            }
        } catch (SQLException e) {
            // If there's an error accessing the database, log and handle the exception
            m = new MexFromApp("Cannot delete the request: unexpected error while accessing the database.", "E5A1",
                    e.getMessage());
            LOGGER.error("Cannot delete the request:  unexpected error while accessing the database.", e);

        }
        try {
            // Set attributes in the request for rendering in JSP
            request.setAttribute("user_id", id_borrower);
            request.setAttribute("requestsList", updated_list);
            request.setAttribute("message", m);

            // forwards the control to show the requests sent JSP
            request.getRequestDispatcher("/jsp/requests_sent.jsp").forward(request, response);
            LOGGER.info("Control forwarded");

        } catch (Exception ex) {
            // If there's an error forwarding the control, log and rethrow the exception
            m = new MexFromApp("Cannot get requests sent: unexpected error while accessing the database.", "E5A1","");
            LOGGER.error(new StringFormattedMessage("Unable to send response when creating the list of requests sent by user {}.", id_borrower), ex);
            throw ex;
        } finally {
            // Clean up log context variables
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }
    }

    /**
     * Sets the delivery acknowledgment status for a negotiation.
     *
     * @param request       HTTP servlet request
     * @param response      HTTP servlet response
     * @param delivery_ack  Delivery acknowledgment status
     * @throws ServletException if there is a servlet-related issue
     * @throws IOException      if there is an I/O related issue
     * @throws SQLException     if there is an SQL related issue
     */
    private void setDeliveryAck(HttpServletRequest request, HttpServletResponse response, String delivery_ack) throws ServletException, IOException, SQLException {

        // request parameter
        int id_negotiation = Integer.MIN_VALUE; // Initialize negotiation ID

        // model
        List<Negotiation> updated_list = null;  // List to hold updated negotiations
        MexFromApp m = null;
        int id_borrower = getCurrentUserId(request, response);  // Retrieves the current user's ID from the request


        //set the delivery ack according to which button has been pressed
        try {
            // Retrieve negotiation ID from request parameter
            id_negotiation = parseInt(request.getParameter("in_progress_id"));

            // Set the delivery acknowledgment status based on the button pressed
            if(delivery_ack.equalsIgnoreCase("True")){
                // Set delivery acknowledgment status as true
                new SetDeliveryAckStatusAsTrueDAO(getConnection(), id_negotiation).access();
                m = new MexFromApp("You've received the comic");
            }
            else if(delivery_ack.equalsIgnoreCase("False")){
                // Set delivery acknowledgment status as false
                new SetDeliveryAckStatusAsFalseDAO(getConnection(), id_negotiation).access();
                m = new MexFromApp("You've NOT received the comic: the lender will received a penalty\nYou can review him, look at section \"loans-completed\"");
            }

            try {
                // Retrieve the updated list of negotiations in progress for the borrower from the database
                updated_list = new GetExchangesInProgressDAO(getConnection(),id_borrower).access().getOutputParam();
            } catch (SQLException e) {
                // If there's an error accessing the database, log and handle the exception
                m = new MexFromApp("Cannot get the new list of requests in progress: unexpected error while accessing the database.", "E5A5",
                        e.getMessage());
                LOGGER.error("Cannot get the new list of requests in progress:  unexpected error while accessing the database.", e);

            }

        } catch (SQLException e) {
            // If there's an error accessing the database, log and handle the exception
            m = new MexFromApp("Cannot set the delivery ack: unexpected error while accessing the database.", "E5A1",
                    e.getMessage());
            LOGGER.error("Cannot set the delivery ack: unexpected error while accessing the database.", e);
        }

        //set the mex and forward the control
        try {
            // Set attributes in the request for rendering in JSP
            request.setAttribute("user_id", id_borrower);
            request.setAttribute("inProgressList", updated_list);
            request.setAttribute("message", m);
            // forwards the control to show the requests sent JSP
            request.getRequestDispatcher("/jsp/in_progress.jsp").forward(request, response);
            LOGGER.info("Control forwarded");

        } catch (Exception ex) {
            // If there's an error forwarding the control, log and rethrow the exception
            m = new MexFromApp("unexpected error while accessing the database.", "E5A1","");
            LOGGER.error(new StringFormattedMessage("Unable to set the delivery ack"));
            throw ex;
        } finally {
            // Clean up log context variables
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }
    }


}