package it.unipd.dei.webapp.resources;

import java.io.IOException;
import java.io.OutputStream;

/**
 * An interface for resources that can be serialized to JSON format.
 */
public interface Resource {

    /**
     * Serializes the resource to JSON format and writes it to the specified output stream.
     *
     * @param out The output stream to which the JSON representation of the resource will be written
     * @throws IOException If an I/O error occurs while writing to the output stream
     */


    void toJSON(OutputStream out) throws IOException;

}