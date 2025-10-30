package it.unipd.dei.webapp.rest;

import java.io.IOException;

/**
 * This interface represents a REST resource, which serves REST requests.
 * Implementing classes should define the logic to handle REST requests.
 */

public interface RestResource {

    /**
     * Serves a REST request.
     *
     * @throws IOException if any error occurs in the client/server communication.
     *                     This exception indicates problems during the communication
     *                     between the client and server.
     */
    void serve() throws IOException;

}