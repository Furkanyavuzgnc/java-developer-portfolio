// 37-JavaFXImageViewer.java
// Author: Furkan Yavuz Genç
// Description: A JavaFX image viewer application that allows users
// to open, view, navigate, zoom, and reset images.

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class JavaFXImageViewer extends Application {

    private ImageView imageView;
    private Label imageInfoLabel;

    private final List<File> imageFiles = new ArrayList<>();

    private int currentImageIndex = -1;

    private double zoomFactor = 1.0;

    @Override
    public void start(Stage primaryStage) {

        imageView = new ImageView();
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(700);
        imageView.setFitHeight(450);

        imageInfoLabel = new Label("No image selected");

        Button openButton = new Button("Open Image");
        Button previousButton = new Button("Previous");
        Button nextButton = new Button("Next");
        Button zoomInButton = new Button("Zoom In");
        Button zoomOutButton = new Button("Zoom Out");
        Button resetButton = new Button("Reset Zoom");

        openButton.setOnAction(event -> openImage(primaryStage));

        previousButton.setOnAction(event -> showPreviousImage());

        nextButton.setOnAction(event -> showNextImage());

        zoomInButton.setOnAction(event -> zoomIn());

        zoomOutButton.setOnAction(event -> zoomOut());

        resetButton.setOnAction(event -> resetZoom());

        HBox topMenu = new HBox(10, openButton);
        topMenu.setAlignment(Pos.CENTER);
        topMenu.setPadding(new Insets(15));

        HBox bottomMenu = new HBox(
                10,
                previousButton,
                nextButton,
                zoomOutButton,
                zoomInButton,
                resetButton
        );

        bottomMenu.setAlignment(Pos.CENTER);
        bottomMenu.setPadding(new Insets(15));

        VBox centerContent = new VBox(15, imageView, imageInfoLabel);

        centerContent.setAlignment(Pos.CENTER);
        centerContent.setPadding(new Insets(20));

        BorderPane root = new BorderPane();

        root.setTop(topMenu);
        root.setCenter(centerContent);
        root.setBottom(bottomMenu);

        root.setStyle("-fx-background-color: #f4f4f4;");

        Scene scene = new Scene(root, 850, 650);

        primaryStage.setTitle("JavaFX Image Viewer");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(650);
        primaryStage.setMinHeight(500);
        primaryStage.show();
    }

    // Open an image file using FileChooser.
    private void openImage(Stage stage) {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Select an Image");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Image Files",
                        "*.png",
                        "*.jpg",
                        "*.jpeg",
                        "*.gif",
                        "*.bmp"
                )
        );

        List<File> selectedFiles = fileChooser.showOpenMultipleDialog(stage);

        if (selectedFiles == null || selectedFiles.isEmpty()) {
            return;
        }

        imageFiles.clear();
        imageFiles.addAll(selectedFiles);

        currentImageIndex = 0;

        displayImage();
    }

    // Display the currently selected image.
    private void displayImage() {

        if (currentImageIndex < 0
                || currentImageIndex >= imageFiles.size()) {
            return;
        }

        File file = imageFiles.get(currentImageIndex);

        try {

            Image image = new Image(
                    file.toURI().toString(),
                    false
            );

            if (image.isError()) {
                showError("Unable to load the selected image.");
                return;
            }

            imageView.setImage(image);

            resetZoom();

            imageInfoLabel.setText(
                    "Image: " + file.getName()
                            + " | " + (currentImageIndex + 1)
                            + " of " + imageFiles.size()
                            + " | " + (int) image.getWidth()
                            + " x " + (int) image.getHeight()
            );

        } catch (Exception e) {

            showError("Error loading image: " + e.getMessage());
        }
    }

    // Display the previous image.
    private void showPreviousImage() {

        if (imageFiles.isEmpty()) {
            showError("Please open an image first.");
            return;
        }

        if (currentImageIndex > 0) {

            currentImageIndex--;

            displayImage();

        } else {

            showError("This is the first image.");
        }
    }

    // Display the next image.
    private void showNextImage() {

        if (imageFiles.isEmpty()) {
            showError("Please open an image first.");
            return;
        }

        if (currentImageIndex < imageFiles.size() - 1) {

            currentImageIndex++;

            displayImage();

        } else {

            showError("This is the last image.");
        }
    }

    // Zoom in on the current image.
    private void zoomIn() {

        if (imageView.getImage() == null) {
            showError("Please open an image first.");
            return;
        }

        zoomFactor += 0.2;

        updateZoom();
    }

    // Zoom out from the current image.
    private void zoomOut() {

        if (imageView.getImage() == null) {
            showError("Please open an image first.");
            return;
        }

        if (zoomFactor > 0.4) {

            zoomFactor -= 0.2;

            updateZoom();
        }
    }

    // Reset the image zoom level.
    private void resetZoom() {

        zoomFactor = 1.0;

        updateZoom();
    }

    // Apply the current zoom factor.
    private void updateZoom() {

        if (imageView.getImage() == null) {
            return;
        }

        imageView.setFitWidth(700 * zoomFactor);
        imageView.setFitHeight(450 * zoomFactor);
    }

    // Display an error message.
    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Image Viewer");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    public static void main(String[] args) {

        launch(args);
    }
}