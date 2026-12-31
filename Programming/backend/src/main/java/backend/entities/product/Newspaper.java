package backend.entities.product;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * SOLID (Lab 12):
 *   - LSP: Conforms. It can replace Product anywhere; it only adds newspaper data.
 */
/*
 * Coupling:
 *   - Product: Data coupling via inheritance. Extends Product and overrides getType().
 *   - ProductType: Data coupling. Returns ProductType.NEWSPAPER in getType().
 *   - Section: Content coupling risk (Stamp coupling). Holds a List<Section> and exposes the
 *     mutable list directly via getSections(), allowing external mutation without addSection().
 * Cohesion: Communicational. All fields (editorInChief, publisher, publicationDate, issueNumber,
 *   publicationFrequency, issn, language, sections) and methods operate on the same Newspaper data.
 */

/** Newspaper (table Newspaper, type = NEWSPAPER). */
public class Newspaper extends Product {

    private String editorInChief;
    private String publisher;
    private LocalDate publicationDate;
    private Integer issueNumber;
    private String publicationFrequency;
    private String issn;
    private String language;
    private List<Section> sections = new ArrayList<>();

    @Override
    public ProductType getType() {
        return ProductType.NEWSPAPER;
    }

    public void addSection(Section section) {
        sections.add(section);
    }

    public String getEditorInChief() { return editorInChief; }
    public void setEditorInChief(String editorInChief) { this.editorInChief = editorInChief; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public LocalDate getPublicationDate() { return publicationDate; }
    public void setPublicationDate(LocalDate publicationDate) { this.publicationDate = publicationDate; }
    public Integer getIssueNumber() { return issueNumber; }
    public void setIssueNumber(Integer issueNumber) { this.issueNumber = issueNumber; }
    public String getPublicationFrequency() { return publicationFrequency; }
    public void setPublicationFrequency(String publicationFrequency) { this.publicationFrequency = publicationFrequency; }
    public String getIssn() { return issn; }
    public void setIssn(String issn) { this.issn = issn; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public List<Section> getSections() { return sections; }
    public void setSections(List<Section> sections) { this.sections = sections; }
}
