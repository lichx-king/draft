package backend.dto;

import java.util.List;

public class DeleteResultDTO {
    private int deletedCount;
    private List<Integer> failedIds;
    private String message;

    public DeleteResultDTO(int deletedCount, List<Integer> failedIds, String message) {
        this.deletedCount = deletedCount;
        this.failedIds = failedIds;
        this.message = message;
    }

    public int getDeletedCount() { return deletedCount; }
    public List<Integer> getFailedIds() { return failedIds; }
    public String getMessage() { return message; }
}