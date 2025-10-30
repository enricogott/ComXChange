package it.unipd.dei.webapp.resources;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Objects;

/**
 * Represents a message between a sender and a receiver.
 */
public class Message extends AbstractResource{
    // Fields representing various aspects of the message

    /**
     * The unique identifier of the message.
     */
    private final int id;


    /**
     * The content of the message.
     */
    private final String message;
    /**
     * The sending-time of the mex
     */
    private final Timestamp timestamp;
    /**
     * The sender of the message.
     */
    private final User sender;

    /**
     * The receiver of the message.
     */
    private final User receiver;

    /**
     * Constructs a new Message object with the specified attributes.
     *
     * @param id       The unique identifier of the message.
     * @param timestamp The sending time of the message
     * @param message  The content of the message.
     * @param sender   The sender of the message.
     * @param receiver The receiver of the message.
     */
    public Message(int id,  String message,Timestamp timestamp, User sender, User receiver) {
        this.id = id;
        this.timestamp = timestamp;
        this.message = message;
        this.sender = sender;
        this.receiver = receiver;
    }

    /**
     * Retrieves the ID of the message.
     *
     * @return The ID of the message.
     */
    public int getId() {
        return this.id;
    }

    /**
     * Retrieves the sending time of the message.
     *
     * @return The sending time of the message
     */
    public Timestamp getTimestamp() {
        return this.timestamp;
    }

    /**
     * Retrieves the content of the message.
     *
     * @return The content of the message.
     */
    public String getMessage() {
        return this.message;
    }

    /**
     * Retrieves the sender of the message.
     *
     * @return The sender of the message.
     */
    public User getSender() {
        return this.sender;
    }

    /**
     * Retrieves the receiver of the message.
     *
     * @return The receiver of the message.
     */
    public User getReceiver() {
        return this.receiver;
    }
    @Override
    protected void writeJSON(final OutputStream out) throws IOException {

        final JsonGenerator jg = JSON_FACTORY.createGenerator(out);

        jg.writeStartObject();

        jg.writeFieldName("message");

        jg.writeStartObject();

        jg.writeNumberField("receiver", receiver.getId());
        jg.writeNumberField("sender", sender.getId());
        jg.writeStringField("text", message);
        if(timestamp!=null) {
            jg.writeStringField("sendingTime", String.valueOf(timestamp));

        }

        jg.writeEndObject();

        jg.writeEndObject();

        jg.flush();

    }

    public static Message fromJSON(final InputStream in) throws IOException  {
        // the fields read from JSON
        Integer sender = null;
        Integer receiver=null;
        String text=null;
        Timestamp timestamp = null;

        try {
            final JsonParser jp = JSON_FACTORY.createParser(in);

            // while we are not on the start of an element or the element is not
            // a token element, advance to the next element (if any)
            while (jp.getCurrentToken() != JsonToken.FIELD_NAME || !"message".equals(jp.getCurrentName())) {

                // there are no more events
                if (jp.nextToken() == null) {
                    LOGGER.error("No messages object found in the stream.");
                    throw new EOFException("Unable to parse JSON: no message object found.");
                }
            }

            while (jp.nextToken() != JsonToken.END_OBJECT) {

                if (jp.getCurrentToken() == JsonToken.FIELD_NAME) {

                    switch (jp.getCurrentName()) {
                        case "receiver":
                            jp.nextToken();
                            receiver = Integer.parseInt(jp.getText());
                            break;
                        case "sender":
                            jp.nextToken();
                            sender = Integer.parseInt(jp.getText());
                            break;
                        case "text":
                            jp.nextToken();
                            text = jp.getText();
                            break;



                    }
                }
            }
        } catch(IOException e) {
            LOGGER.error("Unable to parse an User object from JSON.", e);
            throw e;
        }

        return new Message(Integer.MIN_VALUE, text, null, new User(sender), new User(receiver) );
    }
}

