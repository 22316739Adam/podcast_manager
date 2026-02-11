package model;

import java.time.LocalDateTime;

public abstract class Episode implements Publishable {
    private String id;
    private String title;
    static int durationMinutes;
    private EpisodeStatus status;
    private LocalDateTime scheduledDateTime; 

    public Episode (String id, String title, int durationMinutes, EpisodeStatus status, LocalDateTime scheduledDateTime) {
        this.id = id;   
        this.title = title;
        if (durationMinutes < 0) throw new IllegalArgumentException("Episode duration can not be negative"); else this.durationMinutes = durationMinutes;
        this.status = EpisodeStatus.DRAFT;
        this.scheduledDateTime = scheduledDateTime;

    }

    public String getId() { return id;}
    public String getTitle() { return title;}
    public static int getDurationMinutes() { return durationMinutes;}
    public EpisodeStatus getStatus() { return status;}
    public LocalDateTime getScheduledDateTime() { return scheduledDateTime;}

    protected void setStatus(EpisodeStatus status) {
        this.status = status;
    }
    protected void setScheduledDateTime(LocalDateTime scheduledDateTime) {
        this.scheduledDateTime = scheduledDateTime;
    }

    public abstract String getTypeLabel();
    
    @Override
    public String toString() {
        return String.format("[%s] %s (%d min) - %s | %s",
                getTypeLabel(),
                title,
                durationMinutes,
                status.toString(),
                (scheduledDateTime != null) ? scheduledDateTime.toString() : "Not scheduled"
                );
    }

}
