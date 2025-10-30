package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.dao.*;
import it.unipd.dei.webapp.resources.*;
import it.unipd.dei.webapp.filter.UserFilter;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpSession;
import java.awt.datatransfer.MimeTypeParseException;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Servlet for managing user libraries.
 */
@WebServlet(name = "UserLibraryServlet", value = "/library")
public class UserLibraryServlet extends AbstractDatabaseServlet{
    /**
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LogContext.setIPAddress(request.getRemoteAddr());
        LogContext.setResource(request.getRequestURI());
        LogContext.setAction("LOGIN");

        String op = request.getRequestURI();
        op = op.substring(op.lastIndexOf("user") + 5);
        LOGGER.error("op {}",op);
    }*/

    /**
     * Handles HTTP GET requests for displaying user library.
     *
     * @param req  the HttpServletRequest object
     * @param res  the HttpServletResponse object
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs
     */

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        //take the request uri
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());
        LogContext.setAction("SHOW_LIBRARY");
        showLibrary(req, res);
    }

    /**
     * Displays the user's library of comics.
     *
     * @param req  the HttpServletRequest object
     * @param res  the HttpServletResponse object
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs
     */

    public void showLibrary(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {

        ArrayList<Comic> comics = new ArrayList<>();
        MexFromApp m = null;
        int id_lender = -1;

        try {
            id_lender = parseRequest(req);
            comics=new GetMyLibraryDAO(getConnection(), id_lender).access().getOutputParam();
        }
        catch (SQLException e){
            m = new MexFromApp("An error occurred SQL","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
        catch (NumberFormatException e){
            m = new MexFromApp("An error occurred handling numbers","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
        catch (MimeTypeParseException e) {
            m = new MexFromApp("Invalid input photo media type","E4A3",e.getMessage());

            LOGGER.error("Invalid photo media type:", e);
        }
        req.setAttribute("comicsList", comics);
        req.setAttribute("message", m);

        // forwards the control to the My_library JSP
        req.getRequestDispatcher("/jsp/My_library.jsp").forward(req, res);
        LOGGER.info("Control forwarded");

    }

    /**
     * Parses the request to extract user ID.
     *
     * @param req  the HttpServletRequest object
     * @return the user ID
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs
     */

    private int parseRequest(HttpServletRequest req) throws ServletException, IOException, MimeTypeParseException, SQLException {
        int user_id = -1;

        final HttpSession session = req.getSession(false);
        if (session == null) {
            LOGGER.error("No session. Cannot insert show the comic library.");
            LogContext.removeIPAddress();
            LogContext.removeAction();
            throw new ServletException("No session. Cannot the comic library.");
        }

        String user= (String) session.getAttribute(UserFilter.USER_ATTRIBUTE);
        LOGGER.info("username: {}", user);

        try {
            user_id= (int) new GetUserIDbyUsernameDAO(getConnection(), user).access().getOutputParam();
        }
        catch (SQLException e) {
            MexFromApp m = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }

        return user_id;
    }





}
