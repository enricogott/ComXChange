package it.unipd.dei.webapp.resources;


/**
 * Represents a saved relationship between a user and a comic.
 */
public class Saved {
    // Fields representing the relationship between a user and a comic

    /**
     * The ID of the user who saved the comic.
     */
    private final User user;

    /**
     * The ID of the saved comic.
     */
    private final Comic comic;

    /**
     * Constructs a new Saved object representing the relationship between a user and a comic.
     *
     * @param user    The user who saved the comic.
     * @param comic   The saved comic.
     */
    public Saved(User user, Comic comic) {
        this.user = user;
        this.comic = comic;
    }

    /**
     * Retrieves the user who saved the comic.
     *
     * @return The  user.
     */
    public User getUser() {
        return this.user;
    }

    /**
     * Retrieves the saved comic.
     *
     * @return The comic.
     */
    public Comic getComic() {
        return this.comic;
    }
}

