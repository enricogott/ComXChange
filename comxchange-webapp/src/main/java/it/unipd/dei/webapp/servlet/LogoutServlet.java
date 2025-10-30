package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.filter.UserFilter;
import it.unipd.dei.webapp.resources.MexFromApp;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.message.StringFormattedMessage;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet fo user logout
 */
public final class LogoutServlet extends AbstractDatabaseServlet {

    /**
     * Logs out current user.
     *
     * @param req
     *            the HTTP request from the client.
     * @param res
     *            the HTTP response from the server.
     *
     * @throws ServletException
     *             if any error occurs while executing the servlet.
     * @throws IOException
     *             if any error occurs in the client/server communication.
     */
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {

        // Set log context
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction("LOGOUT");
        String user = null;
        //PART 1/2: LOGOUT
        try {
            HttpSession session = req.getSession(false);
            if(session != null){            //if a valid session is found:
                user = (String)session.getAttribute(UserFilter.USER_ATTRIBUTE);
                if(user!=null){ //if logged-in user is an admin:
                    LogContext.setUser(user);
                    LOGGER.info("User {} logged out.",user);
                } else {
                    LOGGER.info("Logout attempt from non-authenticated session."); //if there's no logged-in user.
                }

                session.invalidate();  // Invalidate the session
            }
        } catch (IllegalStateException ex) {
            LOGGER.error("Invalid session: no user to log out.", ex);
        }

        //PART 2/2: REDIRECTION
        try {
            res.sendRedirect(req.getContextPath() + "/");  // Redirect to the home page
        } catch(Exception ex) {
            MexFromApp m = new MexFromApp("An error occurred ", "E5A1", ex.getMessage());

            LOGGER.error("Unable to perform redirection after logout attempt.");
            throw ex;
        } finally {
            // Remove log context
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }
    }

}
