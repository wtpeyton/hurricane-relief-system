package com.controllers;

import java.io.IOException;

import com.relief.App;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.beans.binding.DoubleBinding;
import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/**
 * Controller for the loading screen, displaying a logo and animated loading dots before navigating to the login options screen.
 */
public class LoadingController {

    private static final double LOGO_WIDTH_RATIO = 0.57;
    private static final double DOT_ROW_WIDTH_RATIO = 0.5;
    private static final double SPACING_TO_RADIUS_RATIO = 26.0 / 12.0;

    @FXML
    private StackPane loadingScreen;

    @FXML
    private ImageView logo;

    @FXML
    private HBox loadingDots;

    @FXML
    private Circle dotOne;

    @FXML
    private Circle dotTwo;

    @FXML
    private Circle dotThree;

    @FXML
    /**
     * Initializes the loading screen by setting up the logo size, loading dot animations, and a delay before navigating to the login options screen.
     */
    public void initialize() {
        DoubleBinding logoWidth = loadingScreen.widthProperty().multiply(LOGO_WIDTH_RATIO);
        DoubleBinding dotRadius = logoWidth.multiply(DOT_ROW_WIDTH_RATIO)
                .divide(6.0 + (2.0 * SPACING_TO_RADIUS_RATIO));

        logo.fitWidthProperty().bind(logoWidth);
        loadingDots.spacingProperty().bind(dotRadius.multiply(SPACING_TO_RADIUS_RATIO));
        dotOne.radiusProperty().bind(dotRadius);
        dotTwo.radiusProperty().bind(dotRadius);
        dotThree.radiusProperty().bind(dotRadius);

        ParallelTransition dotAnimation = new ParallelTransition(
                createDotAnimation(dotOne, Duration.ZERO),
                createDotAnimation(dotTwo, Duration.millis(150)),
                createDotAnimation(dotThree, Duration.millis(300)));
        dotAnimation.setCycleCount(Animation.INDEFINITE);
        dotAnimation.play();

        PauseTransition delay = new PauseTransition(Duration.seconds(3));
        delay.setOnFinished(e -> {
            dotAnimation.stop();
            try {
                App.setRoot("login_options");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });
        delay.play();
    }
    /**
     * Creates a fade transition animation for a loading dot with a specified delay.
     * @param dot the Circle representing the loading dot
     * @param delay the Duration to delay the start of the animation
     * @return the configured FadeTransition for the loading dot
     */
    private FadeTransition createDotAnimation(Circle dot, Duration delay) {
        FadeTransition animation = new FadeTransition(Duration.millis(450), dot);
        animation.setFromValue(0.35);
        animation.setToValue(1.0);
        animation.setDelay(delay);
        animation.setAutoReverse(true);
        animation.setCycleCount(2);
        return animation;
    }
}
