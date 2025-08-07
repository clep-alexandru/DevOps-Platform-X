package example.devops.entity;


public enum PipelineStatus {
    CREATED("Pipeline creat"),
    ACTIVE("Pipeline activat"),
    INACTIVE("Pipeline dezactivat"),
    DELETED("Pipeline sters");

    private final String description;

    PipelineStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean isExecutable() {
        return this == ACTIVE;
    }

    public boolean isModifiable() {
        return this != DELETED;
    }
}