package it.unipd.dei.webapp.resources;

/**
 * Represents the data about a Comic.
 *
 * @author comXchange Group
 * @version 1.0
 * @since 1.0
 */

import java.util.ArrayList;

/**
 * Represents the data about a Comic.
 */
public class Comic  {
    /**
     * The unique identifier of the comic
     */
    private final int id;
    /**
     * The International Standard Book Number (ISBN) of the comic
     */
    private final String isbn;
    /**
     * The title of the comic
     */
    private final String title;
    /**
     * The publishing house of the comic
     */
    private final String publishingHouse;
    /**
     * The year when the comic was published
     */
    private final int year;
    /**
     * The collection the comic belongs to
     */
    private final String collection;
    /**
     * The number of the comic (it identifies the volume in a book series)
     */
    private final int comic_number;
    /**
     * The average score of the comic
     */
    private final Double score;
    /**
     * indicates whether the comic is visible or not
     */
    private final boolean visible;
    /**
     * The wear's state of the comic
     */
    private final String wearState; /*Qui va bene enum o serve string?*/
    /**
     * The category of the comic (comic, manga, graphic novel, other)
     */
    private final String category;
    /**
     * indicates whether the comic is on loan or not
     */
    private final boolean onLoan;
    /**
     * The photo of the comic
     */
    private final ArrayList<Image> album;

    /**
     * The owner of the comic
     */
    private final User user;
    /**
     * Constructs a new Comic object with the specified attributes.
     *
     * @param id              the unique identifier of the comic
     * @param isbn            the International Standard Book Number (ISBN) of the comic
     * @param title           the title of the comic
     * @param publishingHouse the publishing house of the comic
     * @param year            the year when the comic was published
     * @param collection      the collection of the comic
     * @param number          the number of the comic
     * @param score           the average score of the comic
     * @param visible         indicates whether the comic is visible or not
     * @param wearState       the wear state of the comic
     * @param category        the category of the comic (comic, manga, graphic novel, other)
     * @param onLoan          indicates whether the comic is on loan or not
     * @param album           the photos of the comic
     * @param user            the owner of the comic
     */
    public Comic(int id, String isbn, String title, String publishingHouse, int year, String collection, int number, Double score, boolean visible, String wearState, String category, boolean onLoan, ArrayList<Image> album, User user) {
        this.id = id;
        this.isbn=isbn;
        this.title = title;
        this.publishingHouse = publishingHouse;
        this.year = year;
        this.collection = collection;
        this.comic_number = number;
        this.score = score;
        this.visible = visible;
        this.wearState = wearState;
        this.category = category;
        this.onLoan = onLoan;
        this.album = album;
        this.user = user;
    }
    /**
     * Constructs a new Comic object with the specified attributes.
     *
     * @param id the unique identifier of the comic
     * @param title the title of the comic
     * @param visible indicates whether the comic is visible or not
     * @param onLoan indicates whether the comic is on loan or not
     */
    public Comic(int id, String title, boolean visible, boolean onLoan) {
        this(id,null,title,null,Integer.MIN_VALUE,null,Integer.MIN_VALUE,Double.MIN_VALUE,visible,null,null,onLoan,null, null);
    }

    /**
     * Constructs a new Comic object with the specified attributes.
     *
     * @param id the unique identifier of the comic
     */
    public Comic(int id) {
        this(id,null,null,null,Integer.MIN_VALUE,null,Integer.MIN_VALUE,Double.MIN_VALUE,true,null,null,false,null, null);
    }

    /**
     * Constructs a new Comic object with the specified attributes.
     * @param title the title of the comic
     * @param album the photo of the comic
     * @param user the owner of the comic
     */
    public Comic(String title, User user, ArrayList<Image> album) {
        this(Integer.MIN_VALUE,null,title,null,Integer.MIN_VALUE,null,Integer.MIN_VALUE,Double.MIN_VALUE,true,null,null,false,album,user);
    }

    /**
     * Constructs a new Comic object with the specified attributes.
     * @param title the title of the comic
     * @param category the category of the comic (comic, manga, graphic novel, other)
     * @param album the photo of the comic
     * @param user the owner of the comic
     */
    public Comic(String title, String category, User user, ArrayList<Image> album) {
        this(Integer.MIN_VALUE,null,title,null,Integer.MIN_VALUE,null,Integer.MIN_VALUE,Double.MIN_VALUE,true,null,category,false,album,user);
    }

    /**
     * Constructs a new Comic object with the specified attributes.
     * @param id the id of the comic
     * @param title the title of the comic
     * @param collection the collection of the comic
     * @param category the category of the comic (comic, manga, graphic novel, other)
     * @param wear_state the wear's state of the comic
     * @param album the photo of the comic
     * @param user the owner of the comic
     */
    public Comic(int id,String title,String collection, String category, String wear_state,User user, ArrayList<Image> album) {
        this(id,null,title,null,Integer.MIN_VALUE,collection,Integer.MIN_VALUE,Double.MIN_VALUE,true,wear_state,category,false,album,user);
    }
    /**
     * Retrieves the ID of the comic.
     * @return The ID of the comic.
     */
    public int getId(){return this.id;}

    /**
     * Retrieves the ISBN of the comic.
     *
     * @return The ISBN of the comic.
     */
    public String getIsbn(){return this.isbn;}

    /**
     * Retrieves the title of the comic.
     * @return The title of the comic.
     */
    public String getTitle(){return this.title;}

    /**
     * Retrieves the publishing house of the comic.
     * @return The publishing house of the comic.
     */
    public String getPublishingHouse(){return this.publishingHouse;}

    /**
     * Retrieves the year of publication of the comic.
     * @return The year of publication of the comic.
     */
    public int getYear(){return this.year;}

    /**
     * Retrieves the collection of the comic.
     * @return The collection of the comic.
     */
    public String getCollection(){return this.collection;}
    /**
     * Retrieves the number of the comic.
     * @return The number of the comic.
     */
    public int getComic_number(){return this.comic_number;}

    /**
     * Retrieves the score of the comic.
     * @return The score of the comic.
     */
    public Double getScore(){return this.score;}

    /**
     * Checks if the comic is visible.
     * @return True if the comic is visible, false otherwise.
     */
    public boolean isVisible(){return this.visible;}

    /**
     * Retrieves the wear's state of the comic.
     * @return The wear's state of the comic.
     */
    public String getWearState(){return this.wearState;}

    /**
     * Retrieves the category of the comic.
     * @return The category of the comic.
     */
    public String getCategory(){return this.category;}

    /**
     * Checks if the comic is currently on loan.
     * @return True if the comic is on loan, false otherwise.
     */
    public boolean isOnLoan(){return this.onLoan;}

    /**
     * Retrieves the photos of the user
     * @return The photos of the user
     */
    public ArrayList<Image> getAlbum(){return this.album;}
    /**
     * Retrieves the user associated to the comic.
     * @return The user associated to the comic.
     */
    public User getUser(){return this.user;}
}
