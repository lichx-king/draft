package backend.entities.product;

/** Disc of a DVD. The database stores HD_DVD as 'HD-DVD'. */
public enum DiscType {
    BLURAY, HD_DVD;

    public static DiscType fromDatabase(String value) {
        return valueOf(value.replace('-', '_'));
    }

    public String toDatabase() {
        return name().replace('_', '-');
    }
}
