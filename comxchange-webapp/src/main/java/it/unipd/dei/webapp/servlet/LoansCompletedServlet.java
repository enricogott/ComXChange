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
 * Servlet for handling requests related to completed loans.
 */
@WebServlet(name = "MyInterestsServlet", value = "/my-interests/*")
public class LoansCompletedServlet extends AbstractDatabaseServlet {

    /**
     * Handles GET requests for displaying completed loans.
     *
     * @param request  the HTTP request from the client.
     * @param response the HTTP response from the server.
     * @throws ServletException if any error occurs while executing the servlet.
     * @throws IOException      if any error occurs in the client/server communication.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Set logging context
        LogContext.setIPAddress(request.getRemoteAddr());
        LogContext.setResource(request.getRequestURI());
        LogContext.setAction("LOANS COMPLETED");

        int id_lender = Integer.MIN_VALUE;
        int id_comic= Integer.MIN_VALUE;
        String comic_name = null;

        // model
        List<Negotiation> finished_exchanges = null;
        MexFromApp m = null;

        try {

            // retrieves the request parameter
            id_lender = getCurrentUserId(request, response);
            id_comic = Integer.parseInt(request.getParameter("comic"));
            comic_name = request.getParameter("comic-name");

            // Get completed loans from the database
            finished_exchanges = new GetFinishedExchangesAsLenderDAO(getConnection(), id_comic, id_lender).access().getOutputParam();
        } catch (SQLException e) {

            // Handle database access error
            m = new MexFromApp("Cannot get exchanges with final status: unexpected error while accessing the database.", "E5A5",
                    e.getMessage());

            LOGGER.error("Cannot get exchanges with final status: unexpected error while accessing the database.", e);

        }
        try {
            // Set attributes for JSP rendering
            request.setAttribute("finalStatusList", finished_exchanges);
            request.setAttribute("comicName", comic_name);
            request.setAttribute("comicId", id_comic);
            request.setAttribute("user_id", id_lender);
            LOGGER.info("user id from loansCompletedServlet" + id_lender);
            request.setAttribute("message", m);

            // forwards the control to show the final_status JSP
            request.getRequestDispatcher("/jsp/loans_completed.jsp").forward(request, response);
            LOGGER.info("Control forwarded");

        } catch(Exception ex) {
            // Handle errors in rendering or forwarding
            LOGGER.error(new StringFormattedMessage("Unable to send response when creating the list of exchanges with final status of user {}.", id_lender), ex);
            throw ex;
        } finally {
            // Clean up logging context
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }

    }

    /**
     * Retrieves the current user's ID from the session.
     *
     * @param req the HTTP request from the client.
     * @param res the HTTP response from the server.
     * @return the ID of the current user.
     * @throws ServletException if any error occurs while executing the servlet.
     * @throws SQLException     if any SQL error occurs.
     * @throws IOException      if any error occurs in the client/server communication.
     */



    private int getCurrentUserId(HttpServletRequest req,HttpServletResponse res) throws ServletException, SQLException, IOException {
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
            // Retrieve user ID from username
            user_id = (int) new GetUserIDbyUsernameDAO(getConnection(), user).access().getOutputParam();
        } catch (SQLException e) {
            MexFromApp m = new MexFromApp("An error occurred SQL, SERVLET", "E5A1", e.getMessage());
            LOGGER.error("stacktrace:", e);
        }

        return user_id;
    }

}