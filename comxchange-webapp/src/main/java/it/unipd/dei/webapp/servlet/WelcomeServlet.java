package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.dao.*;
import it.unipd.dei.webapp.filter.UserFilter;
import it.unipd.dei.webapp.resources.*;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.message.StringFormattedMessage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet responsible for handling requests related to the homepage and comic search.
 * It retrieves data from the database and forwards it to the appropriate JSP pages for display.
 */
@WebServlet(name = "WelcomeServlet", value = "")
public class WelcomeServlet extends AbstractDatabaseServlet{

    /**
     * Processes GET requests to the servlet.
     * Determines the requested operation based on the URI and delegates to corresponding methods.
     *
     * @param req The HttpServletRequest object representing the request.
     * @param res The HttpServletResponse object representing the response.
     * @throws ServletException If an error occurs during servlet processing.
     * @throws IOException      If an error occurs during I/O operations.
     */
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        //take the request uri
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());
        LogContext.setAction("WELCOME");
        String op = req.getRequestURI();

        //remove everything prior to /user/ (included) and use the remainder as
        //indicator for the required operation
        //op = op.substring(op.lastIndexOf("welcome") + 8);
        LOGGER.info("op {}",op);

        switch (op){

            case "/search":
                // the requested operation is login
                searchComicByName(req, res);
                break;

            case "/":
                // the requested operation is register
                setHome(req, res);
                break;

            default:
                MexFromApp m = new MexFromApp("An error occurred default","E5A1","Operation Unknown");
                LOGGER.error("stacktrace {}:", m.getMessage());
                // the requested operation is unknown
//                writeError(res, ErrorCode.OPERATION_UNKNOWN);
        }
    }

    /**
     * Sets up the homepage by retrieving top-rated comics and categorized comics from the database.
     * Forwards the data to the homepage JSP for display.
     *
     * @param req The HttpServletRequest object representing the request.
     * @param res The HttpServletResponse object representing the response.
     * @throws ServletException If an error occurs during servlet processing.
     * @throws IOException      If an error occurs during I/O operations.
     */

    private void setHome(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException{
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction("SET_HOME");

        ArrayList<Comic> topRated = new ArrayList<>();
        ArrayList<ArrayList<Comic>> categoryComics=new ArrayList<>();
        MexFromApp m = null;

        try{
            //topRated = new SelectMostRatedDAO(getConnection()).access().getOutputParam();
            categoryComics= new SelectComicByCategoryDAO(getConnection()).access().getOutputParam();
        }
        catch(SQLException e){
            m = new MexFromApp("Cannot look for comics: unexpected error while accessing the database.", "E200", e.getMessage());
            LOGGER.error("Cannot look for comics: unexpected error while accessing the database.", e);
        }
        try {
            // stores the employee list and the message as a request attribute
            /*if(topRated!=null){
                req.setAttribute("topRatedList", topRated);
            }*/
            if(!categoryComics.isEmpty() && categoryComics.get(0) !=null){
                req.setAttribute("comicSet", categoryComics.get(0));
            }
            if(!categoryComics.isEmpty() && categoryComics.get(1)!=null){
                req.setAttribute("mangaSet", categoryComics.get(1));
            }
            if(!categoryComics.isEmpty() && categoryComics.get(2)!=null){
                req.setAttribute("graphicNovelSet", categoryComics.get(2));
            }

            /*Load the photo of the user if logged in*/
            int user_id=parseRequestUserId(req);
            if(user_id!=Integer.MIN_VALUE){
                User u = new GetUserPersonalInfoDAO(getConnection(), user_id).access().getOutputParam();
                req.setAttribute("userID", user_id);
                req.setAttribute("userPhoto", u.getPhoto());
            }



            req.setAttribute("message", m);

            // forwards the control to the search-employee-result JSP
            req.getRequestDispatcher("/jsp/homepage.jsp").forward(req, res);
            LOGGER.info("Control forwarded");

        }
        catch(SQLException e){
            m = new MexFromApp("Cannot find user: unexpected error while accessing the database.", "E200", e.getMessage());
            LOGGER.error("Cannot find users: unexpected error while accessing the database.", e);
        }
        catch(Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to send response when creating comic {}."));
            throw ex;
        }
        finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }
    }

    private int parseRequestUserId(HttpServletRequest req) throws ServletException{
        final HttpSession session = req.getSession(false);
        int user_id=Integer.MIN_VALUE;
        if (session != null)
        {
            String user= (String) session.getAttribute(UserFilter.USER_ATTRIBUTE);
            LOGGER.info("username: {}", user);

            try {
                user_id= (int) new GetUserIDbyUsernameDAO(getConnection(), user).access().getOutputParam();
            } catch (SQLException e) {
                MexFromApp m = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
                LOGGER.error("stacktrace:", e);
            }
        }

        return user_id;

    }

    /**
     * Searches for comics by name in the database and forwards the results to the search-comic-result JSP.
     *
     * @param req The HttpServletRequest object representing the request.
     * @param res The HttpServletResponse object representing the response.
     * @throws ServletException If an error occurs during servlet processing.
     * @throws IOException      If an error occurs during I/O operations.
     */

    private void searchComicByName(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException{
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction("SEARCH_COMICS");

        // request parameter
        String name = null;

        // model
        List<Comic> comics = null;
        MexFromApp m = null;

        try {

            // retrieves the request parameter
            name = req.getParameter("Search");
            comics = new SearchComicByNameDAO(getConnection(), name).access().getOutputParam();
        } catch (SQLException e) {
            m = new MexFromApp("Cannot search for comics: unexpected error while accessing the database.", "E5A1",
                    e.getMessage());

            LOGGER.error("Cannot search for comics: unexpected error while accessing the database.", e);

        }
        try {
            req.setAttribute("comicsList", comics);
            //if there's a session, the user can't see his comics as result of the search
            final HttpSession session = req.getSession(false);
            if (session != null ) {
                String user= (String) session.getAttribute(UserFilter.USER_ATTRIBUTE);
                //There might be a session without user
                if(user == null || user.isBlank()) {
                    req.setAttribute("actualUser",-1);
                    LOGGER.info("actual user -1");
                } else {
                    try {
                        int user_id= (int) new GetUserIDbyUsernameDAO(getConnection(), user).access().getOutputParam();

                        req.setAttribute("actualUser",user_id);
                        LOGGER.info("actual user " + user_id);
                    }
                    catch (SQLException e) {
                        m = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
                        LOGGER.error("stacktrace:", e);
                    }

                }
            }else{
                req.setAttribute("actualUser",-1);
                LOGGER.info("actual user -1");
            }
            req.setAttribute("message", m);

            req.getRequestDispatcher("/jsp/search-comic-result.jsp").forward(req, res);
            LOGGER.info("Control forwarded");

        }
        catch(Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to send response when creating comic {}.", name), ex);
            throw ex;
        }
        finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }
    }

}
