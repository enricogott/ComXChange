package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.dao.*;
import it.unipd.dei.webapp.resources.*;
import it.unipd.dei.webapp.filter.UserFilter;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.annotation.WebServlet;
import org.apache.logging.log4j.message.StringFormattedMessage;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.awt.datatransfer.MimeTypeParseException;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;

import static java.lang.Integer.parseInt;
/**
 * Servlet for managing user operations such as login, registration, profile, and update.
 */
@WebServlet(name = "UserServlet", value = "/user/*")
public class UserServlet extends AbstractDatabaseServlet{

    /**
     * Handles HTTP GET requests.
     *
     * @param request  the HttpServletRequest object
     * @param response the HttpServletResponse object
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LogContext.setIPAddress(request.getRemoteAddr());
        LogContext.setResource(request.getRequestURI());
        LogContext.setAction("LOGIN");

        String op = request.getRequestURI();
        op = op.substring(op.lastIndexOf("user") + 5);
        LOGGER.info("op {}",op);


        switch (op){

            case "login":
                //request.getRequestDispatcher("/html/login.html").forward(request, response);
                request.getRequestDispatcher("/jsp/homepage.jsp").forward(request, response);
                break;
            case "signup":
                request.getRequestDispatcher("/jsp/homepage.jsp").forward(request, response);
                break;
            case "update":
                try {
                    final HttpSession session = request.getSession(false);
                    String oldname= (String) session.getAttribute(UserFilter.USER_ATTRIBUTE);
                    LOGGER.info("oldname: {}", oldname);
                    int user_id = (int) new GetUserIDbyUsernameDAO(getConnection(), oldname).access().getOutputParam();
                    User olduser = new GetUserPersonalInfoDAO(getConnection(), user_id).access().getOutputParam();
                    request.setAttribute("user", olduser);
                    LOGGER.info("passa nel get");
                    request.getRequestDispatcher("/jsp/profile.jsp").forward(request, response);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                break;

            default:
                MexFromApp m = new MexFromApp("Unknown operation","E5A5","Operation Unknown");
                LOGGER.error("stacktrace {}:", m.getMessage());
        }
    }

    /**
     * Handles HTTP POST requests.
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
        LogContext.setAction("LOGIN");
        String op = req.getRequestURI();

        //remove everything prior to /user/ (included) and use the remainder as
        //indicator for the required operation
        op = op.substring(op.lastIndexOf("user") + 5);
        LOGGER.info("op {}",op);

        switch (op){

            case "login":
                // the requested operation is login
                loginOperations(req, res, false);
                break;

            case "signup":
                // the requested operation is register
                registrationOperations(req, res);
                break;
            case "profile":
                // the requested operation is profile

                displayPersonalInfo(req, res);
                break;
            case "info":
                // the requested operation is profile
                displayUserInfo(req, res);
                break;
            case "update":
                LOGGER.info("prima update");
                updateInfo(req, res);
                LOGGER.info("qui");
                break;

            default:
                MexFromApp m = new MexFromApp("Unknown operation","E5A5","Operation Unknown");
                LOGGER.error("stacktrace {}:", m.getMessage());
                // the requested operation is unknown
//                writeError(res, ErrorCode.OPERATION_UNKNOWN);
        }
    }

    /**
     * Updates user information based on the provided HTTP request and response.
     *
     * @param req The HTTP servlet request containing user information.
     * @param res The HTTP servlet response to be used for communication.
     * @throws ServletException If an error related to the servlet occurs.
     * @throws IOException      If an I/O error occurs while processing the request.
     */
    public void updateInfo(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        final HttpSession session = req.getSession(false);
        MexFromApp m = null;
        User updateUserDao = null;

        if (session == null)
        {
            LOGGER.error("No session. Cannot show user info.");
            LogContext.removeIPAddress();
            LogContext.removeAction();
            throw new ServletException("No session. Cannot show user info.");
        }

        try {
            String oldname= (String) session.getAttribute(UserFilter.USER_ATTRIBUTE);
            LOGGER.info("oldname: {}", oldname);
            int user_id = (int) new GetUserIDbyUsernameDAO(getConnection(), oldname).access().getOutputParam();

            User u=parseRequestUpdate(req);

            LOGGER.info("user {} is trying to update the profile",u.getId());
            // regex to validate email and password
            String regex_psw = "^(?=.*[A-Z])(?=.*[0-9]).{8,}$";
            String regex_email  = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";

            //check that all registrations parameters have been set and are not null
            if (    u.getMail()==null||u.getMail().equals("") ||
                    u.getUsername()==null||u.getUsername().equals("") ||
                    u.getPassword()==null||u.getPassword().equals("")||
                    u.getName()==null||u.getName().equals("")||
                    u.getSurname()==null||u.getSurname().equals("") ||
                    u.getProvince()==null||u.getProvince().equals("") ||
                    u.getCAP()==null||u.getCAP().equals("") ||
                    u.getCity()==null||u.getCity().equals("")
            ){

                m = new MexFromApp("Some fields are empty","E4B1","Missing fields");
                LOGGER.error("problems with fields: {}", m.getMessage());

            }
            // check password is compliant
            else if (!u.getPassword().matches(regex_psw)){
                m = new MexFromApp("This password is not compliant","E4B2","Password not compliant");

                LOGGER.error("problems with fields: {}", m.getMessage());

            }
            // check email is compliant
            else if (!u.getMail().matches(regex_email)){
                m = new MexFromApp("This is not an email","E4B2","Email not compliant");
                LOGGER.error("problems with fields: {}", m.getMessage());

            }

            else {

                int rmv_img_id = parseInt(req.getParameter("rmv_id"));
                LOGGER.info("rmv_id: {} ", rmv_img_id);

                if (rmv_img_id == 1) {
                    new RemoveUserImageDAO(getConnection(), u, user_id).access().getOutputParam();
                }

                new UpdateUserDAO(getConnection(), u, user_id).access().getOutputParam();
                loginOperations(req, res, true);

            }
        }

        catch (SQLException | ServletException e) {

            m = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);

        }
        catch (NumberFormatException e){
            m = new MexFromApp("An error occurred handling numbers","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
        catch (MimeTypeParseException e) {
            m = new MexFromApp("Invalid photo media type:", "E4A4", e.getMessage());
            LOGGER.error("Invalid photo media type:", e);
        }
        finally{
            if (m != null){
                writePage(updateUserDao,m,res);
            }
        }
    }

    /**
     * Parses the HttpServletRequest to retrieve user updated data.
     * This method extracts user details signfrom form parameters and handles file uploads.
     *
     * @param req The HTTP servlet request containing user information.
     * @throws ServletException If an error related to the servlet occurs.
     * @throws IOException      If an I/O error occurs while processing the request.
     * @throws MimeTypeParseException If an error occurs while parsing the MIME type.
     * @throws SQLException          If an error occurs during database access.
     */

    private User parseRequestUpdate(HttpServletRequest req) throws ServletException, IOException, MimeTypeParseException, SQLException {
        final HttpSession session = req.getSession(false);
        String oldname= (String) session.getAttribute(UserFilter.USER_ATTRIBUTE);
        LOGGER.info("oldname parse: {}", oldname);
        int user_id = (int) new GetUserIDbyUsernameDAO(getConnection(), oldname).access().getOutputParam();
        User olduser = new GetUserPersonalInfoDAO(getConnection(), user_id).access().getOutputParam();
        String username=null;
        String email = null;
        String password = null;
        String name =null;
        String surname = null;
        String province = null;
        String cap = null;
        String city = null;
        String phoneNumber=null;
        byte[] photo = null;
        String photo_type = null;
        int coins = 0;

        LOGGER.info("prima for");
        for(Part p : req.getParts())
        {
            LOGGER.info("for");
            switch (p.getName())
            {
                case "username":
                    try(InputStream is = p.getInputStream())
                    {
                        username = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        LOGGER.info("entra username {}", username);
                    }
                    break;
                case "email":
                    try(InputStream is = p.getInputStream())
                    {
                        email = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        LOGGER.info(email);
                    }
                    break;
                case "password":
                    try(InputStream is = p.getInputStream())
                    {
                        password = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        LOGGER.info(password);
                    }
                    break;
                case "province":
                    try(InputStream is = p.getInputStream())
                    {
                        province = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        LOGGER.info(province);
                    }
                    break;
                case "cap":
                    try(InputStream is = p.getInputStream())
                    {
                        cap = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        LOGGER.info(cap);
                    }
                    break;
                case "city":
                    try(InputStream is = p.getInputStream())
                    {
                        city = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        LOGGER.info(city);
                    }
                    break;
                case "phone_number":
                    try(InputStream is = p.getInputStream())
                    {
                        phoneNumber = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        LOGGER.info(phoneNumber);
                    }
                    break;

                case "photo":
                    photo_type = p.getContentType();
                    LOGGER.info("Trying to upload the image: {}", photo_type);
                    if(!photo_type.equals("application/octet-stream"))
                    {
                        switch (photo_type.toLowerCase().trim()) {
                            case "image/png":
                            case "image/jpeg":
                            case "image/jpg":
                                break;
                            default:
                                LOGGER.error("Unsupported MIME media type %s for product photo.", photo_type);
                                throw new MimeTypeParseException(String.format("Unsupported MIME media type %s for product photo.", photo_type));
                        }
                        try (InputStream is = p.getInputStream())
                        {
                            photo = is.readAllBytes();
                            if(photo==null){
                                LOGGER.info("null photo");
                            }
                        }
                    }
                    else
                    {
                        LOGGER.error("Problems while reading the image");
                        photo_type = null;
                    }
                    break;
            }
        }
        User u = new User(olduser.getId(), olduser.getName(), olduser.getSurname(), username, password, province, city, cap, email, phoneNumber, photo, photo_type, olduser.getCoinsCounter(), olduser.getPenaltyCounter());
        //creates a new product from the request
        return u;
    }

    /**
     * Displays user information based on the provided HttpServletRequest and HttpServletResponse.
     * This method retrieves user information from the database and forwards it to the appropriate JSP page for display.
     *
     * @param req The HttpServletRequest object containing user data.
     * @param res The HttpServletResponse object for sending the response.
     */


    private void displayUserInfo(HttpServletRequest req, HttpServletResponse res) {
        ArrayList<Comic> comics = new ArrayList<>();
        ArrayList<Double> rep=new ArrayList<>();
        MexFromApp m = null;
        int user;
        LOGGER.info("DISPLAY INFO");
        try{
            user = getUserIdFromUsername(req.getParameter("id"));
            LOGGER.info("user: " + req.getParameter("id"));
            comics=new GetUserInfoAndVisibleComicsDAO(getConnection(), user).access().getOutputParam();
            rep=new GetUserReputationsDAO(getConnection(), user).access().getOutputParam();
            req.setAttribute("reputations", rep);
            req.setAttribute("comics", comics);
            req.setAttribute("message", m);
            req.getRequestDispatcher("/jsp/info_of_another_user.jsp").forward(req, res);
            LOGGER.info("Request forwarded");
        } catch (ServletException | SQLException e) {
            MexFromApp mex = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        } catch (IOException e) {
            m = new MexFromApp("An error occurred","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
    }

    /**
     * Displays personal user information based on the provided HttpServletRequest and HttpServletResponse.
     * This method retrieves personal user information from the database and forwards it to the profile JSP page for display.
     *
     * @param req The HttpServletRequest object containing user data.
     * @param res The HttpServletResponse object for sending the response.
     */
    public void displayPersonalInfo(HttpServletRequest req, HttpServletResponse res) {
        User userDao = null;
        ArrayList<Double> rep=new ArrayList<>();
        MexFromApp m = null;
        int user;

        final HttpSession session = req.getSession(false);
        try{
            user = parseRequestUserId(req);
            LOGGER.info("user: %d", user);
            userDao=new GetUserPersonalInfoDAO(getConnection(), user).access().getOutputParam();
            rep=new GetUserReputationsDAO(getConnection(), user).access().getOutputParam();
            req.setAttribute("reputations", rep);
            req.setAttribute("user", userDao);
            req.setAttribute("message", m);
            req.getRequestDispatcher("/jsp/profile.jsp").forward(req, res);
            LOGGER.info("Request forwarded");
        } catch (ServletException | SQLException e) {
            MexFromApp mex = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        } catch (IOException e) {
            m = new MexFromApp("An error occurred","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);

        }

    }

    /**
     * Parses the HttpServletRequest to retrieve the user ID.
     * This method is used internally to extract the user ID from the session.
     *
     * @param req The HttpServletRequest object.
     * @return The user ID parsed from the session.
     * @throws ServletException If an error occurs during parsing.
     */

    private int parseRequestUserId(HttpServletRequest req) throws ServletException{
        final HttpSession session = req.getSession(false);
        int user_id=Integer.MIN_VALUE;
        if (session == null)
        {
            LOGGER.error("No session. Cannot show comic info.");
            LogContext.removeIPAddress();
            LogContext.removeAction();
            throw new ServletException("No session. Cannot show comic info.");
        }
        String user= (String) session.getAttribute(UserFilter.USER_ATTRIBUTE);
        LOGGER.info("username: {}", user);

        try {
            user_id= (int) new GetUserIDbyUsernameDAO(getConnection(), user).access().getOutputParam();
        } catch (SQLException e) {
            MexFromApp m = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
        return user_id;

    }

    /**
     * Retrieves the user ID from the username.
     * This method queries the database to get the user ID based on the provided username.
     *
     * @param username The username of the user.
     * @return The user ID associated with the username.
     * @throws ServletException If an error occurs during database access.
     */
    private int getUserIdFromUsername(String username) throws ServletException{

        int user_id=Integer.MIN_VALUE;
        try {
            user_id= (int) new GetUserIDbyUsernameDAO(getConnection(), username).access().getOutputParam();
        } catch (SQLException e) {
            MexFromApp m = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
        return user_id;

    }

    /**
     * Performs login operations based on the provided HttpServletRequest, HttpServletResponse, and validation flag.
     * This method authenticates users, handles session management, and redirects to appropriate pages.
     *
     * @param req      The HttpServletRequest object containing login credentials.
     * @param res      The HttpServletResponse object for sending the response.
     * @param isValid  A boolean flag indicating whether the login credentials are valid.
     * @throws ServletException If an error occurs during login operations.
     * @throws IOException      If an error occurs during I/O operations.
     */
    public void loginOperations(HttpServletRequest req, HttpServletResponse res, boolean isValid) throws ServletException, IOException {

        User userDao = null;
        MexFromApp m = null;

        String regex_psw = "^(?=.*[A-Z])(?=.*[0-9]).{8,}$";


        try {
            //take from the request, the parameters (email and password)
            String username = req.getParameter("username");
            String password = req.getParameter("password");

            LOGGER.info("user {} is trying to login", username);

            //already checked that username and psw are valid
            if(isValid){
                //username = username.toLowerCase();
                //LOGGER.info("username to lower {}", username);

                User u = new User(username, password);

                // try to find the user in the database
                userDao = new UserLoginDAO(getConnection(),u).access().getOutputParam();
                LOGGER.info("username {}", userDao.getUsername());
                //the UserLoginDAO will tell us if the username exists and the password
                //matches

                if (userDao == null){
                    //if not, tell it to the user
                    m = new MexFromApp("User does not exist","E4A6","Missing user");
                    LOGGER.error("problems with username: {}", m.getMessage());
                    req.getRequestDispatcher("/jsp/login.jsp").forward(req, res);
                    LOGGER.info("Request forwarded");

                }
                else{
                    int user_id= (int) new GetUserIDbyUsernameDAO(getConnection(), userDao.getUsername()).access().getOutputParam();
                    int pen= (int) new GetPenaltyCounterDAO(getConnection(), user_id).access().getOutputParam();
                    // the user exists and can access
                    if(pen>=3){
                        //if not, tell it to the user
                        m = new MexFromApp("Pay attention: you've reached 3 penalties\n! By now, you will only able to complete your negotiation, but you can't accept any new request and you can't borrow any comic.","E4B0","Too many penalties");
                        LOGGER.error("User logged in has 3 penalties");
                    }
                    else{
                        m = new MexFromApp("Login success");
                    }
                    LOGGER.info("the USER {} LOGGED IN",userDao.getUsername());
                    req.setAttribute("message", m);
                    HttpSession session = req.getSession();
                    session.setAttribute(UserFilter.USER_ATTRIBUTE, userDao.getUsername());
                    res.sendRedirect(String.format("%s/", req.getContextPath()));
                }
            }
            //check whether the input information are valid or not
            else{
                if (username == null || username.equals("")) {
                    //the username is null (was not set on the parameters) or an empty string
                    //notify this to the user
                    m = new MexFromApp("Insert an username","E4B1","Missing fields");
                    LOGGER.error("problems with fields: {}", m.getMessage());
                    req.setAttribute("message", m);
                    req.getRequestDispatcher("/jsp/homepage.jsp").forward(req, res);
                    LOGGER.info("Request forwarded");

                }
                else if (password == null || password.equals("")) {
                    //the password was empty

                    m = new MexFromApp("Insert the password","E4B1","Missing fields");
                    LOGGER.error("problems with fields: {}", m.getMessage());
                    req.setAttribute("message", m);
                    req.getRequestDispatcher("/jsp/homepage.jsp").forward(req, res);
                    LOGGER.info("Request forwarded");

                }
                // check password is compliant
                else if (!password.matches(regex_psw)){
                    m = new MexFromApp("This password is not compliant","E4B2","Password not compliant");

                    LOGGER.error("problems with fields: {}", m.getMessage());
                    LOGGER.error("isError: {}", m.isError());
                    req.setAttribute("message", m);
                    req.getRequestDispatcher("/jsp/homepage.jsp").forward(req, res);
                    LOGGER.info("Request forwarded");

                }
                else{
                    //try to authenticate the user
                    LOGGER.info("username {}", username);
                    User u = new User(username, password);
                    // try to find the user in the database
                    userDao = new UserLoginDAO(getConnection(),u).access().getOutputParam();
                    //the UserLoginDAO will tell us if the username exists and the password
                    //matches
                    if (userDao == null){
                        //if not, tell it to the user
                        m = new MexFromApp("The user does not exist","E4A6","Missing user");
                        LOGGER.error("problems with user: {}", m.getMessage());
                        req.setAttribute("message", m);
                        req.getRequestDispatcher("/jsp/homepage.jsp").forward(req, res);
                        LOGGER.info("Request forwarded");

                    }
                    else{
                        int user_id= (int) new GetUserIDbyUsernameDAO(getConnection(), userDao.getUsername()).access().getOutputParam();
                        int pen= (int) new GetPenaltyCounterDAO(getConnection(), user_id).access().getOutputParam();
                        // the user exists and can access
                        if(pen>=3){
                            //if not, tell it to the user
                            m = new MexFromApp("Pay attention: you've reached 3 penalties\n! By now, you will only able to complete your negotiation, but you can't accept any new request and you can't borrow any comic.","E4B0","Too many penalties");
                            LOGGER.error("User logged in has 3 penalties");
                            LOGGER.info("Request forwarded");
                        }
                        else{
                            m = new MexFromApp("Login success");
                        }
                        // the user exists and can access
                        LOGGER.info("the USER {} LOGGED IN",userDao.getUsername());
                        req.setAttribute("message", m);
                        HttpSession session = req.getSession();
                        session.setAttribute(UserFilter.USER_ATTRIBUTE, userDao.getUsername());
                        res.sendRedirect(String.format("%s/", req.getContextPath()));
                    }
                }
            }

        } catch (SQLException e){
            m = new MexFromApp("An error occurred SQL","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
            req.getRequestDispatcher("/jsp/homepage.jsp").forward(req, res);
            LOGGER.info("Request forwarded");
        }
        catch (NumberFormatException e){
            m = new MexFromApp("An error occurred handling numbers","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
            req.getRequestDispatcher("/jsp/homepage.jsp").forward(req, res);
            LOGGER.info("Request forwarded");
        }

        /*finally{
           // writePage(userDao,m,res);
        }*/
    }

    /**
     * Performs user registration operations based on the provided HttpServletRequest and HttpServletResponse.
     * This method validates registration data, checks for existing users, and handles registration.
     *
     * @param req The HttpServletRequest object containing registration data.
     * @param res The HttpServletResponse object for sending the response.
     * @throws IOException If an error occurs during I/O operations.
     */
    public void registrationOperations(HttpServletRequest req, HttpServletResponse res) throws IOException {

        User userDao = null;
        MexFromApp m = null;
        User u = null;
        final HttpSession session = req.getSession(false);
        try {

            u=parseRequest(req);

            LOGGER.info("user {} is trying to register {}",u.getUsername(), u.getPhotoMediaType());
            // regex to validate email and password
            String regex_psw = "^(?=.*[A-Z])(?=.*[0-9]).{8,}$";
            String regex_email  = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";

            //check that all registrations parameters have been set and are not null
            if (    u.getMail()==null||u.getMail().equals("") ||
                    u.getUsername()==null||u.getUsername().equals("") ||
                    u.getPassword()==null||u.getPassword().equals("")||
                    u.getName()==null||u.getName().equals("")||
                    u.getSurname()==null||u.getSurname().equals("") ||
                    u.getProvince()==null||u.getProvince().equals("") ||
                    u.getCAP()==null||u.getCAP().equals("") ||
                    u.getCity()==null||u.getCity().equals("")
            ){

                m = new MexFromApp("Some fields are empty","E4B1","Missing fields");
                LOGGER.error("problems with fields: {}", m.getMessage());

            }
            // check password is compliant
            else if (!u.getPassword().matches(regex_psw)){
                m = new MexFromApp("This password is not compliant","E4B2","Password not compliant");

                LOGGER.error("problems with fields: {}", m.getMessage());

            }
            // check email is compliant
            else if (!u.getMail().matches(regex_email)){
                m = new MexFromApp("This is not an email","E4B2","Email not compliant");
                LOGGER.error("problems with fields: {}", m.getMessage());

            }
            else {

                // all the parameters are correct
                // check if the user already exist in the database
                boolean checkUser = new GetUserExistenceDAO(getConnection(), u.getUsername()).access().getOutputParam();
                // initialize a new user
                if(checkUser){
                    m = new MexFromApp("The user is already subrscribed!","E4B6","Signup not allowed");
                    LOGGER.error("problems with fields: {}", m.getMessage());

                }
                else {
                    new UserSignupDAO(getConnection(),u).access().getOutputParam();

                    LOGGER.info("REGISTERED USER {}", u.getUsername());

                    //if the registration ended correctly, forward the user to the
                    //login service: note that, now the login service will login the user
                    //and create the session. We are not redirecting the user to the
                    //login page

                    loginOperations(req,res, true);
                }

            }




        }
        catch (SQLException | ServletException e) {

            m = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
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


    }

    /**
     * Parses the HttpServletRequest to retrieve user registration data.
     * This method extracts user registration details from form parameters and handles file uploads.
     *
     * @param req The HttpServletRequest object containing registration data.
     * @return A User object containing parsed registration data.
     * @throws ServletException      If an error occurs during parsing.
     * @throws IOException           If an error occurs during I/O operations.
     * @throws MimeTypeParseException If an error occurs while parsing the MIME type.
     * @throws SQLException          If an error occurs during database access.
     */
    private User parseRequest(HttpServletRequest req) throws ServletException, IOException, MimeTypeParseException, SQLException {
        String username=null;
        String email = null;
        String password = null;
        String name =null;
        String surname = null;
        String province = null;
        String cap = null;
        String city = null;
        String phoneNumber=null;
        byte[] photo = null;
        String photo_type = null;
        for(Part p : req.getParts())
        {
            switch (p.getName())
            {
                case "username":
                    try(InputStream is = p.getInputStream())
                    {
                        username = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "email":
                    try(InputStream is = p.getInputStream())
                    {
                        email = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "password":
                    try(InputStream is = p.getInputStream())
                    {
                        password = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "first_name":
                    try(InputStream is = p.getInputStream())
                    {
                        name = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "last_name":
                    try(InputStream is = p.getInputStream())
                    {
                        surname = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "province":
                    try(InputStream is = p.getInputStream())
                    {
                        province = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "cap":
                    try(InputStream is = p.getInputStream())
                    {
                        cap = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "city":
                    try(InputStream is = p.getInputStream())
                    {
                        city = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "phone_number":
                    try(InputStream is = p.getInputStream())
                    {
                        phoneNumber = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "photo":
                    photo_type = p.getContentType();
                    LOGGER.info("Trying to upload the image: {}", photo_type);
                    if(!photo_type.equals("application/octet-stream"))
                    {
                        switch (photo_type.toLowerCase().trim()) {
                            case "image/png":
                            case "image/jpeg":
                            case "image/jpg":
                                break;
                            default:
                                LOGGER.error("Unsupported MIME media type %s for product photo.", photo_type);
                                throw new MimeTypeParseException(String.format("Unsupported MIME media type %s for product photo.", photo_type));
                        }
                        try (InputStream is = p.getInputStream())
                        {
                            photo = is.readAllBytes();
                            if(photo==null){
                                LOGGER.info("null photo");
                            }
                        }
                    }
                    else
                    {
                        LOGGER.error("Problems while reading the image");
                        photo_type = null;
                    }
                    break;
            }
        }
        User u = new User(Integer.MIN_VALUE, name, surname, username, password, province, city, cap, email, phoneNumber, photo, photo_type, Integer.MIN_VALUE, Integer.MIN_VALUE);
        //creates a new product from the request
        return u;
    }

    /**
     * Writes the response page based on the provided user data and message.
     * This method constructs an HTML response page to inform the user about the outcome of an operation.
     * @param s   The User object representing the logged-in user.
     * @param m    The MexFromApp object containing message details.
     * @param res  The HttpServletResponse object for sending the response.
     * @throws IOException If an error occurs during I/O operations.
     */

    public void writePage(User s,MexFromApp m, HttpServletResponse res) throws IOException{

        try{
            if(m == null){
                m = new MexFromApp("An error occurred - null","E200","Unknown error");
            }
            // set the MIME media type of the response
            res.setContentType("text/html; charset=utf-8");

            // get a stream to write the response
            PrintWriter out = res.getWriter();

            // write the HTML page
            out.printf("<!DOCTYPE html>%n");

            out.printf("<html lang=\"en\">%n");
            out.printf("<head>%n");
            out.printf("<meta charset=\"utf-8\">%n");
            out.printf("<title>Login</title>%n");
            out.printf("</head>%n");

            out.printf("<body>%n");


            if (m.isError()) {
                out.printf("<h1>USER LOGIN - ERROR</h1>%n");
                out.printf("<hr/>%n");
                out.printf("<ul>%n");
                out.printf("<li>error code: %s</li>%n", m.getErrorCode());
                out.printf("<li>message: %s</li>%n", m.getMessage());
                out.printf("<li>details: %s</li>%n", m.getErrorDetails());
                out.printf("</ul>%n");
            } else {
                out.printf("<h1>USER LOGIN - SUCCESS</h1>%n");
                out.printf("<hr/>%n");
                out.printf("<p>%s</p>%n", m.getMessage());
                out.printf("<ul>%n");
                out.printf("<li>username: %s</li>%n", s.getUsername());
                out.printf("</ul>%n");
                out.printf("<button class=\"button\" onclick=\"window.location.href='/'\">back to home</button>");
            }

            out.printf("</body>%n");

            out.printf("</html>%n");

            // flush the output stream buffer
            out.flush();

            // close the output stream
            out.close();
        } catch (IOException ex) {
            LOGGER.error(new StringFormattedMessage("Unable to send response when logging user %d.", s.getUsername()), ex);
            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }

    }

}
