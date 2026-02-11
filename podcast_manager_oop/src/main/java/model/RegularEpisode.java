package model;

import java.time.LocalDateTime;

public class RegularEpisode extends Episode {
    public RegularEpisode(String id, String title, int durationMinutes, EpisodeStatus status, LocalDateTime scheduDateTime) {
        super(id, title, durationMinutes, status, scheduDateTime);
    }

    @Override
    public void schedule(LocalDateTime dateTime) {}
    @Override
    public void publish(LocalDateTime now) {}
    @Override
    public boolean canPublish(LocalDateTime now) {return false;}

    @Override
    public String getTypeLabel() {
        return "Regular";
    }
}
