package org.example.controller;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.util.Duration;
import org.example.model.ImageIterator;
import org.example.model.ImageModel;
import org.example.utils.FileFilter;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;

public class SlideShowController implements Initializable {

    @FXML private BorderPane rootPane;
    @FXML private ImageView imageView;
    @FXML private Label counterLabel;
    @FXML private Label infoLabel;
    @FXML private Button firstButton;
    @FXML private Button prevButton;
    @FXML private Button nextButton;
    @FXML private Button lastButton;
    @FXML private Button autoPlayButton;
    @FXML private ComboBox<String> filterCombo;
    @FXML private ComboBox<String> animationCombo;

    private ImageModel model;
    private List<File> allImages;
    private String currentFilter = "Все";
    private Timer autoTimer;
    private boolean isAutoPlaying = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        model = new ImageModel();
        allImages = new ArrayList<>();

        setupButtons();
        setupFilters();
        setupAnimations();
        loadImagesFromFolder();
        updateUI();

        infoLabel.textProperty().bind(model.currentFileInfoProperty());
    }

    private void setupButtons() {
        firstButton.setOnAction(e -> goToFirst());
        prevButton.setOnAction(e -> goToPrevious());
        nextButton.setOnAction(e -> goToNext());
        lastButton.setOnAction(e -> goToLast());
        autoPlayButton.setOnAction(e -> toggleAutoPlay());

        addButtonHoverEffect(firstButton);
        addButtonHoverEffect(prevButton);
        addButtonHoverEffect(nextButton);
        addButtonHoverEffect(lastButton);
        addButtonHoverEffect(autoPlayButton);
    }

    private void addButtonHoverEffect(Button button) {
        String originalStyle = button.getStyle();
        button.setOnMouseEntered(e -> button.setStyle(originalStyle + " -fx-opacity: 0.8;"));
        button.setOnMouseExited(e -> button.setStyle(originalStyle));
    }

    private void setupFilters() {
        filterCombo.getItems().add("Все");
        filterCombo.setValue("Все");
        filterCombo.setOnAction(e -> {
            currentFilter = filterCombo.getValue();
            applyFilter();
        });
    }

    private void setupAnimations() {
        animationCombo.getItems().addAll("Исчезание", "Сдвиг влево", "Масштабирование");
        animationCombo.setValue("Исчезание");
    }

    private void loadImagesFromFolder() {
        String path = "src/main/resources/images";
        File folder = new File(path);

        if (!folder.exists()) {
            folder.mkdirs();
            System.out.println("Создана папка: " + path);
            System.out.println("Добавьте изображения в папку: " + folder.getAbsolutePath());
        }

        allImages.clear();
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (FileFilter.isImageFile(file)) {
                    allImages.add(file);
                }
            }
        }

        applyFilter();
    }

    private void applyFilter() {
        List<File> filteredImages;
        if (currentFilter.equals("Все")) {
            filteredImages = new ArrayList<>(allImages);
        } else {
            filteredImages = FileFilter.filterByExtensions(allImages, currentFilter);
        }

        model.getIterator().setImages(filteredImages);
        updateExtensionsInFilter();

        if (!model.getIterator().isEmpty()) {
            displayImage(model.getIterator().getCurrent());
        } else {
            imageView.setImage(null);
        }
        model.updateCounters();
        updateUI();
    }

    private void updateExtensionsInFilter() {
        String current = filterCombo.getValue();
        List<String> extensions = FileFilter.getAvailableExtensions(allImages);
        filterCombo.getItems().clear();
        filterCombo.getItems().addAll(extensions);
        if (extensions.contains(current)) {
            filterCombo.setValue(current);
        } else {
            filterCombo.setValue("Все");
            currentFilter = "Все";
        }
    }

    private void goToNext() {
        if (model.getIterator().isEmpty()) return;
        File nextImage = model.getIterator().next();
        if (nextImage != null) {
            animateTransition(() -> displayImage(nextImage));
        }
        model.updateCounters();
        updateUI();
    }

    private void goToPrevious() {
        if (model.getIterator().isEmpty()) return;
        File prevImage = model.getIterator().previous();
        if (prevImage != null) {
            animateTransition(() -> displayImage(prevImage));
        }
        model.updateCounters();
        updateUI();
    }

    private void goToFirst() {
        if (model.getIterator().isEmpty()) return;
        File firstImage = model.getIterator().first();
        if (firstImage != null) {
            animateTransition(() -> displayImage(firstImage));
        }
        model.updateCounters();
        updateUI();
    }

    private void goToLast() {
        if (model.getIterator().isEmpty()) return;
        File lastImage = model.getIterator().last();
        if (lastImage != null) {
            animateTransition(() -> displayImage(lastImage));
        }
        model.updateCounters();
        updateUI();
    }

    private void displayImage(File file) {
        if (file == null) return;
        try {
            Image image = new Image(file.toURI().toString());
            imageView.setImage(image);
        } catch (Exception e) {
            System.err.println("Ошибка загрузки: " + e.getMessage());
        }
    }

    private void animateTransition(Runnable updateImage) {
        String animationType = animationCombo.getValue();

        switch (animationType) {
            case "Исчезание":
                fadeTransition(updateImage);
                break;
            case "Сдвиг влево":
                slideTransition(updateImage);
                break;
            case "Масштабирование":
                scaleTransition(updateImage);
                break;
            default:
                updateImage.run();
        }
    }

    private void fadeTransition(Runnable updateImage) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(200), imageView);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            updateImage.run();
            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), imageView);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();
        });
        fadeOut.play();
    }

    private void slideTransition(Runnable updateImage) {
        TranslateTransition slideOut = new TranslateTransition(Duration.millis(200), imageView);
        slideOut.setByX(-imageView.getFitWidth());
        slideOut.setOnFinished(e -> {
            updateImage.run();
            imageView.setTranslateX(imageView.getFitWidth());
            TranslateTransition slideIn = new TranslateTransition(Duration.millis(200), imageView);
            slideIn.setByX(-imageView.getFitWidth());
            slideIn.setOnFinished(f -> imageView.setTranslateX(0));
            slideIn.play();
        });
        slideOut.play();
    }

    private void scaleTransition(Runnable updateImage) {
        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(200), imageView);
        scaleOut.setToX(0.8);
        scaleOut.setToY(0.8);
        scaleOut.setOnFinished(e -> {
            updateImage.run();
            ScaleTransition scaleIn = new ScaleTransition(Duration.millis(200), imageView);
            scaleIn.setToX(1);
            scaleIn.setToY(1);
            scaleIn.play();
        });
        scaleOut.play();
    }

    private void toggleAutoPlay() {
        if (isAutoPlaying) {
            stopAutoPlay();
        } else {
            startAutoPlay();
        }
    }

    private void startAutoPlay() {
        isAutoPlaying = true;
        autoPlayButton.setText("⏸ ПАУЗА");
        autoPlayButton.setStyle("-fx-background-color: #e07a8f; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 5 15 5 15; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 12px;");

        autoTimer = new Timer("AutoPlayTimer", true);
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                javafx.application.Platform.runLater(() -> {
                    if (isAutoPlaying) {
                        goToNext();
                    }
                });
            }
        };
        autoTimer.schedule(task, 3000, 3000);
    }

    private void stopAutoPlay() {
        isAutoPlaying = false;
        autoPlayButton.setText("▶ АВТО");
        autoPlayButton.setStyle("-fx-background-color: #4a90b0; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 5 15 5 15; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 12px;");
        if (autoTimer != null) {
            autoTimer.cancel();
            autoTimer = null;
        }
    }

    private void updateUI() {
        boolean hasImages = !model.getIterator().isEmpty();
        firstButton.setDisable(!hasImages);
        prevButton.setDisable(!hasImages);
        nextButton.setDisable(!hasImages);
        lastButton.setDisable(!hasImages);
        autoPlayButton.setDisable(!hasImages);

        counterLabel.setText(model.getIterator().getCurrentIndex() + " из " + model.getIterator().getTotalCount());
    }
}