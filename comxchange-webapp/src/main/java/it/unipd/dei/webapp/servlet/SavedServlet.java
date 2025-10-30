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

import static java.lang.Integer.parseInt;

/**
 * Servlet for managing saved comics by users.
 */

@WebServlet(name = "SavedServlet", value = "/saved")
public class SavedServlet extends AbstractDatabaseServlet{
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
     * Handles HTTP GET requests for displaying saved comics.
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
        LogContext.setAction("SHOW_SAVED");
        showSaved(req, res);
    }

    /*
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LogContext.setIPAddress(request.getRemoteAddr());
        LogContext.setResource(request.getRequestURI());
        LogContext.setAction("SHOW_SAVED");

        /*String op = request.getRequestURI();
        op = op.substring(op.lastIndexOf("saved") + 6);
        LOGGER.info("GET op {}", op);

        LOGGER.info("GET SAVE");

        request.getRequestDispatcher("/jsp/saved.jsp").forward(request, response);
    }
*/

    /**
     * Handles HTTP POST requests for adding comics to saved list.
     *
     * @param req  the HttpServletRequest object
     * @param res  the HttpServletResponse object
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs
     */
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        //take the request uri
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());
        LogContext.setAction("ADD_SAVED");
        LOGGER.info("POST SAVE");
        addSaved(req, res);
        showSaved(req, res);
    }

    /**
     * Adds a comic to the user's saved list.
     *
     * @param req  the HttpServletRequest object
     * @param res  the HttpServletResponse object
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs
     */

    public void addSaved(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException{
        MexFromApp m = null;
        int comic_id = -1;

        try{
            LOGGER.info("ENTRA NEL SAVE");
            int user_id = parseRequest(req);
            LOGGER.info("user_id: {}",user_id);
            comic_id = Integer.parseInt(req.getParameter("id"));
            LOGGER.info("comic_id: {}",comic_id);
            Comic comic = new GetComicInfoDAO(getConnection(), comic_id).access().getOutputParam();
            User owner = comic.getUser();
            int owner_id = owner.getId();
            LOGGER.info("owner_id: {}",owner_id);

            if (user_id == owner_id){
                m = new MexFromApp("The owner of the comic cannot save its own comic");
                LOGGER.error("The owner of the comic cannot save its own comic");
            }

            else {
                new AddSavedDAO(getConnection(), user_id, comic_id).access().getOutputParam();
                LOGGER.info("DOPO SAVE");
            }
        }
        catch (SQLException e){
            m = new MexFromApp("An error occurred SQL","E200",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
        catch (NumberFormatException e){
            m = new MexFromApp("An error occurred handling numbers","E200",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
        catch (MimeTypeParseException e) {
            LOGGER.error("Invalid photo media type:", e);
        }
    }

    /**
     * Displays the saved comics for the user.
     *
     * @param req  the HttpServletRequest object
     * @param res  the HttpServletResponse object
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs
     */
    public void showSaved(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {

        ArrayList<Comic> comics = new ArrayList<>();
        MexFromApp m = null;
        int user_id = -1;
        int comic_id = -1;

        try {
            user_id = parseRequest(req);
            comics = new GetSavedDAO(getConnection(), user_id).access().getOutputParam();
            LOGGER.info("INFO LISTA COMIC SALVATO: {}", comics);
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

        // forwards the control to the saved JSP
        req.getRequestDispatcher("/jsp/saved.jsp").forward(req, res);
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
        LOGGER.info("username parseRequest: {}", user);

        try {
            user_id= (int) new GetUserIDbyUsernameDAO(getConnection(), user).access().getOutputParam();
            LOGGER.info("user_id parseRequest: {}", user_id);

        }
        catch (SQLException e) {
            MexFromApp m = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }

        return user_id;
    }




}
