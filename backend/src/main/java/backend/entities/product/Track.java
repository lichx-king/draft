package backend.entities.product;

/** Track of a CD (table Track). */
public class Track {

    private int id;
    private int trackNo;
    private String title;
    private int lengthSeconds;

    public Track() {
    }

    public Track(String title, int lengthSeconds) {
        this.title = title;
        this.lengthSeconds = lengthSeconds;
    }

    /** Returns the length as mm:ss. */
    public String getFormattedLength() {
        return String.format("%02d:%02d", lengthSeconds / 60, lengthSeconds % 60);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTrackNo() { return trackNo; }
    public void setTrackNo(int trackNo) { this.trackNo = trackNo; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getLengthSeconds() { return lengthSeconds; }
    public void setLengthSeconds(int lengthSeconds) { this.lengthSeconds = lengthSeconds; }
}
