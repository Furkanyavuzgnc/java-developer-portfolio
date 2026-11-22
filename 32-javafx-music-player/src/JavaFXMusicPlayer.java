
// 32-JavaFXMusicPlayer.java
// Author: Furkan Yavuz Genç
// Description: A JavaFX music player application that allows users to
// add, play, pause, stop, and manage audio files with volume and seek controls.

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;
import java.util.List;

public class JavaFXMusicPlayer extends Application {

    private ObservableList<File> playlist =
            FXCollections.observableArrayList();

    private ListView<File> playlistView;

    private MediaPlayer mediaPlayer;

    private Label songLabel;
    private Label timeLabel;
    private Label statusLabel;

    private Slider progressSlider;
    private Slider volumeSlider;

    private boolean isSeeking = false;

    @Override
    public void start(Stage stage) {

        stage.setTitle("JavaFX Music Player");

        // Create the main layout.
        BorderPane root = new BorderPane();

        root.setPadding(new Insets(15));

        root.setStyle("-fx-background-color: #202124;");

        // Create the song title label.
        songLabel = new Label("No song selected");

        songLabel.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;"
        );

        // Create the playlist.
        playlistView = new ListView<>(playlist);

        playlistView.setPrefHeight(250);

        playlistView.setCellFactory(list -> new ListCell<File>() {

            @Override
            protected void updateItem(File file, boolean empty) {

                super.updateItem(file, empty);

                if (empty || file == null) {

                    setText(null);

                } else {

                    setText(file.getName());
                }
            }
        });

        playlistView.setOnMouseClicked(event -> {

            if (event.getClickCount() == 2) {

                playSelectedSong();
            }
        });

        // Create playback progress controls.
        progressSlider = new Slider(0, 100, 0);

        progressSlider.setMaxWidth(Double.MAX_VALUE);

        progressSlider.valueChangingProperty().addListener(
                (observable, oldValue, newValue) -> {

                    if (!newValue) {
                        seekToPosition();
                    }
                }
        );

        progressSlider.setOnMouseReleased(event -> seekToPosition());

        timeLabel = new Label("00:00 / 00:00");

        timeLabel.setStyle("-fx-text-fill: white;");

        // Create playback buttons.
        Button addButton = createButton("Add Music");

        Button playButton = createButton("Play");

        Button pauseButton = createButton("Pause");

        Button stopButton = createButton("Stop");

        Button previousButton = createButton("Previous");

        Button nextButton = createButton("Next");

        Button removeButton = createButton("Remove");

        addButton.setOnAction(event -> addMusicFiles(stage));

        playButton.setOnAction(event -> playSelectedSong());

        pauseButton.setOnAction(event -> pauseSong());

        stopButton.setOnAction(event -> stopSong());

        previousButton.setOnAction(event -> playPreviousSong());

        nextButton.setOnAction(event -> playNextSong());

        removeButton.setOnAction(event -> removeSelectedSong());

        HBox buttonPanel = new HBox(
                8,
                previousButton,
                playButton,
                pauseButton,
                stopButton,
                nextButton
        );

        buttonPanel.setAlignment(Pos.CENTER);

        // Create volume controls.
        Label volumeLabel = new Label("Volume");

        volumeLabel.setStyle("-fx-text-fill: white;");

        volumeSlider = new Slider(0, 1, 0.5);

        volumeSlider.setPrefWidth(130);

        volumeSlider.valueProperty().addListener(
                (observable, oldValue, newValue) -> {

                    if (mediaPlayer != null) {

                        mediaPlayer.setVolume(newValue.doubleValue());
                    }
                }
        );

        HBox volumePanel = new HBox(
                10,
                volumeLabel,
                volumeSlider
        );

        volumePanel.setAlignment(Pos.CENTER);

        // Create status label.
        statusLabel = new Label("Ready to play music.");

        statusLabel.setStyle("-fx-text-fill: lightgreen;");

        // Create top panel.
        VBox topPanel = new VBox(
                10,
                songLabel,
                progressSlider,
                timeLabel
        );

        topPanel.setAlignment(Pos.CENTER);

        topPanel.setPadding(new Insets(10));

        // Create bottom panel.
        VBox bottomPanel = new VBox(
                12,
                buttonPanel,
                volumePanel,
                addButton,
                removeButton,
                statusLabel
        );

        bottomPanel.setAlignment(Pos.CENTER);

        bottomPanel.setPadding(new Insets(15));

        // Add components to the main layout.
        root.setTop(topPanel);

        root.setCenter(playlistView);

        root.setBottom(bottomPanel);

        // Create the application scene.
        Scene scene = new Scene(root, 650, 550);

        stage.setScene(scene);

        stage.setMinWidth(500);

        stage.setMinHeight(450);

        stage.show();

        // Handle application closing.
        stage.setOnCloseRequest(event -> {

            if (mediaPlayer != null) {

                mediaPlayer.stop();

                mediaPlayer.dispose();
            }

            Platform.exit();
        });
    }

    // Create a styled button.
    private Button createButton(String text) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: #3c4043;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10px 15px;"
        );

        return button;
    }

    // Add audio files to the playlist.
    private void addMusicFiles(Stage stage) {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Select Music Files");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Audio Files",
                        "*.mp3",
                        "*.wav",
                        "*.m4a"
                )
        );

        List<File> selectedFiles =
                fileChooser.showOpenMultipleDialog(stage);

        if (selectedFiles != null) {

            playlist.addAll(selectedFiles);

            statusLabel.setText(
                    selectedFiles.size() + " song(s) added."
            );
        }
    }

    // Play the selected song.
    private void playSelectedSong() {

        int selectedIndex = playlistView.getSelectionModel()
                .getSelectedIndex();

        if (selectedIndex == -1) {

            if (playlist.isEmpty()) {

                statusLabel.setText("Please add music files first.");

                return;
            }

            selectedIndex = 0;

            playlistView.getSelectionModel()
                    .select(selectedIndex);
        }

        playSong(selectedIndex);
    }

    // Load and play a song from the playlist.
    private void playSong(int index) {

        if (index < 0 || index >= playlist.size()) {
            return;
        }

        if (mediaPlayer != null) {

            mediaPlayer.stop();

            mediaPlayer.dispose();

            mediaPlayer = null;
        }

        File song = playlist.get(index);

        try {

            Media media = new Media(song.toURI().toString());

            mediaPlayer = new MediaPlayer(media);

            mediaPlayer.setVolume(volumeSlider.getValue());

            songLabel.setText(song.getName());

            statusLabel.setText("Loading music...");

            mediaPlayer.setOnReady(() -> {

                Duration duration = mediaPlayer.getTotalDuration();

                progressSlider.setMax(duration.toSeconds());

                updateTimeLabel(Duration.ZERO, duration);

                mediaPlayer.play();

                statusLabel.setText("Now playing: " + song.getName());
            });

            // Update playback progress.
            mediaPlayer.currentTimeProperty().addListener(
                    (observable, oldValue, newValue) -> {

                        if (!isSeeking && mediaPlayer != null) {

                            progressSlider.setValue(
                                    newValue.toSeconds()
                            );

                            updateTimeLabel(
                                    newValue,
                                    mediaPlayer.getTotalDuration()
                            );
                        }
                    }
            );

            // Automatically play the next song.
            mediaPlayer.setOnEndOfMedia(() -> playNextSong());

            mediaPlayer.setOnError(() -> {

                statusLabel.setText(
                        "Playback error: " +
                                mediaPlayer.getError().getMessage()
                );
            });

        } catch (Exception e) {

            statusLabel.setText(
                    "Error loading song: " + e.getMessage()
            );
        }
    }

    // Pause the current song.
    private void pauseSong() {

        if (mediaPlayer != null) {

            mediaPlayer.pause();

            statusLabel.setText("Music paused.");
        }
    }

    // Stop the current song.
    private void stopSong() {

        if (mediaPlayer != null) {

            mediaPlayer.stop();

            progressSlider.setValue(0);

            statusLabel.setText("Music stopped.");

            updateTimeLabel(
                    Duration.ZERO,
                    mediaPlayer.getTotalDuration()
            );
        }
    }

    // Play the next song.
    private void playNextSong() {

        if (playlist.isEmpty()) {
            return;
        }

        int currentIndex = playlistView.getSelectionModel()
                .getSelectedIndex();

        int nextIndex = (currentIndex + 1) % playlist.size();

        playlistView.getSelectionModel().select(nextIndex);

        playSong(nextIndex);
    }

    // Play the previous song.
    private void playPreviousSong() {

        if (playlist.isEmpty()) {
            return;
        }

        int currentIndex = playlistView.getSelectionModel()
                .getSelectedIndex();

        if (currentIndex <= 0) {

            currentIndex = playlist.size();

        }

        int previousIndex = currentIndex - 1;

        playlistView.getSelectionModel()
                .select(previousIndex);

        playSong(previousIndex);
    }

    // Remove the selected song from the playlist.
    private void removeSelectedSong() {

        int selectedIndex = playlistView.getSelectionModel()
                .getSelectedIndex();

        if (selectedIndex == -1) {

            statusLabel.setText("Please select a song to remove.");

            return;
        }

        if (mediaPlayer != null) {

            mediaPlayer.stop();

            mediaPlayer.dispose();

            mediaPlayer = null;
        }

        playlist.remove(selectedIndex);

        songLabel.setText("No song selected");

        progressSlider.setValue(0);

        updateTimeLabel(Duration.ZERO, Duration.ZERO);

        statusLabel.setText("Song removed from playlist.");
    }

    // Seek to a selected position in the current song.
    private void seekToPosition() {

        if (mediaPlayer != null &&
                mediaPlayer.getStatus() != MediaPlayer.Status.UNKNOWN &&
                mediaPlayer.getStatus() != MediaPlayer.Status.DISPOSED) {

            isSeeking = true;

            mediaPlayer.seek(
                    Duration.seconds(progressSlider.getValue())
            );

            isSeeking = false;
        }
    }

    // Update the playback time display.
    private void updateTimeLabel(Duration current, Duration total) {

        timeLabel.setText(
                formatTime(current) + " / " + formatTime(total)
        );
    }

    // Convert seconds into MM:SS format.
    private String formatTime(Duration duration) {

        if (duration == null || duration.isUnknown()) {
            return "00:00";
        }

        int seconds = (int) duration.toSeconds();

        int minutes = seconds / 60;

        int remainingSeconds = seconds % 60;

        return String.format(
                "%02d:%02d",
                minutes,
                remainingSeconds
        );
    }

    // Application entry point.
    public static void main(String[] args) {

        launch(args);
    }
}
