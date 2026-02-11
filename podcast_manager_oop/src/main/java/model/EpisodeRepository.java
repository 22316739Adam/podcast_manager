package model;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class EpisodeRepository {
    public static ObservableList<Episode> episodes =
            FXCollections.observableArrayList();

    public void createEpisode(String id, String type, String title,
                          int durationMinutes, LocalDateTime scheduledDateTime) {

    Episode episode;

    if ("Regular".equals(type)) {
        episode = new RegularEpisode(id, title, durationMinutes,
                EpisodeStatus.DRAFT, scheduledDateTime);
    }
    else if ("Bonus".equals(type)) {
        episode = new BonusEpisode(id, title, durationMinutes,
                EpisodeStatus.DRAFT, scheduledDateTime);
    }
    else {
        throw new IllegalArgumentException("No type given!");
    }

    episodes.add(episode);
}


    public void scheduleEpisode(Episode episode, LocalDateTime dateTime) throws ScheduleConflictException {
        for (int i=0; i<episodes.size(); i++) {
            if (episodes.get(i).getScheduledDateTime() == dateTime) {
                throw new ScheduleConflictException("An episode is already scheduled at this date and time.");
                }
            }

        episode.setScheduledDateTime(dateTime); 
        }

    public void saveToFile() throws EpisodePersistenceException {
    File file = new File("episodes.txt");

    try (PrintWriter writer = new PrintWriter(new FileWriter(file, false))) {
        for (Episode ep : episodes) {
            writer.println(String.join("|",
                    ep.getId(),
                    ep.getTitle(),
                    String.valueOf(ep.getDurationMinutes()),
                    ep.getStatus().name(),
                    ep.getScheduledDateTime().toString()
            ));
        }
    }
    catch (IOException e) {
        throw new EpisodePersistenceException(e);
    }
}

    

   public void loadFromFile(Path path) throws EpisodePersistenceException {
    try {
        episodes.clear(); // VERY IMPORTANT

        List<String> lines = Files.readAllLines(path);
        for (String line : lines) {
            String[] parts = line.split("\\|"); // ESCAPED

            Episode ep = new RegularEpisode(
                    parts[0],
                    parts[1],
                    Integer.parseInt(parts[2]),
                    EpisodeStatus.valueOf(parts[3]),
                    LocalDateTime.parse(parts[4])
            );

            episodes.add(ep);
        }
    }
    catch (IOException e) {
        throw new EpisodePersistenceException(e);
    }
}

}
