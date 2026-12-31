package backend.entities.product;

import java.time.LocalDate;

/*
 * SOLID (Lab 12):
 *   - No significant SOLID issues identified.
 */

/*
 * Coupling:
 *   - No outgoing dependencies on other project classes.
 *   - Book, ProductFormDTO, BookTable: Data coupling via primitive/String/LocalDate accessors;
 *     Stamp coupling when passed as a whole BookAuthor object.
 * Cohesion: Communicational. All fields (id, name, dob) and accessors operate on the same
 *   BookAuthor entity data.
 */

/** Author of a book (table BookAuthor). */
public class BookAuthor {

    private int id;
    private String name;
    private LocalDate dob;

    public BookAuthor(String name) {
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }
}
