
// 35-JavaFXDrawingApplication.java
// Author: Furkan Yavuz Genç
// Description: A JavaFX drawing application that allows users to
// draw freely, select colors, adjust brush sizes, erase drawings,
// clear the canvas, and save drawings as PNG images.

import javafx.application.Application;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class JavaFXDrawingApplication extends Application {

    private Canvas canvas;
    private GraphicsContext graphicsContext;

    private ColorPicker colorPicker;
    private Slider brushSizeSlider;

    private Label statusLabel;

    private boolean eraserMode = false;

    @Override
    public void start(Stage stage) {

        stage.setTitle("JavaFX Drawing Application");

        // Create the main layout.
        BorderPane root = new BorderPane();

        root.setPadding(new Insets(15));

        root.setStyle("-fx-background-color: #202124;");

        // Create the drawing canvas.
        canvas = new Canvas(750, 450);

        graphicsContext = canvas.getGraphicsContext2D();

        graphicsContext.setFill(Color.WHITE);
        graphicsContext.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Create color picker.
        colorPicker = new ColorPicker(Color.BLACK);

        colorPicker.setOnAction(event -> {

            eraserMode = false;

            graphicsContext.setStroke(colorPicker.getValue());

            statusLabel.setText("Color selected: " + colorPicker.getValue());
        });

        // Create brush size slider.
        brushSizeSlider = new Slider(1, 30, 5);

        brushSizeSlider.setShowTickLabels(true);
        brushSizeSlider.setShowTickMarks(true);
        brushSizeSlider.setMajorTickUnit(5);

        // Create drawing controls.
        Button penButton = createButton("Pen");
        Button eraserButton = createButton("Eraser");
        Button clearButton = createButton("Clear");
        Button saveButton = createButton("Save PNG");

        penButton.setOnAction(event -> {

            eraserMode = false;

            graphicsContext.setStroke(colorPicker.getValue());

            statusLabel.setText("Pen mode activated.");
        });

        eraserButton.setOnAction(event -> {

            eraserMode = true;

            statusLabel.setText("Eraser mode activated.");
        });

        clearButton.setOnAction(event -> clearCanvas());

        saveButton.setOnAction(event -> saveDrawing(stage));

        // Create toolbar.
        HBox toolbar = new HBox(
                10,
                new Label("Color:"),
                colorPicker,
                new Label("Brush Size:"),
                brushSizeSlider,
                penButton,
                eraserButton,
                clearButton,
                saveButton
        );

        toolbar.setAlignment(Pos.CENTER);
        toolbar.setPadding(new Insets(10));

        toolbar.setStyle("-fx-background-color: #303134;");

        // Style toolbar labels.
        for (javafx.scene.Node node : toolbar.getChildren()) {

            if (node instanceof Label label) {

                label.setStyle("-fx-text-fill: white;");
            }
        }

        // Create drawing area.
        StackPane drawingArea = new StackPane(canvas);

        drawingArea.setAlignment(Pos.CENTER);
        drawingArea.setStyle("-fx-background-color: #303134;");
        drawingArea.setPadding(new Insets(10));

        // Create status label.
        statusLabel = new Label("Ready to draw.");

        statusLabel.setStyle("-fx-text-fill: lightgreen;");

        // Add components to layout.
        root.setTop(toolbar);
        root.setCenter(drawingArea);
        root.setBottom(statusLabel);

        BorderPane.setMargin(statusLabel, new Insets(10));

        // Register mouse drawing events.
        canvas.addEventHandler(
                MouseEvent.MOUSE_PRESSED,
                this::startDrawing
        );

        canvas.addEventHandler(
                MouseEvent.MOUSE_DRAGGED,
                this::draw
        );

        // Create scene.
        Scene scene = new Scene(root, 1100, 600);

        stage.setScene(scene);

        stage.setMinWidth(850);
        stage.setMinHeight(500);

        stage.show();
    }

    // Create a styled button.
    private Button createButton(String text) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: #3c4043;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 8px 12px;" +
                        "-fx-font-size: 12px;"
        );

        return button;
    }

    // Start drawing when the mouse is pressed.
    private void startDrawing(MouseEvent event) {

        double size = brushSizeSlider.getValue();

        graphicsContext.setLineWidth(size);
        graphicsContext.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);

        if (eraserMode) {

            graphicsContext.setStroke(Color.WHITE);

        } else {

            graphicsContext.setStroke(colorPicker.getValue());
        }

        graphicsContext.beginPath();

        graphicsContext.moveTo(event.getX(), event.getY());

        graphicsContext.stroke();
    }

    // Continue drawing while dragging the mouse.
    private void draw(MouseEvent event) {

        graphicsContext.lineTo(event.getX(), event.getY());

        graphicsContext.stroke();

        graphicsContext.beginPath();

        graphicsContext.moveTo(event.getX(), event.getY());
    }

    // Clear the drawing canvas.
    private void clearCanvas() {

        graphicsContext.setFill(Color.WHITE);

        graphicsContext.fillRect(
                0,
                0,
                canvas.getWidth(),
                canvas.getHeight()
        );

        statusLabel.setText("Canvas cleared.");
    }

    // Save the drawing as a PNG image.
    private void saveDrawing(Stage stage) {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Save Drawing");

        fileChooser.setInitialFileName("my-drawing.png");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "PNG Images",
                        "*.png"
                )
        );

        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {

            try {

                WritableImage image = new WritableImage(
                        (int) canvas.getWidth(),
                        (int) canvas.getHeight()
                );

                canvas.snapshot(null, image);

                ImageIO.write(
                        SwingFXUtils.fromFXImage(image, null),
                        "png",
                        file
                );

                statusLabel.setText(
                        "Drawing saved: " + file.getName()
                );

            } catch (IOException e) {

                statusLabel.setText(
                        "Error saving drawing: " + e.getMessage()
                );
            }
        }
    }

    // Application entry point.
    public static void main(String[] args) {

        launch(args);
    }
}
