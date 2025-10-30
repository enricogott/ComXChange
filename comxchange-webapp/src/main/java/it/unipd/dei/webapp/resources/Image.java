package it.unipd.dei.webapp.resources;

/**
 * Represents the data about  Image.
 */
public class Image  {

    /**
     * The photo of the comic
     */
    private  byte[] photo;
    private  int id;

    /**
     * The MIME media type of photo of the group
     */
    private  String photoMediaType;

    // this is used to return a student after login

    public Image(int id,byte[] photo, String photoMediaType) {

        this.photo = photo;
        this.id = id;
        this.photoMediaType = photoMediaType;
    }
    public final byte[] getPhoto() {
        return photo;
    }

    public final int getId() {
        return id;
    }


    /**
     * Returns the MIME media type of photo of the employee.
     *
     * @return the MIME media type of photo of the employee.
     */
    public final String getPhotoMediaType() {
        return photoMediaType;
    }




}
