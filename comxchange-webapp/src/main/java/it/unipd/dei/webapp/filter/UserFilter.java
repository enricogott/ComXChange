package it.unipd.dei.webapp.filter;

import it.unipd.dei.webapp.servlet.LogContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.StringFormatterMessageFactory;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.util.Base64;

/**
 * Filter implementation to manage user authentication and session handling.
 */
public class UserFilter implements Filter{
    /**
     * A LOGGER available for all the subclasses.
     */
    protected static final Logger LOGGER = LogManager.getLogger(UserFilter.class, StringFormatterMessageFactory.INSTANCE);

    private static final Base64.Decoder DECODER = Base64.getDecoder();
    /**
     * The name of the user attribute in the session
     */
    public static final String USER_ATTRIBUTE = "user";

    private FilterConfig config=null;

    private DataSource ds;

    /**
     * Initializes the filter.
     *
     * @param config The filter configuration
     * @throws ServletException If an error occurs during initialization
     */

    @Override
    public void init(FilterConfig config) throws ServletException {
        if (config == null) {
            LOGGER.error("Filter configuration cannot be null.");
            throw new ServletException("Filter configuration cannot be null.");
        }
        this.config = config;

        // the JNDI lookup context
        InitialContext cxt;

        try {
            cxt = new InitialContext();
            ds = (DataSource) cxt.lookup("java:/comp/env/jdbc/appdb");
        } catch (NamingException e) {
            ds = null;

            LOGGER.error("Unable to acquire the connection pool to the database.", e);

            throw new ServletException("Unable to acquire the connection pool to the database", e);
        }
    }

    /**
     * Filters incoming requests to ensure user authentication and session management.
     *
     * @param servletRequest  The servlet request
     * @param servletResponse The servlet response
     * @param chain           The filter chain
     * @throws IOException      If an I/O error occurs
     * @throws ServletException If a servlet exception occurs
     */
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain) throws IOException, ServletException {
        LogContext.setIPAddress(servletRequest.getRemoteAddr());

        try {
            if (!(servletRequest instanceof HttpServletRequest) || !(servletResponse instanceof HttpServletResponse)) {
                LOGGER.error("Only HTTP requests/responses are allowed.");
                throw new ServletException("Only HTTP requests/responses are allowed.");
            }

            // Safe to downcast at this point.
            final HttpServletRequest req = (HttpServletRequest) servletRequest;
            final HttpServletResponse res = (HttpServletResponse) servletResponse;

            LOGGER.info("request URL =  %s", req.getRequestURL());

            final HttpSession session = req.getSession(false);

            // if we do not have a session, try to authenticate the user
            if (session == null) {

                LOGGER.warn("Authentication required to access resource %s with method %s.", req.getRequestURI(), req.getMethod());

                // try to authenticate the user
                //forwarding the request to the login page
                LOGGER.info("Forwarding the request to the login page");
                //req.getRequestDispatcher("/html/login.html").forward(req,res);
                res.sendRedirect("/?error=1");
                return;
            } else {

                final String user = (String) session.getAttribute(USER_ATTRIBUTE);

                // there might exist a session but without any user in it
                if (user == null || user.isBlank()) {

                    // invalidate the session
                    session.invalidate();

                    LOGGER.warn("Authentication required to access resource %s with method %s. Session %s exists but no user found in session. Session invalidated.", req.getRequestURI(), req.getMethod(), session.getId());


                    // try to authenticate the user
                    //forwarding the request to the login page
                    LOGGER.info("Forwarding the request to the login page");
                    //req.getRequestDispatcher("/html/login.html").forward(req,res);
                    res.sendRedirect("/?error=1");
                    return;
                }
            }

            // the user is properly authenticated and in session, continue the processing
            chain.doFilter(servletRequest, servletResponse);
        } catch (Exception e) {
            LOGGER.error("Unable to perform the protected resource filtering.", e);
            throw e;
        } finally {
            LogContext.removeUser();
            LogContext.removeIPAddress();
            LogContext.removeAction();
        }
    }

    /**
     * Cleans up resources used by the filter.
     */

    @Override
    public void destroy() {
        config = null;
        ds = null;
    }
}
