package it.unipd.dei.webapp.resources;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Blob;
import java.util.Objects;

/**
 * Represents a user with various attributes such as name, surname, username, etc.
 */
public class User extends AbstractResource{
    // Fields representing various attributes of the user

    /**
     * The unique identifier of the user.
     */
    private final int id;

    /**
     * The first name of the user.
     */
    private final String name;

    /**
     * The last name of the user.
     */
    private final String surname;

    /**
     * The username of the user.
     */
    private final String username;

    /**
     * The password of the user.
     */
    private final String password;


    /**
     * The city of the user.
     */
    private final String city;

    /**
     * The CAP (Postal Code) of the user's city.
     */
    private final String CAP;


    /**
     * The province of the user.
     */
    private final String province;

    /**
     * The mail of the user.
     */
    private final String mail;

    /**
     * The phone number of the user.
     */
    private final String phone;

    /**
     * The photo of the user.
     */
    private final byte[] photo;
    /**
     * The MIME media type of photo of the user
     */
    private final String photoMediaType;

    /**
     * The counter for the number of coins of the user.
     */
    private final int coinsCounter;

    /**
     * The counter for the number of penalties of the user.
     */
    private final int penaltyCounter;

    /**
     * Constructs a new User object with the specified attributes.
     *
     * @param id                The unique identifier of the user.
     * @param name              The first name of the user.
     * @param surname           The last name of the user.
     * @param username          The username of the user.
     * @param password          The password of the user.
     * @param province          The province of the user.
     * @param city              The city of the user.
     * @param cap               The CAP (Postal Code) of the user's city.
     * @param mail              The mail of the user
     * @param phone             The phone number of the user.
     * @param photo             The photo of the user.
     * @param photoMediaType    The photo of the user.
     * @param coinsCounter      The counter for the number of coins of the user.
     * @param penaltyCounter    The counter for the number of penalties of the user.
     */
    public User(int id, String name, String surname, String username, String password,
                String province, String city, String cap, String mail, String phone, byte[] photo, String photoMediaType,
                int coinsCounter, int penaltyCounter) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.username = username;
        this.password = password;
        this.province = province;
        this.city = city;
        this.CAP = cap;
        this.mail = mail;
        this.phone = phone;
        this.photo = photo;
        this.photoMediaType = photoMediaType;
        this.coinsCounter = coinsCounter;
        this.penaltyCounter = penaltyCounter;
    }

    public User(){
        this(-1, null, null, null, null, null, null, null, null, null, null, null, Integer.MIN_VALUE,Integer.MIN_VALUE);
    }
    /**
     * Constructs a new User object with the specified attributes.
     *
     * @param id                The unique identifier of the user.
     */
    public User(int id) {

        this(id, null, null, null, null, null, null, null, null, null, null, null, Integer.MIN_VALUE,Integer.MIN_VALUE);
    }
    /**
     * Constructs a new User object with the specified attributes
     * @param username          The username of the user.
     */
    public User(String username) {

        this(Integer.MIN_VALUE, null, null, username, null, null, null, null, null, null, null, null, Integer.MIN_VALUE,Integer.MIN_VALUE);
    }
    /**
     * Constructs a new User object with the specified attributes
     * @param username          The username of the user.
     * @param password          The password of the user.
     */
    public User(String username, String password) {

        this(Integer.MIN_VALUE, null, null, username, password, null, null, null, null, null, null, null, Integer.MIN_VALUE,Integer.MIN_VALUE);
    }
    /**
     * Constructs a new User object with the specified attributes
     * @param id                The id of the user
     * @param username          The username of the user.
     */
    public User(int id, String username) {

        this(id, null, null, username,null, null, null, null, null, null, null, null, Integer.MIN_VALUE,Integer.MIN_VALUE);
    }

    /**
     * Constructs a new User object with the specified attributes.
     * @param username          The username of the user.
     * @param province          The province of the user.
     * @param city              The city of the user.
     */
    public User(String username, String province, String city) {

        this(Integer.MIN_VALUE, null, null, username, null, province, city, null, null, null, null, null, Integer.MIN_VALUE,Integer.MIN_VALUE);
    }
    /**
     * Retrieves the ID of the user.
     *
     * @return The ID of the user.
     */
    public final int getId() {
        return this.id;
    }

    /**
     * Retrieves the first name of the user.
     *
     * @return The first name of the user.
     */
    public final String getName() {
        return this.name;
    }

    /**
     * Retrieves the last name of the user.
     *
     * @return The last name of the user.
     */
    public final String getSurname() {
        return this.surname;
    }

    /**
     * Retrieves the username of the user.
     *
     * @return The username of the user.
     */
    public final String getUsername() {
        return this.username;
    }

    /**
     * Retrieves the password of the user.
     *
     * @return The password of the user.
     */
    public final String getPassword() {
        return this.password;
    }

    /**
     * Retrieves the province of the user.
     *
     * @return The province of the user.
     */
    public final String getProvince() {
        return this.province;
    }

    /**
     * Retrieves the city of the user.
     *
     * @return The city of the user.
     */
    public final String getCity() {
        return this.city;
    }

    /**
     * Retrieves the CAP (Postal Code) of the user's city.
     *
     * @return The CAP (Postal Code) of the user's city.
     */
    public String getCAP() {
        return this.CAP;
    }

    /**
     * Retrieves the phone number of the user.
     *
     * @return The phone number of the user.
     */
    public final String getMail() {
        return this.mail;
    }

    /**
     * Retrieves the phone number of the user.
     *
     * @return The phone number of the user.
     */
    public final String getPhone() {
        return this.phone;
    }

    /**
     * Retrieves the photo of the user.
     *
     * @return The photo of the user.
     */
    public final byte[] getPhoto() {
        return this.photo;
    }

    /** Retrieves the photo media type
    *
    * @return The photo media type
     */
    public final String getPhotoMediaType() {
        return this.photoMediaType;
    }
    /**
     * Retrieves the counter for the number of coins of the user.
     *
     * @return The counter for the number of coins of the user.
     */
    public final int getCoinsCounter() {
        return this.coinsCounter;
    }

    /**
     * Retrieves the counter for the number of penalties of the user.
     *
     * @return The counter for the number of penalties of the user.
     */
    public final int getPenaltyCounter() {
        return this.penaltyCounter;
    }

    public final boolean hasPhoto() {
        return photo != null && photo.length > 0 && photoMediaType != null && !photoMediaType.isBlank();
    }

    public final int getPhotoSize() {
        return photo != null ? photo.length : Integer.MIN_VALUE;
    }

    @Override
    protected void writeJSON(final OutputStream out) throws IOException {

        final JsonGenerator jg = JSON_FACTORY.createGenerator(out);

        jg.writeStartObject();

        jg.writeFieldName(String.valueOf(id));

        jg.writeStartObject();

        jg.writeStringField("name", name);
        jg.writeStringField("surname", surname);
        jg.writeStringField("username", username);
        jg.writeStringField("password", password);
        jg.writeStringField("province", province);
        jg.writeStringField("city", city);
        jg.writeStringField("cap", CAP);
        jg.writeStringField("mail", mail);
        /*      PHONE?      */
        if (!Objects.equals(phone, "")){
            jg.writeStringField("phone", phone);
        }
        /*      PHOTO?      */
        /*
        if (!Objects.equals(photo, "")){
            jg.writeStringField("photo", photo);
        }

         */


        jg.writeEndObject();

        jg.writeEndObject();

        jg.flush();
    }

    public static User fromJSON(final InputStream in) throws IOException  {
        // the fields read from JSON
        String username = null;
        String name=null;
        String surname=null;
        String password=null;
        String province=null;
        String city = null;
        String cap=null;
        String mail=null;
        String phone=null;

        try {
            final JsonParser jp = JSON_FACTORY.createParser(in);

            // while we are not on the start of an element or the element is not
            // a token element, advance to the next element (if any)
            while (jp.getCurrentToken() != JsonToken.FIELD_NAME || !"user".equals(jp.getCurrentName())) {

                // there are no more events
                if (jp.nextToken() == null) {
                    LOGGER.error("No user object found in the stream.");
                    throw new EOFException("Unable to parse JSON: no user object found.");
                }
            }

            while (jp.nextToken() != JsonToken.END_OBJECT) {

                if (jp.getCurrentToken() == JsonToken.FIELD_NAME) {

                    switch (jp.getCurrentName()) {
                        case "name":
                            jp.nextToken();
                            name = jp.getText();
                            break;
                        case "username":
                            jp.nextToken();
                            username = jp.getText();
                            break;
                        case "surname":
                            jp.nextToken();
                            surname = jp.getText();
                            break;
                        case "province":
                            jp.nextToken();
                            province = jp.getText();
                            break;
                        case "city":
                            jp.nextToken();
                            city = jp.getText();
                            break;
                        case "cap":
                            jp.nextToken();
                            cap = jp.getText();
                            break;
                        case "mail":
                            jp.nextToken();
                            mail = jp.getText();
                            break;
                        case "phone":
                            jp.nextToken();
                            phone = jp.getText();
                            break;
                        case "password":
                            jp.nextToken();
                            password = jp.getText();
                            break;

                    }
                }
            }
        } catch(IOException e) {
            LOGGER.error("Unable to parse an User object from JSON.", e);
            throw e;
        }

        return new User(Integer.MIN_VALUE,name, surname, username, password, province, city, cap, mail, phone, null, null, Integer.MIN_VALUE, Integer.MIN_VALUE);
    }

}

