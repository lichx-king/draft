package backend.dto;

import java.time.LocalDate;
import java.util.List;

import backend.entities.product.Newspaper;
import backend.entities.product.Section;

/** Detail of a newspaper. */
public class NewspaperDetailDTO extends ProductDetailDTO {

    private final String editorInChief;
    private final String publisher;
    private final LocalDate publicationDate;
    private final Integer issueNumber;
    private final String publicationFrequency;
    private final String issn;
    private final String language;
    private final List<String> sections;

    public NewspaperDetailDTO(Newspaper newspaper) {
        copyCommonFields(newspaper);
        editorInChief = newspaper.getEditorInChief();
        publisher = newspaper.getPublisher();
        publicationDate = newspaper.getPublicationDate();
        issueNumber = newspaper.getIssueNumber();
        publicationFrequency = newspaper.getPublicationFrequency();
        issn = newspaper.getIssn();
        language = newspaper.getLanguage();
        sections = newspaper.getSections().stream().map(Section::getTitle).toList();
    }

    @Override
    protected DetailSectionDTO buildTypeSpecificSection() {
        return new DetailSectionDTO("Newspaper details")
                .addRow("Editor-in-chief", editorInChief)
                .addRow("Publisher", publisher)
                .addRow("Publication date", publicationDate)
                .addRow("Issue number", issueNumber)
                .addRow("Publication frequency", publicationFrequency)
                .addRow("ISSN", issn)
                .addRow("Language", language)
                .addRow("Sections", sections);
    }

    public String getEditorInChief() { return editorInChief; }
    public String getPublisher() { return publisher; }
    public LocalDate getPublicationDate() { return publicationDate; }
    public Integer getIssueNumber() { return issueNumber; }
    public String getPublicationFrequency() { return publicationFrequency; }
    public String getIssn() { return issn; }
    public String getLanguage() { return language; }
    public List<String> getSectionTitles() { return sections; }
}
