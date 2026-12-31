package backend.dto;

import java.util.List;

/*
 * Coupling:
 *   - No dependency on other AIMS classes.
 * Cohesion: Functional. Holds the result of one delete request: counts, failed ids and message.
 */
public class DeleteResultDTO {
    /** Products removed from the database (their stock was 0). */
    private int deletedCount;
    /** Products taken off sale because they are still in stock. */
    private int deactivatedCount;
    private List<Integer> failedIds;
    private String message;

    public DeleteResultDTO(int deletedCount, int deactivatedCount, List<Integer> failedIds, String message) {
        this.deletedCount = deletedCount;
        this.deactivatedCount = deactivatedCount;
        this.failedIds = failedIds;
        this.message = message;
    }

    public int getDeletedCount() { return deletedCount; }
    public int getDeactivatedCount() { return deactivatedCount; }
    public List<Integer> getFailedIds() { return failedIds; }
    public String getMessage() { return message; }
}