package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.dao.*;
import it.unipd.dei.webapp.filter.UserFilter;
import it.unipd.dei.webapp.resources.MexFromApp;
import it.unipd.dei.webapp.resources.Negotiation;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.message.StringFormattedMessage;

import java.awt.datatransfer.MimeTypeParseException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static java.lang.Integer.parseInt;

/**
 * Servlet for manage the exchange of comics
 */

public class RequestsServlet extends AbstractDatabaseServlet{

    /**
     * Handles HTTP GET requests. Retrieves requests received for a specific comic and forwards the control to a JSP page.
     *
     * @param req  HTTP servlet request
     * @param res  HTTP servlet response
     * @throws ServletException if there is a servlet-related issue
     * @throws IOException      if there is an I/O related issue
     */
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        // Set log context variables
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());
        LogContext.setAction("REQUESTS");
        ArrayList<Negotiation> negotiations= new ArrayList<>();
        MexFromApp m = null;
        int comic_id= Integer.MIN_VALUE;
        int user_id=Integer.MIN_VALUE;
        String comic_name = null;
        try{
            user_id = parseRequest(req);
            comic_id = Integer.parseInt(req.getParameter("comic"));
            comic_name = req.getParameter("comic-name");
            negotiations= new GetRequestsReceivedDAO(getConnection(), comic_id, user_id).access().getOutputParam();
        }catch (SQLException e){
            m = new MexFromApp("An error occurred SQL","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
        catch (NumberFormatException e){
            m = new MexFromApp("An error occurred handling numbers","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
        catch (MimeTypeParseException e) {
            m = new MexFromApp("Unsuppported media type","E4A4",e.getMessage());

            LOGGER.error("Invalid photo media type:", e);
        }
        // stores the comic list and the message as a request attribute
        req.setAttribute("requestsList", negotiations);
        req.setAttribute("comicName", comic_name);
        req.setAttribute("message", m);
        req.setAttribute("user_id", user_id);
        req.setAttribute("comicId", comic_id);
        // forwards the control to the request_received JSP
        req.getRequestDispatcher("/jsp/request_received.jsp").forward(req, res);
        LOGGER.info("Control forwarded");

    }

    /**
     * Handles HTTP POST requests. Performs operations like setting approval status, delivery status, or final status of a request.
     *
     * @param req  HTTP servlet request
     * @param res  HTTP servlet response
     * @throws ServletException if there is a servlet-related issue
     * @throws IOException      if there is an I/O related issue
     */
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        // Set log context variables
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());
        LogContext.setAction("REQUESTS");
        MexFromApp m= null;
        String op=req.getParameter("operation");
        int comic_id = Integer.parseInt(req.getParameter("comic"));
        String comic_name = req.getParameter("comic-name");
        switch (op){
            case "approvalStatus":
                String status=req.getParameter("status");
                setApprovalStatus(req, res, status, comic_id, comic_name);
                break;
            case "setDelivery":
                String delivery=req.getParameter("delivery");
                setDelivery(req, res, delivery, comic_id, comic_name);
                break;
            case "finalStatus":
                String completed=req.getParameter("completed");
                setExchangeCompleted(req, res, completed, comic_id, comic_name);
                break;
            default:
                m=new MexFromApp("Unknown operation","E4A7", "Unknown operation");

        }
    }

    /**
     * Sets the final status of a request and forwards control to a JSP page.
     *
     * @param req        HTTP servlet request
     * @param res        HTTP servlet response
     * @param completed  Final status of the request
     * @param id_comic   ID of the comic
     * @param comic_name Name of the comic
     * @throws ServletException if there is a servlet-related issue
     * @throws IOException      if there is an I/O related issue
     */

    private void setExchangeCompleted(HttpServletRequest req, HttpServletResponse res, String completed, int id_comic, String comic_name) throws ServletException, IOException {
        // request parameter
        int id_negotiation = Integer.MIN_VALUE;
        List<Negotiation> updated_list = null;

        int user_id = Integer.MIN_VALUE;
        // model
        MexFromApp m = null;


        //set the delivery ack according to which button has been pressed
        try {
            user_id = parseRequest(req);
            id_negotiation = parseInt(req.getParameter("status_id"));
            boolean approved=false;

            if(completed.equalsIgnoreCase("True")){
                approved=true;
                new SetFinalStatusAsCompletedDAO(getConnection(),  id_negotiation).access();
                m = new MexFromApp("You've received the comic. If you want to review the borrower look at section \"loans-completed\"");

            }
            else if(completed.equalsIgnoreCase("False")){
                new SetFinalStatusAsFailedDAO(getConnection(), id_negotiation).access();
                m = new MexFromApp("You've NOT received the comic: the borrower will received a penalty\nYou can review him, look at section \"loans-completed\"");

            }
            try {
                updated_list =  new GetRequestsReceivedDAO(getConnection(), id_comic, user_id).access().getOutputParam();
            } catch (SQLException e) {
                m = new MexFromApp("Cannot get the list of requests : unexpected error while accessing the database.", "E5A5",
                        e.getMessage());
                LOGGER.error("Cannot get the list of requests:  unexpected error while accessing the database.", e);

            }

        } catch (SQLException e) {
            m = new MexFromApp("Cannot set the final status: unexpected error while accessing the database.", "E5A1",
                    e.getMessage());
            LOGGER.error("Cannot set the final status: unexpected error while accessing the database.", e);
        } catch (MimeTypeParseException e) {
            m = new MexFromApp("Cannot get the id of the user: unexpected error while accessing the database.", "E5A1",
                    e.getMessage());
            LOGGER.error("Cannot get the id of the user: unexpected error while accessing the database.", e);

        }

        //set the mex and forward the control
        try {
            req.setAttribute("message", m);
            req.setAttribute("requestsList", updated_list);
            req.setAttribute("comicName", comic_name);
            req.setAttribute("user_id", user_id);
            // forwards the control to show the reqs sent JSP
            req.getRequestDispatcher("/jsp/request_received.jsp").forward(req, res);
            LOGGER.info("Control forwarded");

        } catch (Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to set the final status"));
            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }
    }

    /**
     * Sets the approval status of a request and forwards control to a JSP page.
     *
     * @param req        HTTP servlet request
     * @param res        HTTP servlet response
     * @param status     Approval status
     * @param id_comic   ID of the comic
     * @param comic_name Name of the comic
     * @throws ServletException if there is a servlet-related issue
     * @throws IOException      if there is an I/O related issue
     */
    private void setApprovalStatus(HttpServletRequest req, HttpServletResponse res, String status, int id_comic, String comic_name) throws ServletException, IOException {
        // request parameter
        int id_negotiation = Integer.MIN_VALUE;
        List<Negotiation> updated_list = null;

        int user_id = Integer.MIN_VALUE;
        // model
        MexFromApp m = null;


        //set the delivery ack according to which button has been pressed
        try {
            user_id = parseRequest(req);
            id_negotiation = parseInt(req.getParameter("status_id"));
            boolean done=false;

            if(status.equalsIgnoreCase("True")){
                done=(boolean)new ReplyToRequestDAO(getConnection(), true, id_negotiation, id_comic).access().getOutputParam();

            }
            else if(status.equalsIgnoreCase("False")){
                new ReplyToRequestDAO(getConnection(), false, id_negotiation, id_comic).access();
                done=true;
            }
            if(done==false){
                LOGGER.info("Another negotiation is in progress");
                m = new MexFromApp("Cannot perform the operation: Another negotiation is in progress", "E4B4", "Another negotiation is in progress");
            }else{
                LOGGER.info("Operation successfully completed");
                if(status.equalsIgnoreCase("True") & done==true){
                    m = new MexFromApp("Operation successfully completed: request accepted");
                } else {
                    m = new MexFromApp("Operation successfully completed: request rejected.");
                }
            }


            try {
                updated_list =  new GetRequestsReceivedDAO(getConnection(), id_comic, user_id).access().getOutputParam();
            } catch (SQLException e) {
                m = new MexFromApp("Cannot get the list of requests : unexpected error while accessing the database.", "E200",
                        e.getMessage());
                LOGGER.error("Cannot get the list of requests:  unexpected error while accessing the database.", e);

            }


        } catch (SQLException e) {
            m = new MexFromApp("Cannot set the approval status: unexpected error while accessing the database.", "E5A1",
                    e.getMessage());
            LOGGER.error("Cannot set the approval status: unexpected error while accessing the database.", e);
        } catch (MimeTypeParseException e) {
            m = new MexFromApp("Cannot get the id of the user: unexpected error while accessing the database.", "E5A1",
                    e.getMessage());
            LOGGER.error("Cannot get the id of the user: unexpected error while accessing the database.", e);

        }

        //set the mex and forward the control
        try {
            req.setAttribute("requestsList",updated_list);
            req.setAttribute("message", m);
            req.setAttribute("comicName", comic_name);
            req.setAttribute("user_id", user_id);
            req.setAttribute("comicId", id_comic);
            // forwards the control to show the reqs sent JSP
            req.getRequestDispatcher("/jsp/request_received.jsp").forward(req, res);
            LOGGER.info("Control forwarded");

        } catch (Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to set the approval status"));
            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }
    }

    /**
     * Sets the delivery status of a request and forwards control to a JSP page.
     *
     * @param req        HTTP servlet request
     * @param res        HTTP servlet response
     * @param delivery   Delivery status
     * @param id_comic   ID of the comic
     * @param comic_name Name of the comic
     * @throws ServletException if there is a servlet-related issue
     * @throws IOException      if there is an I/O related issue
     */

    private void setDelivery(HttpServletRequest req, HttpServletResponse res, String delivery, int id_comic, String comic_name) throws ServletException, IOException {
        // request parameter
        int id_negotiation = Integer.MIN_VALUE;
        List<Negotiation> updated_list = null;

        int user_id = Integer.MIN_VALUE;
        // model
        MexFromApp m = null;


        //set the delivery ack according to which button has been pressed
        try {

            user_id = parseRequest(req);
            id_negotiation = parseInt(req.getParameter("delivery_id"));
            boolean approved=false;

            if(delivery.equalsIgnoreCase("True")){
                approved=true;
                new SetComicDeliveryStatusDAO(getConnection(), approved,id_negotiation).access();
                m = new MexFromApp("You've delivered the comic");
            }
            else if(delivery.equalsIgnoreCase("False")){
                new SetComicDeliveryStatusDAO(getConnection(), approved,id_negotiation).access();
                m = new MexFromApp("You've NOT delivered the comic");

            }
            try {
                updated_list =  new GetRequestsReceivedDAO(getConnection(), id_comic, user_id).access().getOutputParam();
            } catch (SQLException e) {
                m = new MexFromApp("Cannot get the list of requests : unexpected error while accessing the database.", "E5A5",
                        e.getMessage());
                LOGGER.error("Cannot get the list of requests:  unexpected error while accessing the database.", e);

            }

        } catch (SQLException e) {
            m = new MexFromApp("Cannot set the delivery: unexpected error while accessing the database.", "E5A5",
                    e.getMessage());
            LOGGER.error("Cannot set the delivery: unexpected error while accessing the database.", e);
        }catch  (MimeTypeParseException e) {
            m = new MexFromApp("Cannot get the id of the user: unexpected error while accessing the database.", "E5A5",
                    e.getMessage());
            LOGGER.error("Cannot get the id of the user: unexpected error while accessing the database.", e);

        }

        //set the mex and forward the control
        try {
            req.setAttribute("message", m);
            req.setAttribute("requestsList", updated_list);
            req.setAttribute("comicName", comic_name);
            LOGGER.info("user id passed {}", user_id);
            req.setAttribute("user_id", user_id);
            // forwards the control to show the reqs sent JSP
            req.getRequestDispatcher("/jsp/request_received.jsp").forward(req, res);
            LOGGER.info("Control forwarded");

        } catch (Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to set the delivery ack"));
            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }
    }

    /**
     * Parses the request to retrieve the user ID from the session.
     *
     * @param req HTTP servlet request
     * @return User ID
     * @throws ServletException    if there is a servlet-related issue
     * @throws IOException         if there is an I/O related issue
     * @throws MimeTypeParseException if there is an issue with parsing the MIME type
     * @throws SQLException        if there is an SQL related issue
     */

    private int parseRequest(HttpServletRequest req) throws ServletException, IOException, MimeTypeParseException, SQLException {
        int user_id = -1;

        // Get session
        final HttpSession session = req.getSession(false);
        if (session == null) {
            LOGGER.error("No session. Cannot insert show the comic library.");
            LogContext.removeIPAddress();
            LogContext.removeAction();
            throw new ServletException("No session. Cannot the comic library.");
        }

        // Retrieve username from session
        String user= (String) session.getAttribute(UserFilter.USER_ATTRIBUTE);
        LOGGER.info("username: {}", user);

        try {
            // Retrieve user ID by username
            user_id= (int) new GetUserIDbyUsernameDAO(getConnection(), user).access().getOutputParam();
        }
        catch (SQLException e) {
            MexFromApp m = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }

        return user_id;
    }
}
