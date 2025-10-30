package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.dao.GetMessagesFromAChatDAO;
import it.unipd.dei.webapp.dao.GetUserByNegotiationDAO;
import it.unipd.dei.webapp.dao.GetUserIDbyUsernameDAO;
import it.unipd.dei.webapp.dao.SendMexDAO;
import it.unipd.dei.webapp.filter.UserFilter;

import java.io.IOException;

import it.unipd.dei.webapp.resources.Message;
import it.unipd.dei.webapp.resources.MexFromApp;
import it.unipd.dei.webapp.resources.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpSession;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Servlet implementation class for managing chat interactions.
 */

@WebServlet(name = "ChatServlet", value = "/chat")
public class ChatServlet extends AbstractDatabaseServlet{

    /**
     * Handles GET requests.
     * Retrieves chat information and forwards the request to the request_received.jsp page.
     *
     * @param req the HTTP request
     * @param res the HTTP response
     * @throws ServletException if a servlet exception occurs
     * @throws IOException      if an I/O exception occurs
     */

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        //take the request uri
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());
        LogContext.setAction("NEGOTIATION_CHAT");
        updateChat(req, res);
    }

    /**
     * Handles POST requests.
     * Processes a message and updates the chat.
     *
     * @param req the HTTP request
     * @param res the HTTP response
     * @throws ServletException if a servlet exception occurs
     * @throws IOException      if an I/O exception occurs
     */
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        //take the request uri
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());
        LogContext.setAction("MESSAGES");

        message(req, res);
        updateChat(req, res);
    }

    /**
     * Processes a message sent in the chat.
     *
     * @param req the HTTP request
     * @param res the HTTP response
     * @throws ServletException if a servlet exception occurs
     * @throws IOException      if an I/O exception occurs
     */

    private void message(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException{
        final HttpSession session = req.getSession(false);
        int sender_id = -1;
        MexFromApp m = null;
        String receiver_id = req.getParameter("receiver_id");
        String text = req.getParameter("textMessage");
        String chat_id = req.getParameter("negotiation_id");
        Map actors = null;
        try {
            //take the sender from the session
            sender_id = getCurrentUserId(req);

            actors = new GetUserByNegotiationDAO(getConnection(), Integer.parseInt(chat_id)).access().getOutputParam();
            User lender = (User) actors.get("lender");
            User borrower = (User) actors.get("borrower");
            if(lender.getId()!=sender_id && borrower.getId()!=sender_id){
                m = new MexFromApp("User not allowed","E4B4","User not involved in the current negotiation");
                LOGGER.error("User not involved in the current negotiation");
            }else {
                LOGGER.info("sender: {}", sender_id);

                LOGGER.info("receiver: {}", receiver_id);

                new SendMexDAO(getConnection(), text, sender_id, Integer.parseInt(receiver_id)).access().getOutputParam();
            }

        }
        catch (SQLException e) {
            m = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
    }
    /**
     * Updates the chat with new messages and forwards the request to the request_received.jsp page.
     *
     * @param req the HTTP request
     * @param res the HTTP response
     * @throws ServletException if a servlet exception occurs
     * @throws IOException      if an I/O exception occurs
     */
    private void updateChat(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException{
        MexFromApp m = null;
        int user_id= Integer.MIN_VALUE;
        List<Message> messages = null;
        Map actors = null;

        //Negotation ID
        String chat_id = req.getParameter("negotiation_id");
        LOGGER.info("negotiation id " + chat_id);
        try {
            user_id = getCurrentUserId(req);
            LOGGER.info("username: {}", user_id);
            actors = new GetUserByNegotiationDAO(getConnection(), Integer.parseInt(chat_id)).access().getOutputParam();
            messages =  new GetMessagesFromAChatDAO(getConnection(), Integer.parseInt(chat_id)).access().getOutputParam();
        }
        catch (SQLException e) {
            m = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }

        User lender = (User) actors.get("lender");
        User borrower = (User) actors.get("borrower");
        if(lender.getId()!=user_id && borrower.getId()!=user_id){
            m = new MexFromApp("Unauthorized user: cannot access to this chat","E4B3","User not involved in the current negotiation");
            LOGGER.error("User not involved in the current negotiation");
        }

        // store the chat and the message as a request attributes
        req.setAttribute("neg_id", chat_id);
        req.setAttribute("chat", messages);
        req.setAttribute("message", m);
        req.setAttribute("lender", lender);
        req.setAttribute("borrower", borrower);
        req.setAttribute("currentUser", user_id);

        // forward the control to the request_received.jsp
        req.getRequestDispatcher("/jsp/request_received.jsp").forward(req, res);
        LOGGER.info("Control forwarded");
    }

    /**
     * Retrieves the current user ID from the session.
     *
     * @param req the HTTP request
     * @return the current user ID
     * @throws ServletException if a servlet exception occurs
     * @throws SQLException     if an SQL exception occurs
     */

    private int getCurrentUserId(HttpServletRequest req) throws ServletException, SQLException {
        int user_id = -1;

        final HttpSession session = req.getSession(false);
        if (session == null) {
            LOGGER.error("No session. Cannot show chat info.");
            LogContext.removeIPAddress();
            LogContext.removeAction();
            throw new ServletException("No session. Cannot show chat info.");
        }

        String user = (String) session.getAttribute(UserFilter.USER_ATTRIBUTE);
        LOGGER.info("username: {}", user);

        try {
            user_id = (int) new GetUserIDbyUsernameDAO(getConnection(), user).access().getOutputParam();
        } catch (SQLException e) {
            MexFromApp m = new MexFromApp("An error occurred SQL, SERVLET", "E5A1", e.getMessage());
            LOGGER.error("stacktrace:", e);
        }

        return user_id;
    }
}
