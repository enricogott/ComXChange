package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.dao.*;
import it.unipd.dei.webapp.resources.*;
import it.unipd.dei.webapp.filter.UserFilter;

import java.awt.datatransfer.MimeTypeParseException;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Part;
import jakarta.servlet.http.HttpSession;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.apache.logging.log4j.message.StringFormattedMessage;
import java.sql.SQLException;
import java.util.ArrayList;

import static java.lang.Integer.parseInt;

/**
 * Servlet implementation class ComicServlet
 * This servlet handles operations related to comic books, such as adding, updating, and requesting information about them.
 */
@WebServlet(name = "ComicServlet", value = "/comic/*")

//managing add comic case

public class ComicServlet extends AbstractDatabaseServlet {

    /**
     * Processes GET requests.
     * @param request The HTTP request
     * @param response The HTTP response
     * @throws ServletException If a servlet-specific error occurs
     * @throws IOException If an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LogContext.setIPAddress(request.getRemoteAddr());
        LogContext.setResource(request.getRequestURI());
        LogContext.setAction("ADD COMIC");

        String op = request.getRequestURI();
        op = op.substring(op.lastIndexOf("comic") + 6);
        LOGGER.info("op {}", op);


        switch (op) {

            case "add":
                //forwarding to the html page
                request.getRequestDispatcher("/jsp/add_comics.jsp").forward(request, response);
                break;
            case "info":
                getInfoComic(request, response);
                break;
            case "update":
                int comic_id = parseInt(request.getParameter("id"));
                try {
                    Comic curr_comic = new GetComicInfoDAO(getConnection(), comic_id).access().getOutputParam();
                    request.setAttribute("comic", curr_comic);
                    request.getRequestDispatcher("/jsp/update_comic.jsp").forward(request, response);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                //request.getRequestDispatcher("/html/update_comic.html").forward(request, response);
                break;
            default:
                MexFromApp m = new MexFromApp("Unknown operation", "E4A7", "Operation not implemented");
                LOGGER.error("stacktrace {}:", m.getMessage());
        }
    }

    /**
     * Processes POST requests.
     * @param req The HTTP request
     * @param res The HTTP response
     * @throws ServletException If a servlet-specific error occurs
     * @throws IOException If an I/O error occurs
     */

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        //take the request uri
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setResource(req.getRequestURI());
        LogContext.setAction("ADD_COMIC");
        String op = req.getRequestURI();

        op = op.substring(op.lastIndexOf("comic") + 6);
        LOGGER.info("op {}", op);

        switch (op) {

            case "add":
                // the requested operation is adding a new comic
                addOperations(req, res);
                break;

            case "request":
                sendRequest(req, res);
                break;

            case "update":
                try {
                    updateComicInfo(req, res);
                }
                catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                break;


            default:
                MexFromApp m = new MexFromApp("Unknown operation", "E4A7", "Operation Unknown");
                LOGGER.error("stacktrace {}:", m.getMessage());
                // the requested operation is unknown
//                writeError(res, ErrorCode.OPERATION_UNKNOWN);
        }
    }

    /**
     * Updates comic book information.
     * @param req The HTTP request
     * @param res The HTTP response
     * @throws IOException If an I/O error occurs
     * @throws SQLException If a database access error occurs
     * @throws ServletException If a servlet-specific error occurs
     */


    public void updateComicInfo(HttpServletRequest req, HttpServletResponse res) throws IOException, SQLException, ServletException {
        final HttpSession session = req.getSession(false);
        MexFromApp m = null;
        Comic comicDao = null;
        int comic_id = -1;

        if (session == null)
        {
            LOGGER.error("No session. Cannot show user info.");
            LogContext.removeIPAddress();
            LogContext.removeAction();
            throw new ServletException("No session. Cannot show user info.");
        }

        try {
            comic_id = parseInt(req.getParameter("id"));
            LOGGER.info("comic id to be modified: {}", comic_id);
            LOGGER.info("REQ: {}", req);
            Comic curr_comic = new GetComicInfoDAO(getConnection(), comic_id).access().getOutputParam();

            User owner = curr_comic.getUser();
            int owner_id = owner.getId();

            String username = (String) session.getAttribute(UserFilter.USER_ATTRIBUTE);
            int user_id = new GetUserIDbyUsernameDAO(getConnection(), username).access().getOutputParam();

            if (user_id != owner_id) {

                m = new MexFromApp("User not allowed", "E4B4","This user cannot modify this comic");

                res.setContentType("text/html; charset=utf-8");
                PrintWriter out = res.getWriter();
                out.printf("<!DOCTYPE html>%n");
                out.printf("<html lang=\"en\">%n");
                out.printf("<head>%n");
                out.printf("<meta charset=\"utf-8\">%n");
                out.printf("<title>Add Comic</title>%n");
                out.printf("</head>%n");
                out.printf("<body>%n");
                out.printf("<h1>UPDATING COMIC - ERROR</h1>%n");
                out.printf("<hr/>%n");
                out.printf("<ul>%n");
                out.printf("<li>message: %s</li>%n", m.getMessage());
                out.printf("</ul>%n");
                out.printf("</body>%n");
                out.printf("</html>%n");
                out.flush();
                out.close();
            } else {

                /*req.setAttribute("comic", curr_comic);
                req.getRequestDispatcher("/jsp/update_comic.jsp").forward(req, res);*/

                Comic comic = parseRequestUpdate(req);

                LOGGER.info("request parsed");

                LOGGER.info("id: {}", comic.getUser().getId());
                if (comic.getTitle() == null || comic.getTitle().equals("") ||
                        //comic.getPublishingHouse() == null || comic.getPublishingHouse().equals("") ||
                        comic.getYear() == Integer.MIN_VALUE ||
                        //collection==null||collection.equals("")||
                        //comic.getComic_number() == null || comic.getComic_number().equals("") ||
                        comic.getCategory() == null || comic.getCategory().equals("") ||
                        //user_id == null || user_id.equals("") ||
                        //comic.getIsbn() == null || comic.getIsbn().equals(""))||
                        comic.getWearState() == null || comic.getWearState().equals("")) {
                    m = new MexFromApp("Some fields are empty", "E4B1", "Missing fields");
                    LOGGER.error("problems with fields: {}", m.getMessage());
                } else {
                    new UpdateComicDAO(getConnection(), comic, comic_id).access().getOutputParam();
                    //new RemoveImagesDAO(getConnection(), comic_id).access().getOutputParam();

                    m = new MexFromApp("Comic successfully updated!");
                    comicDao=new GetComicInfoDAO(getConnection(), comic_id).access().getOutputParam();
                    req.setAttribute("comic", comicDao);
                    req.setAttribute("message", m);
                    req.getRequestDispatcher("/jsp/info_comic.jsp").forward(req, res);

                    LOGGER.info("Comic {} {} {} has been modified", comic.getTitle(), comic.getComic_number(), comic.getPublishingHouse());
                }
            }
        }
        catch (SQLException | NumberFormatException e) {
            LOGGER.error("Invalid comic format");
            m = new MexFromApp("Wrong resource provided", "E4B9","");

        }
        catch(MimeTypeParseException | ServletException e){
            LOGGER.error("Unsupported media type");
            m = new MexFromApp("Unsupported input media type", "E4A4", "Missing fields");

        }

       /* finally{
            writePage(comicDao,m,res);
        }*/
    }

    /**
     * Parses the request to update comic book information.
     * @param req The HTTP request
     * @return The updated comic book object
     * @throws ServletException If a servlet-specific error occurs
     * @throws IOException If an I/O error occurs
     * @throws MimeTypeParseException If an error occurs during MIME type parsing
     * @throws SQLException If a database access error occurs
     */


    private Comic parseRequestUpdate(HttpServletRequest req) throws ServletException, IOException, MimeTypeParseException, SQLException {

        final HttpSession session = req.getSession(false);

        String title=null;
        String publishing_house = null;
        String year = null;
        String collection =null;
        String comic_number = null;
        String category = null;
        String wear_state = null;
        String isbn = null;
        byte[] photo = null;
        String photoMediaType = null;
        String user=null;
        ArrayList<Image> album = new ArrayList<>();
        int album_length = 0;


        int comic_id = parseInt(req.getParameter("id"));
        LOGGER.info("comic id to be modified: {}", comic_id);
        Comic curr_comic = new GetComicInfoDAO(getConnection(), comic_id).access().getOutputParam();

        int user_id= parseRequestId(req);
        for(Part p : req.getParts())
        {
            switch (p.getName())
            {
                case "title":
                    try(InputStream is = p.getInputStream())
                    {
                        String input = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        if(!input.isEmpty()){
                            title = input;
                        }
                    }
                    break;
                case "publishing_house":
                    try(InputStream is = p.getInputStream())
                    {
                        String input = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        if(!input.isEmpty()){
                            publishing_house = input;
                        }
                        else{
                            publishing_house = curr_comic.getTitle();
                        }
                    }
                    break;
                case "publishing_year":
                    try(InputStream is = p.getInputStream())
                    {
                        String input = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        if(!input.isEmpty()){
                            year = input;
                        }
                        else{
                            year = curr_comic.getTitle();
                        }
                    }
                    break;
                case "collection":
                    try(InputStream is = p.getInputStream())
                    {
                        String input = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        if(!input.isEmpty()){
                            collection = input;
                        }
                        else{
                            collection = curr_comic.getCollection();
                        }
                    }
                    break;
                case "comic_number":
                    try(InputStream is = p.getInputStream())
                    {
                        String input = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        if(!input.isEmpty()){
                            comic_number = input;
                        }
                        else{
                            comic_number = String.valueOf(curr_comic.getComic_number());
                        }
                    }
                    break;
                case "isbn":
                    try(InputStream is = p.getInputStream())
                    {
                        String input = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                        if(!input.isEmpty()){
                            isbn = input;
                        }
                        else{
                            isbn = curr_comic.getIsbn();
                        }
                    }
                    break;
                case "comicimageUpload":
                    LOGGER.info("DENTRO PHOTO");
                    photoMediaType = p.getContentType();
                    if(!photoMediaType.equals("application/octet-stream")) {
                        switch (photoMediaType.toLowerCase().trim()) {

                            case "image/png":
                            case "image/jpeg":
                            case "image/jpg":
                                // nothing to do
                                break;

                            default:
                                //                            LOGGER.error("Unsupported MIME media type %s for employee photo.", photoMediaType);

                                throw new MimeTypeParseException(
                                        String.format("Unsupported MIME media type %s for employee photo.",
                                                photoMediaType));
                        }

                        try (InputStream is = p.getInputStream()) {
                            photo = is.readAllBytes();
                        }
                        Image image = new Image(album_length, photo, photoMediaType);
                        album_length += 1;
                        album.add(image);

                    }
                    else
                    {
                        LOGGER.error("Problems while reading the image");
                        photoMediaType = null;
                    }
                    break;

            }
        }
        User user1= new User(user_id);
        Comic comic;
        if(comic_number.equals("") || comic_number==null){
            comic = new Comic(Integer.MIN_VALUE, isbn, title, publishing_house, Integer.parseInt(year), collection, Integer.MIN_VALUE, 0.0, true, curr_comic.getWearState(), curr_comic.getCategory(), false, album, user1);
        }
        else {
            LOGGER.error("Comic number {}", comic_number);
            comic = new Comic(Integer.MIN_VALUE, isbn, title, publishing_house, Integer.parseInt(year), collection, Integer.parseInt(comic_number), 0.0, true, curr_comic.getWearState(), curr_comic.getCategory(), false, album, user1);

        }
        //creates a new product from the request
        return comic;
    }

    /**
     * Sends a request to borrow a comic.
     *
     * @param req The HTTP servlet request.
     * @param res The HTTP servlet response.
     */
    private void sendRequest(HttpServletRequest req, HttpServletResponse res) {
        int comic_id = Integer.MIN_VALUE, lender_id=Integer.MIN_VALUE, borrower_id=Integer.MIN_VALUE;
        Comic comicDao = null;
        MexFromApp m = null;
        boolean possible=false;
        boolean already_exist = false;

        try {

            comic_id = parseInt(req.getParameter("comic_id"));
            lender_id=parseInt(req.getParameter("lender_id"));
            borrower_id=parseRequestId(req);

            //we need to check if the borrower has 3 penalties --> he can't send requests
            int pen_borrower= (int) new GetPenaltyCounterDAO(getConnection(), borrower_id).access().getOutputParam();
            //we need to check if the lender has 3 penalties --> he can't receive requests
            int pen_lender = (int) new GetPenaltyCounterDAO(getConnection(), lender_id).access().getOutputParam();


            if(lender_id==borrower_id){
                LOGGER.info("User cannot send a request to its own comic: user id = " + borrower_id);
                m = new MexFromApp("You can't send a request to yourself","E4B4","Operation Not Permitted");
            }
            else if(pen_borrower>=3) {
                //we need to check if the user who want to borrow the comic has 3 penalties
                LOGGER.info("User has 3 penalties, he can't borrow comics. user id = "+ borrower_id);
                m = new MexFromApp("You can't send a request, you've reached 3 penalties","E4B0","Operation Not Permitted");
            }
            else if(pen_lender >= 3){
                //we need to check if the user who want to borrow the comic has 3 penalties
                LOGGER.info("User has 3 penalties, he can't lend comics anymore. user id = "+ lender_id);
                m = new MexFromApp("You can't send a request to this user that has reached 3 penalties","E4B0","Operation Not Permitted");
            }
            else{
                LOGGER.info("comic: %d", comic_id);
                ArrayList results = new SendRequestDAO(getConnection(),comic_id, lender_id, borrower_id).access().getOutputParam();
                possible = (boolean) results.get(0);
                already_exist = (boolean) results.get(1);
                if(already_exist) {
                    m = new MexFromApp("You've already sent a request, check in the section My-interests","E4B6", "Operation not permitted");
                }else {
                    if(possible){
                        m = new MexFromApp("Request successfully sent");
                    }
                    else{
                        m = new MexFromApp("Not enough coins to send a new request", "E4B7", "Operation not permitted");
                    }
                }

            }


            req.setAttribute("message", m);

            comicDao=new GetComicInfoDAO(getConnection(), comic_id).access().getOutputParam();
            req.setAttribute("comic", comicDao);
            req.setAttribute("message", m);
            req.getRequestDispatcher("/jsp/info_comic.jsp").forward(req, res);

        }
        catch (ServletException e){
            LOGGER.error("stacktrace:", e);
        }
        catch (SQLException e){
            m = new MexFromApp("An error occurred SQL","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        } catch (IOException e) {
            m = new MexFromApp("An error occurred","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
    }

    /**
     * Retrieves information about a comic.
     *
     * @param req The HTTP servlet request.
     * @param res The HTTP servlet response.
     * @throws IOException If an I/O error occurs.
     */
    public void getInfoComic(HttpServletRequest req, HttpServletResponse res) throws IOException {
        int comic_id = -1;
        Comic comicDao = null;
        MexFromApp m = null;

        try {
            //comic_id = parseRequestComicId(req);
            //new GetComicInfoDAO(getConnection(), comic_id);
            comic_id = parseInt(req.getParameter("id"));
            LOGGER.info("comic: %d", comic_id);
            comicDao=new GetComicInfoDAO(getConnection(), comic_id).access().getOutputParam();
            req.setAttribute("comic", comicDao);
            req.setAttribute("message", m);
            req.getRequestDispatcher("/jsp/info_comic.jsp").forward(req, res);
            LOGGER.info("Request forwarded, number of images: {}", comicDao.getAlbum().size());
        }
        catch (ServletException e){
            LOGGER.error("stacktrace:", e);
        }
        catch (SQLException e){
            m = new MexFromApp("An error occurred SQL","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
        //finally{
        //    writePage(comicDao,m,res);
        //}
    }

    /**
     * Adds comic operations based on the request.
     *
     * @param req The HTTP servlet request.
     * @param res The HTTP servlet response.
     * @throws IOException If an I/O error occurs.
     */
    public void addOperations(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {

        MexFromApp m = null;
        Comic comic=null;
        try {
            comic = parseRequest(req);
            LOGGER.info("request parsed");

            try{
                LOGGER.info("id: {}", comic.getUser().getId());
                if (comic.getTitle() == null || comic.getTitle().equals("") ||
                        //comic.getPublishingHouse() == null || comic.getPublishingHouse().equals("") ||
                        comic.getYear() == Integer.MIN_VALUE ||
                        //collection==null||collection.equals("")||
                        //comic.getComic_number() == null || comic.getComic_number().equals("") ||
                        comic.getCategory() == null || comic.getCategory().equals("") ||
                        //user_id == null || user_id.equals("") ||
                        //comic.getIsbn() == null || comic.getIsbn().equals("")
                        comic.getWearState() == null || comic.getWearState().equals("")
                ) {
                    m = new MexFromApp("Some fields are empty", "E4B1", "Missing fields");
                    LOGGER.error("problems with fields: {}", m.getMessage());
                }else if(comic.getUser().getId()==Integer.MIN_VALUE){
                    res.sendRedirect(String.format("%s/user/login", req.getContextPath()));
                }else{
                    new InsertComicDAO(getConnection(), comic).access().getOutputParam();
                    m = new MexFromApp("Comic successfully added!");
                    LOGGER.info("Comic {} {} {} has being add", comic.getTitle(), comic.getComic_number(), comic.getPublishingHouse());

                }
            }
            catch (SQLException | NumberFormatException e) {
                m = new MexFromApp("An error occurred SQL","E5A1",e.getMessage());

                LOGGER.error("Invalid comic format");
            }
        }
        catch(MimeTypeParseException e){
            LOGGER.error("Invalid media type");
            m = new MexFromApp("Invalid media type","E4A4",e.getMessage());

        }
        catch (ServletException e){
            LOGGER.error("No session, redirecting the user to the login page");
            res.sendRedirect(String.format("%s/user/login", req.getContextPath()));

        }
        catch (SQLException e) {
            m = new MexFromApp("An error occurred SQL, SERVLET","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
        catch (NumberFormatException e){
            m = new MexFromApp("An error occurred handling numbers","E5A1",e.getMessage());
            LOGGER.error("stacktrace:", e);
        }
        finally{
            if (!res.isCommitted()) { // Check if response is not already committed
                req.setAttribute("message", m);
                req.getRequestDispatcher("/jsp/add_comics.jsp").forward(req, res);
                //res.sendRedirect(String.format("%s/", req.getContextPath()));
            }
        }
    }

    /**
     * Parses the request to add a new comic.
     *
     * @param req The HTTP servlet request.
     * @return The new comic object.

     */


    private int parseRequestId(HttpServletRequest req) throws ServletException{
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
    private Comic parseRequest(HttpServletRequest req) throws ServletException, IOException, MimeTypeParseException, SQLException {
        String title=null;
        String publishing_house = null;
        String year = null;
        String collection =null;
        String comic_number = null;
        String category = null;
        String wear_state = null;
        String isbn = null;
        byte[] photo = null;
        String photoMediaType = null;
        String user=null;
        ArrayList<Image> album = new ArrayList<>();
        int album_length = 0;


        int user_id= parseRequestId(req);


        for(Part p : req.getParts())
        {
            switch (p.getName())
            {
                case "title":
                    try(InputStream is = p.getInputStream())
                    {
                        title = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "publishing_house":
                    try(InputStream is = p.getInputStream())
                    {
                        publishing_house = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "publishing_year":
                    try(InputStream is = p.getInputStream())
                    {
                        year = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "collection":
                    try(InputStream is = p.getInputStream())
                    {
                        collection = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "comic_number":
                    try(InputStream is = p.getInputStream())
                    {
                        comic_number = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "category":
                    try(InputStream is = p.getInputStream())
                    {
                        category = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "wear_state":
                    try(InputStream is = p.getInputStream())
                    {
                        wear_state = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "isbn":
                    try(InputStream is = p.getInputStream())
                    {
                        isbn = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();
                    }
                    break;
                case "comicimageUpload":
                    photoMediaType = p.getContentType();

                    switch (photoMediaType.toLowerCase().trim()) {

                        case "image/png":
                        case "image/jpeg":
                        case "image/jpg":
                            // nothing to do
                            break;

                        default:
//                            LOGGER.error("Unsupported MIME media type %s for employee photo.", photoMediaType);

                            throw new MimeTypeParseException(
                                    String.format("Unsupported MIME media type %s for employee photo.",
                                            photoMediaType));
                    }

                    try (InputStream is = p.getInputStream()) {
                        photo = is.readAllBytes();
                    }
                    Image image = new Image(album_length,photo,photoMediaType);
                    album_length += 1;
                    album.add(image);


                    break;

            }
        }
        User user1= new User(user_id);
        Comic comic;
        if(comic_number.equals("") || comic_number==null){
            comic = new Comic(Integer.MIN_VALUE, isbn, title, publishing_house, Integer.parseInt(year), collection, Integer.MIN_VALUE, 0.0, true, wear_state, category, false, album, user1);
        }
        else {
            LOGGER.error("Comic number {}", comic_number);
            comic = new Comic(Integer.MIN_VALUE, isbn, title, publishing_house, Integer.parseInt(year), collection, Integer.parseInt(comic_number), 0.0, true, wear_state, category, false, album, user1);

        }
        //creates a new product from the request
        return comic;
    }

    /**
     * Writes the response page with comic information.
     *
     * @param c   The comic object.
     * @param m   The message object.
     * @param res The HTTP servlet response.
     * @throws IOException If an I/O error occurs.
     */
    }