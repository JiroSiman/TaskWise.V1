// Task.java
// Model class for tasks.
// Demonstrates ENCAPSULATION: all fields are private, accessed via getters and setters.

public class Task {

    // ENCAPSULATION: private fields.
    private int id;
    private int assignedUserId;
    private String taskName;
    private String description;
    private String priority;
    private String status;
    private String deadline;
    private String invitationCode;
    private int createdBy;

    // Constructor with all fields.
    public Task(int id, int assignedUserId,
                String taskName, String description, String priority,
                String status, String deadline, String invitationCode,
                int createdBy) {
        this.id = id;
        this.assignedUserId = assignedUserId;
        this.taskName = taskName == null ? "" : taskName;
        this.description = description == null ? "" : description;
        this.priority = priority == null ? "Medium" : priority;
        this.status = status == null ? "Pending" : status;
        this.deadline = deadline == null ? "" : deadline;
        this.invitationCode = invitationCode;
        this.createdBy = createdBy;
    }

    // Constructor without ID - used when creating a new task.
    public Task(int assignedUserId,
                String taskName, String description, String priority,
                String status, String deadline, String invitationCode,
                int createdBy) {
        this(0, assignedUserId, taskName, description, priority,
             status, deadline, invitationCode, createdBy);
    }

    // ENCAPSULATION: Getters.
    public int getId() {
        return id;
    }

    public int getAssignedUserId() {
        return assignedUserId;
    }

    public String getTaskName() {
        return taskName;
    }

    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public String getDeadline() {
        return deadline;
    }

    public String getInvitationCode() {
        return invitationCode;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    // ENCAPSULATION: Setters.
    public void setId(int id) {
        this.id = id;
    }

    public void setAssignedUserId(int assignedUserId) {
        this.assignedUserId = assignedUserId;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName == null ? "" : taskName;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description;
    }

    public void setPriority(String priority) {
        this.priority = priority == null ? "Medium" : priority;
    }

    public void setStatus(String status) {
        this.status = status == null ? "Pending" : status;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline == null ? "" : deadline;
    }

    public void setInvitationCode(String invitationCode) {
        this.invitationCode = invitationCode;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public String toString() {
        return taskName;
    }
}
