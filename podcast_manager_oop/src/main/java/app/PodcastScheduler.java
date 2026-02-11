package app;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Episode;
import model.EpisodePersistenceException;
import model.EpisodeRepository;
import model.ScheduleConflictException;


public class PodcastScheduler extends Application {
    EpisodeRepository repo = new EpisodeRepository();
    public static Scene scene;
    public String id="001"; 

    @Override
    public void start(Stage stage) throws IOException {
        List<Label> desc_labels = new ArrayList<>();
        String[] texts = {"Podcast Manager", "Title: ", "Duration: ", "Episode's Type: ", "DateTime Scheduled: "}; 
        for (String text : texts) {
            Label lbl = new Label(text);
            desc_labels.add(lbl);
        }

        desc_labels.get(0).setStyle(" -fx-font-size: 26px;\r\n" + //
                        "    -fx-font-weight: bold;"); 

        TextField title_fld = new TextField();
        String title_input = title_fld.getText(); 
        HBox title_box = new HBox(10, desc_labels.get(1), title_fld); 
        title_box.setAlignment(Pos.TOP_LEFT);

        TextField duration_fld = new TextField();
        HBox duration_box = new HBox(10, desc_labels.get(2), duration_fld); 
        duration_box.setAlignment(Pos.TOP_LEFT);

        RadioButton regular_rb = new RadioButton("Regular");
        RadioButton bonus_rb = new RadioButton("Bonus");
        ToggleGroup grp = new ToggleGroup(); 
        regular_rb.setToggleGroup(grp);
        bonus_rb.setToggleGroup(grp);
        HBox rbtn_box = new HBox(desc_labels.get(3), regular_rb, bonus_rb); 
        rbtn_box.setAlignment(Pos.TOP_LEFT);

        DatePicker date_picker = new DatePicker();

        Spinner<Integer> hour_spinner = new Spinner<>(0, 23, 12);
        Spinner<Integer> minute_spinner = new Spinner<>(0, 59, 0); 

        HBox test_box = new HBox(10, desc_labels.get(4), date_picker, hour_spinner, minute_spinner); 
        test_box.setAlignment(Pos.TOP_LEFT);

        Button createButton = new Button("Create Episode");
        Button scheduleButton = new Button("Schedule Episode");
        Button save_btn = new Button("Save");
        Button load_btn = new Button("Load from file"); 
        String styling = "-fx-background-color: #00e1ffff;\r\n" + 
                        "    -fx-text-fill: #e100ffff;\r\n" + 
                        "    -fx-font-size: 14px;\r\n" + 
                        "    -fx-font-weight: bold;\r\n" + 
                        "    -fx-padding: 10 20;\r\n" + 
                        "    -fx-background-radius: 8;"; 
        createButton.setStyle(styling);
        scheduleButton.setStyle(styling);
        save_btn.setStyle(styling);
        load_btn.setStyle(styling); 

        createButton.setOnAction(e -> {
    String title = title_fld.getText();
    int duration = Integer.parseInt(duration_fld.getText());
    int hours = hour_spinner.getValue();
    int minutes = minute_spinner.getValue();

    String type = regular_rb.isSelected() ? "Regular" : "Bonus";

    LocalDate date = date_picker.getValue();

    LocalDateTime dateTime =
            LocalDateTime.of(date, LocalTime.of(hours, minutes));

    repo.createEpisode(id, type, title, duration, dateTime);
});

        scheduleButton.setOnAction(e -> {
            int hours = hour_spinner.getValue();
            int minutes = minute_spinner.getValue();
            for (Episode ep:repo.episodes) {
                if (ep.getTitle().equals(title_fld.getText())) {
                    LocalDate date = date_picker.getValue();
                    LocalDateTime dateTime = LocalDateTime.now();
                    if (date != null) {
                        dateTime = LocalDateTime.of(date, LocalTime.of(hours, minutes)); 
                        try {
                            repo.scheduleEpisode(ep, dateTime);
                        }
                        catch (ScheduleConflictException ex) {
                            Alert alert = new Alert(Alert.AlertType.ERROR);
                            alert.setTitle("Schedule Conflict");
                            alert.setHeaderText(null);
                            alert.setContentText(ex.getMessage());
                            alert.showAndWait();
                        }
                    }
                    else 
                        new IllegalArgumentException("DateTime not specified"); 
                }
            }
        });
        save_btn.setOnAction(e -> {
            try {
                repo.saveToFile();
            } catch (EpisodePersistenceException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                            alert.setTitle("Error saving!");
                            alert.setHeaderText(null);
                            alert.setContentText(ex.getMessage());
                            alert.showAndWait();
            }
        });
        load_btn.setOnAction(e -> {
    try {
        repo.loadFromFile(Path.of("episodes.txt"));
    }
    catch (EpisodePersistenceException ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(ex.getMessage());
        alert.showAndWait();
    }
});

        HBox btns_box = new HBox(10, createButton, scheduleButton, save_btn, load_btn); 
        btns_box.setAlignment(Pos.TOP_LEFT);

        ListView<Episode> eps_listview = new ListView<>();
        eps_listview.setItems(repo.episodes);


        VBox root = new VBox(35); 
        root.getChildren().addAll(desc_labels.get(0), title_box, duration_box, rbtn_box, test_box, btns_box, eps_listview);
        root.setAlignment(Pos.TOP_LEFT);
        root.setStyle(" -fx-font-size: 14px;\r\n" + 
                        "    -fx-font-weight: 600;");
        scene = new Scene(root, 700, 600); 

        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

}