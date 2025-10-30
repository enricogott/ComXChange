package it.unipd.dei.webapp.servlet;
import it.unipd.dei.webapp.rest.*;
import it.unipd.dei.webapp.resources.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Servlet for handling REST API requests and dispatching them to the appropriate resources.
 */
public class RestDispatcherServlet extends AbstractDatabaseServlet {
    /**
     * The JSON UTF-8 MIME media type
     */
    private static final String JSON_UTF_8_MEDIA_TYPE = "application/json; charset=utf-8";

    @Override
    protected void service(final HttpServletRequest req, final HttpServletResponse res) throws IOException {

        // Set the IP address for logging purposes
        LogContext.setIPAddress(req.getRemoteAddr());

        // Get the output stream of the response
        final OutputStream out = res.getOutputStream();

        try {

            // if the requested resource was a User, delegate its processing and return
            if (processUser(req, res)) {
                LOGGER.info("Trying to process a user");
                return;
            }else if(processNegotiation(req, res)) {
                LOGGER.info("Trying to process a negotiation");
                return;
            }else if(processMessage(req,res)){
                LOGGER.info("Trying to process a negotiation");
                return;
            }


            // if none of the above process methods succeeds, it means an unknown resource has been requested
            LOGGER.warn("Unknown resource requested: %s.", req.getRequestURI());

            final MexFromApp m = new MexFromApp("Unknown resource requested.", "E4A6",
                    String.format("Requested resource is %s.", req.getRequestURI()));
            res.setStatus(HttpServletResponse.SC_NOT_FOUND);
            res.setContentType(JSON_UTF_8_MEDIA_TYPE);
            m.toJSON(out);
        } catch (Throwable t) {
            LOGGER.error("Unexpected error while processing the REST resource.", t);

            final MexFromApp m = new MexFromApp("Unexpected error.", "E5A1", t.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(out);
        } finally {

            // ensure to always flush and close the output stream
            if (out != null) {
                out.flush();
                out.close();
            }
            // Remove the IP address from the logging context
            LogContext.removeIPAddress();
        }
    }
    /**
     * Checks whether the request if for an {@link Message} resource and, in case, processes it.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @return {@code true} if the request was for an {@code Negotiation}; {@code false} otherwise.
     * @throws Exception if any error occurs.
     */
    private boolean processMessage(HttpServletRequest req, HttpServletResponse res) throws Exception {
        final String method = req.getMethod();

        String path = req.getRequestURI();
        MexFromApp m = null;

        // the requested resource was not a negotiation
        if (path.lastIndexOf("rest/chat") <= 0) {
            return false;
        }
        path = path.substring(path.lastIndexOf("rest/chat") + 9);
        LOGGER.info("path: {}", path);
        // I can have multiple paths. Split on "/"
        String[] splitted_path = path.split("/");
        LOGGER.info("splitted_path.length {}", splitted_path.length);
        if (path.length() == 0 || path.equals("/") || splitted_path.length<2) {
            LOGGER.warn("Wrong format for URI /chat/{neg_id}: no {neg_id} specified. Requested URI: %s.", req.getRequestURI());

            m = new MexFromApp("Wrong format for URI /chat/{neg_id}: no {neg_id} specified.", "E4B8",
                    String.format("Requested URI: %s.", req.getRequestURI()));
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        }else if(splitted_path.length==2){
            LOGGER.info("path length=2, method {}", method);
            switch (method) {
                case "GET":
                    new DisplayChatRR(req, res, getConnection()).serve();
                    break;
                default:
                    LOGGER.warn("Unsupported operation for URI /user: %s.", method);

                    m = new MexFromApp("Unsupported operation for URI /user.", "E4A5",
                            String.format("Requested operation %s.", method));
                    res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    m.toJSON(res.getOutputStream());
                    break;

            }
        }else if(splitted_path.length==3){// /chat/{lender}/{borrower}
            LOGGER.info("path length=3, method {}", method);
            switch (method) {
                case "POST":

                    new SendMessageRR(req, res, getConnection()).serve();
                    break;
                default:
                    LOGGER.warn("Unsupported operation for URI /user: %s.", method);

                    m = new MexFromApp("Unsupported operation for URI /user.", "E4A5",
                            String.format("Requested operation %s.", method));
                    res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    m.toJSON(res.getOutputStream());
                    break;

            }
        }

        return true;
    }

    /**
     * Checks whether the request if for an {@link Negotiation} resource and, in case, processes it.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @return {@code true} if the request was for an {@code Negotiation}; {@code false} otherwise.
     * @throws Exception if any error occurs.
     */
    private boolean processNegotiation(HttpServletRequest req, HttpServletResponse res) throws Exception {
        final String method = req.getMethod();

        String path = req.getRequestURI();
        MexFromApp m = null;

        // the requested resource was not a negotiation
        if (path.lastIndexOf("rest/negotiation") <= 0) {
            return false;
        }
        // strip everything until after the /user
        path = path.substring(path.lastIndexOf("rest/negotiation") + 16);
        LOGGER.info("path: {}", path);
        // I can have multiple paths. Split on "/"
        String[] splitted_path = path.split("/");
        LOGGER.info("splitted_path.length {}", splitted_path.length);
        if (path.length() == 0) {
            LOGGER.info("case /negotiation");
            //Check if method is post
            switch (method) {
                case "POST":
                    new CreateNegotiationRR(req, res, getConnection()).serve();
                    break;
                default:
                    LOGGER.warn("Unsupported operation for URI /user: %s.", method);

                    m = new MexFromApp("Unsupported operation for URI /user.", "E4A5",
                            String.format("Requested operation %s.", method));
                    res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    m.toJSON(res.getOutputStream());

            }


        }else if (path.contains("sent")) {//the path could be /rest/negotiation/sent/{userid}
            path = path.substring(path.lastIndexOf("sent") + 5);
            LOGGER.info("path {}", path);
            LOGGER.info("splitted path {}", splitted_path);
            if (path.length() == 0 || path.equals("/")) {
                LOGGER.warn("Wrong format for URI /negotiation/sent/{userid}: no {userid} specified. Requested URI: %s.", req.getRequestURI());

                m = new MexFromApp("Wrong format for URI /negotiation/sent/{userid}: no {id} specified.", "E4A8",
                        String.format("Requested URI: %s.", req.getRequestURI()));
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                m.toJSON(res.getOutputStream());
            } else if(splitted_path.length == 3){
                // the request URI is: /negotiation/sent/{userid}
                LOGGER.info("path length=3, method {}", method);
                switch (method) {
                    case "GET":
                        new DisplayRequestsSentRR(req, res, getConnection()).serve();

                        break;
                    default:
                        LOGGER.warn("Unsupported operation for URI rest/negotiation/sent/{userid}: %s.", method);

                        m = new MexFromApp("Unsupported operation for URI rest/negotiation/sent/{userid}.", "E4A5",
                                String.format("Requested operation %s.", method));
                        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                        m.toJSON(res.getOutputStream());
                        break;
                }
                // the only two actions that can be performed by the borrower are delete a request and confirm that the comic has been received
            }else if(splitted_path.length == 4){
                LOGGER.info("path length=4, method {}", method);

                switch (method) {

                    case "DELETE"://delete a request sent

                        // the request URI is: /negotiation/sent/{user_id}/{neg_id}
                        new DeleteRequestSentRR(req, res, getConnection()).serve();
                        break;
                    default:
                        LOGGER.warn("Unsupported operation for URI /negotiation/sent/{user_id}/{neg_id}: %s.", method);

                        m = new MexFromApp("Unsupported operation for URI /negotiation/sent/{user_id}/{neg_id}.", "E4A5",
                                String.format("Requested operation %s.", method));
                        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                        m.toJSON(res.getOutputStream());
                        break;
                }

            }else if(splitted_path.length == 5){
                LOGGER.info("path length=5, method {}", method);

                switch (method) {
                    case "PUT":
                        // the request URI is: /negotiation/sent/{user_id}/{neg_id}/{status}
                        new SetDeliveryAckRR(req, res, getConnection()).serve();
                        break;

                    default:
                        LOGGER.warn("Unsupported operation for URI /negotiation/sent/{user_id}/{neg_id}/{status}: %s.", method);

                        m = new MexFromApp("Unsupported operation for URI /negotiation/sent/{user_id}/{neg_id}/{status}.", "E4A5",
                                String.format("Requested operation %s.", method));
                        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                        m.toJSON(res.getOutputStream());
                        break;
                }

            }


        }else if(path.contains("received")) {
            LOGGER.info("contains RECEIVED");
            path = path.substring(path.lastIndexOf("received") + 9);
            splitted_path = path.split("/");
            LOGGER.info("splitted path {}", splitted_path);
            if (path.length() == 0 || splitted_path.length == 0) {
                LOGGER.warn("Wrong format for URI rest/negotiation/received/{userid}/{negid}/{field}/{status}: no {userid} specified. Requested URI: %s.", req.getRequestURI());

                m = new MexFromApp("Wrong format for URI  /rest/negotiation/received/{userid}/{negid}/{field}/{status}: no {userid} specified.", "E4A8",
                        String.format("Requested URI: %s.", req.getRequestURI()));
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                m.toJSON(res.getOutputStream());
            } else if (splitted_path.length == 1) {
                LOGGER.warn("Wrong format for URI rest/negotiation/received/{userid}/{negid}/{field}/{status}: no {negid} specified. Requested URI: %s.", req.getRequestURI());

                m = new MexFromApp("Wrong format for URI  rest/negotiation/received/{userid}/{negid}/{field}/{status}: no {negid} specified.", "E4A8",
                        String.format("Requested URI: %s.", req.getRequestURI()));
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                m.toJSON(res.getOutputStream());
            }else if (splitted_path.length == 2) {
                LOGGER.warn("Wrong format for URI rest/negotiation/received/{userid}/{negid}/{field}/{status}: no {field} specified. Requested URI: %s.", req.getRequestURI());

                m = new MexFromApp("Wrong format for URI  rest/negotiation/received/{userid}/{negid}/{field}/{status}: no {field} specified.", "E4A8",
                        String.format("Requested URI: %s.", req.getRequestURI()));
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                m.toJSON(res.getOutputStream());
            } else if(splitted_path.length == 3){
                LOGGER.warn("Wrong format for URI rest/negotiation/received/{userid}/{negid}/{field}/{status}: no {status} specified. Requested URI: %s.", req.getRequestURI());

                m = new MexFromApp("Wrong format for URI  rest/negotiation/received/{userid}/{negid}/{field}/{status}: no {status} specified.", "E4A8",
                        String.format("Requested URI: %s.", req.getRequestURI()));
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                m.toJSON(res.getOutputStream());
            } else if(splitted_path.length == 4){
                LOGGER.info("path length=6, method {}", method);

                switch (method) {
                    case "PUT":
                        String field = path.split("/")[2];
                        //negotiation/received/{user_id}/{neg_id}/{field}/{status}
                         if(field.equals("setDelivery")) {
                            // the request URI is: rest/negotiation/received/{user_id}/{neg_id}/comicDelivery/{status}
                            new SetComicDeliveryRR(req, res, getConnection()).serve();
                        } else if (field.equals("finalStatus")) {
                            // the request URI is: /negotiation/received/{user_id}/{neg_id}/exchangeCompleted/{status}
                            new SetExchangeCompletedRR(req, res, getConnection()).serve();
                        } else  {
                            LOGGER.warn("Wrong format for URI /rest/negotiation/received/{userid}/{negid}/{field}/{status}: wrong field specified. Requested URI: %s.", req.getRequestURI());

                            m = new MexFromApp("Wrong format for URI  /rest/negotiation/received/{userid}/{negid}/{field}/{status}: wrong field specified.", "E4A8",
                                    String.format("Requested URI: %s.", req.getRequestURI()));
                            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                            m.toJSON(res.getOutputStream());
                        }
                        break;
                    default:
                        LOGGER.warn("Unsupported operation for URI /negotiation/received/{user_id}/{neg_id}/{field}/{status}: %s.", method);

                        m = new MexFromApp("Unsupported operation for URI /negotiation/received/{user_id}/{neg_id}/{field}/{status}.", "E4A5",
                                String.format("Requested operation %s.", method));
                        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                        m.toJSON(res.getOutputStream());
                        break;
                }
            }

        } else if(path.contains("review")) {
            //URL FOR THE REVIEWS
            //AS LENDER --> rest/negotiation/review/{user_id}/{neg_id}/asLender/{borrower_score}
            //AS BORROWER --> rest/negotiation/review/{user_id}/{neg_id}/asBorrower/{lender_score}/{comic_score}


            LOGGER.info("contains REVIEW");
            path = path.substring(path.lastIndexOf("review") + 7);
            splitted_path = path.split("/");
            LOGGER.info("splitted path {}", splitted_path);

            if (path.length() == 0 || splitted_path.length == 0) {
                LOGGER.warn("Wrong format for URI rest/negotiation/review/{user_id}/{neg_id}/{field}/etc...: no {userid} specified. Requested URI: %s.", req.getRequestURI());

                m = new MexFromApp("Wrong format for URI  rest/negotiation/review/{user_id}/{neg_id}/{field}/etc...: no {userid} specified.", "E4A8",
                        String.format("Requested URI: %s.", req.getRequestURI()));
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                m.toJSON(res.getOutputStream());
            } else if (splitted_path.length == 1) {
                LOGGER.warn("rest/negotiation/review/{user_id}/{neg_id}/{field}/etc...: no {negid} specified. Requested URI: %s.", req.getRequestURI());

                m = new MexFromApp("Wrong format for URI  rest/negotiation/review/{user_id}/{neg_id}/{field}/etc...: no {negid} specified.", "E4A8",
                        String.format("Requested URI: %s.", req.getRequestURI()));
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                m.toJSON(res.getOutputStream());
            }else if (splitted_path.length == 2) {
                LOGGER.warn("rest/negotiation/review/{user_id}/{neg_id}/{field}/etc...: no {field} specified. Requested URI: %s.", req.getRequestURI());

                m = new MexFromApp("Wrong format for URI  rest/negotiation/review/{user_id}/{neg_id}/{field}/etc...: no {field} specified.", "E4A8",
                        String.format("Requested URI: %s.", req.getRequestURI()));
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                m.toJSON(res.getOutputStream());
            } else if(splitted_path.length == 3){
                LOGGER.warn("Wrong format for URI rest/negotiation/review/{user_id}/{neg_id}/{field}/{score}: no {score} specified. Requested URI: %s.", req.getRequestURI());

                m = new MexFromApp("Wrong format for URI  rest/negotiation/received/{userid}/{negid}/{field}/{score}: no {score} specified.", "E4A8",
                        String.format("Requested URI: %s.", req.getRequestURI()));
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                m.toJSON(res.getOutputStream());




            } else if(splitted_path.length == 4){
                //it can be only a put method
                //it could be a review as lender --> length == 4 is correct
                //or as borrower --> length == 4 is wrong

                String field = path.split("/")[2];
                LOGGER.info("path length=4, role {}", field);

                switch (method) {
                    case "PUT":
                        if(field.equals("asLender")) {
                            // the request URI is: rest/negotiation/review/{user_id}/{neg_id}/asLender/{borrower_score}
                            new ReviewAsLenderRR(req, res, getConnection()).serve();

                        } else  {
                            LOGGER.warn("Wrong format for URI rest/negotiation/review/{user_id}/{neg_id}/{field}/etc...: wrong field specified. Requested URI: %s.", req.getRequestURI());

                            m = new MexFromApp("Wrong format for URI  /rest/negotiation/review/{userid}/{neg_id}/{field}/{status}: wrong field specified.", "E4A8",
                                    String.format("Requested URI: %s.", req.getRequestURI()));
                            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                            m.toJSON(res.getOutputStream());
                        }
                        break;

                    default:
                        LOGGER.warn("Unsupported operation for URI rest/negotiation/review/{user_id}/{neg_id}/{field}/etc...: %s.", method);

                        m = new MexFromApp("Unsupported operation for URI /negotiation/review/{user_id}/{neg_id}/{field}/{status}.", "E4A5",
                                String.format("Requested operation %s.", method));
                        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                        m.toJSON(res.getOutputStream());
                        break;
                }
            } else if (splitted_path.length == 5 || splitted_path.length == 7) {

                String field = path.split("/")[2];
                LOGGER.info("path length=4, role {}", field);
                switch (method) {
                    case "PUT":
                        if(field.equals("asBorrower")) {
                            new ReviewAsBorrowerRR(req, res, getConnection()).serve();
                            break;
                        }
                        LOGGER.warn("Wrong format for URI rest/negotiation/review/{user_id}/{neg_id}/{field}/etc...: wrong url specified. Requested URI: %s.", req.getRequestURI());

                        m = new MexFromApp("Wrong format for URI  /rest/negotiation/review/{userid}/{neg_id}/{field}/{status}: wrong url specified.", "E4A8",
                                String.format("Requested URI: %s.", req.getRequestURI()));
                        res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        m.toJSON(res.getOutputStream());
                        break;

                    default:
                        LOGGER.warn("Unsupported operation for URI rest/negotiation/review/{user_id}/{neg_id}/{field}/etc...: %s.", method);

                        m = new MexFromApp("Unsupported operation for URI /negotiation/review/{user_id}/{neg_id}/{field}/{status}.", "E4A5",
                                String.format("Requested operation %s.", method));
                        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                        m.toJSON(res.getOutputStream());
                        break;
                }
            } else {
                LOGGER.warn("Wrong format for URI rest/negotiation/review/{user_id}/{neg_id}/{field}/etc...: wrong url specified. Requested URI: %s.", req.getRequestURI());

                m = new MexFromApp("Wrong format for URI  /rest/negotiation/review/{userid}/{neg_id}/{field}/{status}: wrong url specified.", "E4A8",
                        String.format("Requested URI: %s.", req.getRequestURI()));
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                m.toJSON(res.getOutputStream());
            }
        }
        return true;
    }


    /**
     * Checks whether the request if for an {@link User} resource and, in case, processes it.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @return {@code true} if the request was for an {@code User}; {@code false} otherwise.
     * @throws Exception if any error occurs.
     */
    private boolean processUser(final HttpServletRequest req, final HttpServletResponse res) throws Exception {

        final String method = req.getMethod();

        String path = req.getRequestURI();
        MexFromApp m = null;

        // the requested resource was not a student
        if (path.lastIndexOf("rest/user") <= 0) {
            return false;
        }

        // strip everything until after the /user
        path = path.substring(path.lastIndexOf("rest/user") + 9);
        LOGGER.info("path: {}",path);
        // I can have multiple paths. Split on "/"
        String[] splitted_path = path.split("/");


        // the request URI is: /user
        // Create a new user
        if (path.length() == 0) {
            LOGGER.info("case /user");
            //Check if method is post
            switch (method) {
                case "POST":
                    new CreateUserRR(req, res, getConnection()).serve();
                    break;
                default:
                    LOGGER.warn("Unsupported operation for URI /user: %s.", method);

                    m = new MexFromApp("Unsupported operation for URI /user.", "E4A5",
                            String.format("Requested operation %s.", method));
                    res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    m.toJSON(res.getOutputStream());

            }



        } else if (path.contains("profile")) {
            // the request URI is: /user/profile/{id}
            path = path.substring(path.lastIndexOf("profile") + 7);
            if (path.length() == 0 || path.equals("/")) {
                LOGGER.warn("Wrong format for URI /user/profile/{id}: no {id} specified. Requested URI: %s.", req.getRequestURI());

                m = new MexFromApp("Wrong format for URI /user/profile/{id}: no {id} specified.", "E4A8",
                        String.format("Requested URI: %s.", req.getRequestURI()));
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                m.toJSON(res.getOutputStream());
            } else {

                switch (method) {
                    case "GET":
                        new DisplayUserProfileRR(req, res, getConnection()).serve();

                        break;
                    default:
                        LOGGER.warn("Unsupported operation for URI /user/profile/{id}: %s.", method);

                        m = new MexFromApp("Unsupported operation for URI /user/profile/{id}.", "E4A5",
                                String.format("Requested operation %s.", method));
                        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                        m.toJSON(res.getOutputStream());
                        break;
                }
            }


        }

        return true;
    }


}
