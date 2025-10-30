
package it.unipd.dei.webapp.utils;

import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;

/**
 * Defines all the possible error codes for this application.
 */
public enum ErrorCode {

    /**
     * Authorization needed
     */
    UNAUTHORIZED_ACCESS("E4B3", HttpServletResponse.SC_UNAUTHORIZED, "Authorization needed."),

    /**
     * User not allowed
     */
    NOT_ALLOWED("E4B4", HttpServletResponse.SC_BAD_REQUEST, "Authorization needed."),


    /**
     * Unexpected error while processing a resource
     */
    UNEXPECTED_ERROR("E5A1", HttpServletResponse.SC_INTERNAL_SERVER_ERROR,"Unexpected error while processing a resource."),

    /**
     *  Unknown operation
     */
    UNKNOWN_OPERATION("E4A7", HttpServletResponse.SC_BAD_REQUEST,"Output media type not specified."),
    /**
     * One or more input fields are empty or missing.
     */
    EMPTY_INPUT_FIELDS("E4B1", HttpServletResponse.SC_BAD_REQUEST, "One or more input fields are empty or missing."),
    /**
     *  Unsupported input media type
     */
    UNSUPPORTED_INPUT_MEDIA_TYPE("E4A4", HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,"Unsupported input media type."),
    /**
     *  Wrong resource provided
     */
    WRONG_RESOURCE("E4B9", HttpServletResponse.SC_BAD_REQUEST,"Wrong resource provided."),
    /**
     *  Unsupported output media type
     */
    UNSUPPORTED_OUTPUT_MEDIA_TYPE("E4A2", HttpServletResponse.SC_NOT_ACCEPTABLE,"Unsupported output media type."),
    /**
     *  Method not allowed
     */
    METHOD_NOT_ALLOWED("E500", HttpServletResponse.SC_METHOD_NOT_ALLOWED, "The method is not allowed"),


    /**
     *  Output media type not specified
     */
    OUTPUT_MEDIA_TYPE_NOT_SPECIFIED("E4A1", HttpServletResponse.SC_BAD_REQUEST,"Output media type not specified."),


    /**
     *  Input media type not specified
     */
    INPUT_MEDIA_TYPE_NOT_SPECIFIED("E4A3", HttpServletResponse.SC_BAD_REQUEST,"Input media type not specified."),
    /**
     *  Wrong request format
     */
    WRONG_REQUEST_FORMAT("E4B8", HttpServletResponse.SC_BAD_REQUEST,"Cannot send this request"),

    /**
     *  Banned user
     */
    BANNED_USER("E4B0", HttpServletResponse.SC_FORBIDDEN,"Cannot access, too many penalties"),
    /**
     *  Banned user
     */
    NOT_ENOUGH_COINS("E4B7", HttpServletResponse.SC_FORBIDDEN,"Cannot access, not enough coins"),
    /**
     * Cannot retrieve resource
     */
    CANNOT_RETRIEVE_RESOURCE("E5A5", HttpServletResponse.SC_INTERNAL_SERVER_ERROR,"Cannot create resource."),
    /**
     *  Unknown resource requested
     */
    UNKNOWN_RESOURCE("E4A6", HttpServletResponse.SC_NOT_FOUND,"Unknown resource requested."),
    /**
     *  Unsupported operation
     */
    UNSUPPORTED_OPERATION("E4A5", HttpServletResponse.SC_METHOD_NOT_ALLOWED,"Unsupported operation."),
    /**
     *  Wrong URI format
     */
    WRONG_URI_FORMAT("E4A8", HttpServletResponse.SC_BAD_REQUEST,"Wrong URI format."),
    /**
     * One or more input fields are wrong.
     */
    WRONG_INPUT_FIELDS("E4B2", HttpServletResponse.SC_BAD_REQUEST, "One or more input fields are wrong."),
        /**
     * Resource already exists
     */
    EXISTING_RESOURCE("E5A2", HttpServletResponse.SC_CONFLICT,"Resource already exists."),
    /**
     * Resource not found
     */
    RESOURCE_NOT_FOUND("E5A3", HttpServletResponse.SC_NOT_FOUND,"Resource already exists.");










    /**
     * the error code.
     */
    private final String errorCode;

    /**
     * the http error related to the error code.
     */
    private final int httpCode;

    /**
     * the error message to be shown.
     */
    private final String errorMessage;

    /**
     * Construct an instance of ErrorCode.
     * @param errorCode the error code.
     * @param httpCode the http error related to the error code.
     * @param errorMessage the error message to be shown.
     */
    ErrorCode(String errorCode, int httpCode, String errorMessage) {
        this.errorCode = errorCode;
        this.httpCode = httpCode;
        this.errorMessage = errorMessage;
    }

    /**
     * Returns the HTTP error code.
     * @return Returns the HTTP error code.
     */
    public int getHTTPCode() {
        return httpCode;
    }

    /**
     * Returns the error message.
     * @return Returns the error message.
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Returns the error code.
     * @return Returns the error code.
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Fetches data in a JSON object
     * @return JSONObject
     */
    public JSONObject toJSON() {
        JSONObject data = new JSONObject();
        data.put("code", errorCode);
        data.put("message", errorMessage);
        JSONObject info = new JSONObject();
        info.put("error", data);
        return info;
    }


}
