package it.unipd.dei.webapp.resources;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Timestamp;

/**
 * Represents the data about a Negotiation.
 *
 * @author comXchange Group
 * @version 1.0
 * @since 1.0
 */
public class Negotiation extends AbstractResource {
// Fields representing various aspects of the negotiation process

    /**
     * The unique identifier of the negotiation.
     */
    private final Integer id;

    /**
     * The borrower involved in the negotiation.
     */
    private final User borrower;

    /**
     * The lender involved in the negotiation.
     */
    private final User lender;

    /**
     * Indicates the approval status of the negotiation.
     */
    private final Boolean approvalStatus;

    /**
     * The time when the negotiation was sent.
     */
    private final Timestamp sendingTime;

    /**
     * Indicates whether comic delivery is involved in the negotiation.
     */
    private final Boolean comicDelivery;

    /**
     * Indicates whether delivery acknowledgment is received for the comic.
     */
    private final Boolean deliveryAck;

    /**
     * Indicates whether the exchange of comics is completed.
     */
    private final Boolean exchangeCompleted;

    /**
     * The review of the exchanged comic.
     */
    private final Integer comicReview;
    /**
     * The review given by the borrower for the comic exchange.
     */
    private final Integer boReview;

    /**
     * The review given by the lender for the comic exchange.
     */
    private final Integer leReview;

    /**
     * Indicates whether there is a penalty for the borrower in the negotiation.
     */
    private final boolean borrowerPenalty;

    /**
     * Indicates whether there is a penalty for the lender in the negotiation.
     */
    private final boolean lenderPenalty;

    /**
     * The comic involved in the negotiation.
     */
    private final Comic comic;

    /**
     * Constructs a new Negotiation object with the specified attributes.
     *
     * @param id                The unique identifier of the negotiation.
     * @param borrower          The ID of the borrower involved in the negotiation.
     * @param lender            The ID of the lender involved in the negotiation.
     * @param approvalStatus    Indicates the approval status of the negotiation.
     * @param sendingTime       The time when the negotiation was sent.
     * @param comicDelivery     Indicates whether comic delivery is involved in the negotiation.
     * @param deliveryAck       Indicates whether delivery acknowledgment is received for the comic.
     * @param exchangeCompleted Indicates whether the exchange of comics is completed.
     * @param comicReview       The review of the exchanged comic
     * @param boReview          The review given by the borrower for the comic exchange.
     * @param leReview          The review given by the lender for the comic exchange.
     * @param borrowerPenalty   Indicates whether there is a penalty for the borrower in the negotiation.
     * @param lenderPenalty     Indicates whether there is a penalty for the lender in the negotiation.
     * @param comic             The ID of the comic involved in the negotiation.
     */
    public Negotiation(int id, User borrower, User lender, Boolean approvalStatus, Timestamp sendingTime,
                       Boolean comicDelivery, Boolean deliveryAck, Boolean exchangeCompleted, Integer comicReview,
                       Integer boReview, Integer leReview, boolean borrowerPenalty, boolean lenderPenalty,
                       Comic comic) {
        this.id = id;
        this.borrower = borrower;
        this.lender = lender;
        this.approvalStatus = approvalStatus;
        this.sendingTime = sendingTime;
        this.comicDelivery = comicDelivery;
        this.deliveryAck = deliveryAck;
        this.exchangeCompleted = exchangeCompleted;
        this.comicReview = comicReview;
        this.boReview = boReview;
        this.leReview = leReview;
        this.borrowerPenalty = borrowerPenalty;
        this.lenderPenalty = lenderPenalty;
        this.comic = comic;
    }

    /**
     * Retrieves the approval status of the negotiation.
     *
     * @return True if the negotiation is approved, false otherwise.
     */
    public Boolean getApprovalStatus() {
        return this.approvalStatus;
    }

    /**
     * Retrieves whether there's a penalty for the borrower in the negotiation.
     *
     * @return True if there's a penalty for the borrower, false otherwise.
     */
    public boolean isBorrowerPenalty() {
        return this.borrowerPenalty;
    }

    /**
     * Retrieves whether comic delivery is involved in the negotiation.
     *
     * @return True if comic delivery is involved, false otherwise.
     */
    public Boolean getComicDelivery() {
        return this.comicDelivery;
    }

    /**
     * Retrieves whether delivery acknowledgment is received for the comic.
     *
     * @return True if delivery acknowledgment is received, false otherwise.
     */
    public Boolean getDeliveryAck() {
        return this.deliveryAck;
    }

    /**
     * Retrieves whether the exchange of comics is completed.
     *
     * @return True if the exchange is completed, false otherwise.
     */
    public Boolean getExchangeCompleted() {
        return this.exchangeCompleted;
    }

    /**
     * Retrieves whether there's a penalty for the lender in the negotiation.
     *
     * @return True if there's a penalty for the lender, false otherwise.
     */
    public boolean isLenderPenalty() {
        return this.lenderPenalty;
    }

    /**
     * Retrieves the review of the exchanged comic
     *
     * @return The review of the comic.
     */
    public Integer getComicReview() {
        return this.comicReview;
    }

    /**
     * Retrieves the review given by the borrower for the comic exchange.
     *
     * @return The review given by the borrower.
     */
    public Integer getBoReview() {
        return this.boReview;
    }

    /**
     * Retrieves the borrower involved in the negotiation.
     *
     * @return The borrower.
     */
    public User getBorrower() {
        return this.borrower;
    }

    /**
     * Retrieves the comic involved in the negotiation.
     *
     * @return The comic.
     */
    public Comic getComic() {
        return this.comic;
    }

    /**
     * Retrieves the unique identifier of the negotiation.
     *
     * @return The ID of the negotiation.
     */
    public int getId() {
        return this.id;
    }

    /**
     * Retrieves the lender involved in the negotiation.
     *
     * @return The lender.
     */
    public User getLender() {
        return this.lender;
    }

    /**
     * Retrieves the review given by the lender for the comic exchange.
     *
     * @return The review given by the lender.
     */
    public Integer getLeReview() {
        return this.leReview;
    }

    /**
     * Retrieves the time when the negotiation was sent.
     *
     * @return The sending time of the negotiation.
     */
    public Timestamp getSendingTime() {
        return this.sendingTime;
    }

    @Override
    protected void writeJSON(final OutputStream out) throws IOException {

        final JsonGenerator jg = JSON_FACTORY.createGenerator(out);

        jg.writeStartObject();

        jg.writeFieldName(String.valueOf(id));

        jg.writeStartObject();

        if(sendingTime!=null){
            jg.writeStringField("sendingTime", String.valueOf(sendingTime));
        }
        if(id!=null)
            jg.writeNumberField("id", id);
        if(comic!=null)
            jg.writeNumberField("comic", comic.getId());
        if(borrower!=null)
            jg.writeNumberField("borrower", borrower.getId());
        if(lender!=null)
            jg.writeNumberField("lender", lender.getId());
        if(approvalStatus!=null)
            jg.writeBooleanField("approvalStatus", approvalStatus);
        if(comicDelivery!=null)
            jg.writeBooleanField("comicDelivery", comicDelivery);
        if(deliveryAck!=null)
            jg.writeBooleanField("deliveryAck", deliveryAck);
        if(exchangeCompleted!=null)
            jg.writeBooleanField("exchangeCompleted", exchangeCompleted);


        jg.writeEndObject();

        jg.writeEndObject();

        jg.flush();
    }

    /**
     * Creates a {@code User} from its JSON representation.
     *
     * @param in the input stream containing the JSON document.
     * @return the {@code User} created from the JSON representation.
     * @throws IOException if something goes wrong while parsing.
     */
    public static Negotiation fromJSON(final InputStream in) throws IOException {
        // the fields read from JSON
        Timestamp sendingTime = null;
        Integer comic = null;
        Integer lender = null;
        Integer borrower = null;
        Boolean approvalStatus = null;
        Boolean comicDelivery = null;
        Boolean deliveryAck = null;
        Boolean exchangeCompleted = null;

        try {
            final JsonParser jp = JSON_FACTORY.createParser(in);

            while (jp.getCurrentToken() != JsonToken.FIELD_NAME || !"negotiation".equals(jp.getCurrentName())) {

                // there are no more events
                if (jp.nextToken() == null) {
                    LOGGER.error("No negotiation object found in the stream.");
                    throw new EOFException("Unable to parse JSON: no negotiation object found.");
                }
            }

            while (jp.nextToken() != JsonToken.END_OBJECT) {

                if (jp.getCurrentToken() == JsonToken.FIELD_NAME) {

                    switch (jp.getCurrentName()) {
                        /*case "sendingTime":
                            jp.nextToken();
                            sendingTime = jp.getText();
                            break;*/
                        case "comic":
                            jp.nextToken();
                            comic = Integer.parseInt(jp.getText());
                            break;
                        case "lender":
                            jp.nextToken();
                            lender = Integer.parseInt(jp.getText());
                            break;
                        case "borrower":
                            jp.nextToken();
                            borrower = Integer.parseInt(jp.getText());
                            break;
                        case "approvalStatus":
                            jp.nextToken();
                            approvalStatus = Boolean.parseBoolean(jp.getText());
                            break;
                        case "comicDelivery":
                            jp.nextToken();
                            comicDelivery = Boolean.parseBoolean(jp.getText());
                            break;
                        case "deliveryAck":
                            jp.nextToken();
                            deliveryAck = Boolean.parseBoolean(jp.getText());
                            break;
                        case "exchangeCompleted":
                            jp.nextToken();
                            exchangeCompleted = Boolean.parseBoolean(jp.getText());
                            break;
                        default:
                            break;

                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Unable to parse an User object from JSON.", e);
            throw e;
        }
        User borr = new User(borrower);
        User lend = new User(lender);
        Comic com = new Comic(comic);
        return new Negotiation(Integer.MIN_VALUE, borr, lend, approvalStatus, sendingTime, comicDelivery, deliveryAck, exchangeCompleted, null, null, null, false, false, com);
    }
}
