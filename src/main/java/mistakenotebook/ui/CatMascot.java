package mistakenotebook.ui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.animation.RotateTransition;
import javafx.animation.PauseTransition;
import javafx.event.EventHandler;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.QuadCurve;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.effect.DropShadow;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

/** Schrödinger the cat: eyes follow the mouse, bobs, blinks, squishes when clicked, and talks. */
public class CatMascot extends HBox {
    private static final Color NAVY = Color.web("#14213D");

    public enum Costume { NOTEBOOK, REVIEW, CHAT, RECALL, GUIDE }

    private final Label bubble = new Label("Ready to learn together?");
    private final Group cat = new Group();
    private final Group costumeLayer = new Group();
    private final Group broomLayer = new Group();
    private final Ellipse belly = new Ellipse(60, 119, 16, 24);
    private final Group sparkleEffects = new Group();
    private final Group missEffects = new Group();
    private final Group loveEffects = new Group();
    private final Label sleepyLabel = new Label("Zzz");
    private final Group leftEye = eye(42);
    private final Group rightEye = eye(78);
    private final Ellipse cheekL = new Ellipse(33, 70, 7, 4);
    private final Ellipse cheekR = new Ellipse(87, 70, 7, 4);
    private final QuadCurve mouthL = mouth(60, 72, 55, 80, 49, 75);
    private final QuadCurve mouthR = mouth(60, 72, 65, 80, 71, 75);
    private final Group pointLeft = pointingArm(false);
    private final Group pointRight = pointingArm(true);
    private final Group boxBack = new Group();
    private final Group boxFront = new Group();
    private final SVGPath heartLeft = heart();
    private final SVGPath heartCenter = heart();
    private final SVGPath heartRight = heart();
    private Pane holder;
    private final Ellipse yawnMouth = new Ellipse(60, 79, 5, 7);
    private final Ellipse yawnTongue = new Ellipse(60, 83, 2.5, 2);
    private final TranslateTransition bob = new TranslateTransition(Duration.seconds(1.3));
    private final PauseTransition idleTimer = new PauseTransition(Duration.seconds(60));
    private final PauseTransition yawnTimer = new PauseTransition(Duration.seconds(20));
    private final PauseTransition missEffectTimer = new PauseTransition(Duration.millis(1000));
    private final PauseTransition expressionTimer = new PauseTransition(Duration.seconds(1.2));
    private final EventHandler<MouseEvent> mouseMovedHandler = this::onMouseMoved;
    private final EventHandler<MouseEvent> mouseActivityHandler = this::onActivity;
    private final EventHandler<KeyEvent> keyActivityHandler = this::onKeyActivity;
    private final RotateTransition tailWag;
    private TranslateTransition hop;
    private Timeline boxTransition;
    private Timeline blink;
    private Timeline missReaction;
    private ParallelTransition loveReaction;
    private ParallelTransition costumeAnimation;
    private Group activeCostume;
    private Costume costume;
    private RotateTransition reactionTilt;
    private boolean hasMistakes;
    private boolean sleeping;
    private Runnable welcomeBoxAction;
    private enum Expression { NEUTRAL, HAPPY, WORRIED, CURIOUS, SLEEPY, YAWNING, SURPRISED }
    private final String[] idle = {
        "Mistakes can earn XP!",
        "Ready for another card?",
        "One review is a win.",
        "Let's learn together!"
    };
    private int idleIndex = 0;

    public CatMascot() {
        setAlignment(Pos.CENTER_RIGHT);
        setSpacing(8);

        bubble.getStyleClass().add("speech-bubble");
        bubble.setWrapText(true);
        bubble.setMaxWidth(200);

        QuadCurve tailStroke = new QuadCurve(81, 122, 112, 145, 105, 107);
        tailStroke.setFill(null);
        tailStroke.setStroke(new LinearGradient(0, 0, 0.8, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFF9C5")),
            new Stop(0.55, Color.web("#F5E38A")),
            new Stop(1, Color.web("#D8B85A"))));
        tailStroke.setStrokeWidth(12);
        tailStroke.setStrokeLineCap(StrokeLineCap.ROUND);
        QuadCurve tailHighlight = new QuadCurve(82, 120, 109, 141, 104, 110);
        tailHighlight.setFill(null);
        tailHighlight.setStroke(Color.WHITE.deriveColor(0, 1, 1, 0.45));
        tailHighlight.setStrokeWidth(2.2);
        tailHighlight.setStrokeLineCap(StrokeLineCap.ROUND);
        Group tail = new Group(tailStroke, tailHighlight);

        Ellipse body = new Ellipse(60, 117, 29, 34);
        body.setFill(furGradient());
        body.setStroke(NAVY);
        body.setStrokeWidth(3);

        belly.setFill(new RadialGradient(0, 0, 0.32, 0.18, 0.9, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.WHITE),
            new Stop(0.72, Color.web("#FFFBE4")),
            new Stop(1, Color.web("#E9D995"))));

        Ellipse pawL = new Ellipse(42, 145, 14, 8);
        Ellipse pawR = new Ellipse(78, 145, 14, 8);
        pawL.setFill(furGradient());
        pawR.setFill(furGradient());
        pawL.setStroke(NAVY);
        pawR.setStroke(NAVY);
        pawL.setStrokeWidth(3);
        pawR.setStrokeWidth(3);
        Ellipse pawHighlightL = new Ellipse(38, 142, 5, 2.2);
        Ellipse pawHighlightR = new Ellipse(74, 142, 5, 2.2);
        pawHighlightL.setFill(Color.WHITE.deriveColor(0, 1, 1, 0.52));
        pawHighlightR.setFill(Color.WHITE.deriveColor(0, 1, 1, 0.52));

        Polygon earL = ear("#FFF3A6", 18, 42, 26, 6, 54, 26);
        Polygon earR = ear("#FFF3A6", 102, 42, 94, 6, 66, 26);
        Polygon innerL = new Polygon(27, 32, 31, 16, 43, 26);
        Polygon innerR = new Polygon(93, 32, 89, 16, 77, 26);
        innerL.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFD0D2")), new Stop(1, Color.web("#E97991"))));
        innerR.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFD0D2")), new Stop(1, Color.web("#E97991"))));

        Ellipse head = new Ellipse(60, 60, 46, 38);
        head.setFill(new RadialGradient(0, 0, 0.3, 0.2, 0.88, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFFDE0")),
            new Stop(0.48, Color.web("#FFF3A6")),
            new Stop(0.84, Color.web("#F3D76F")),
            new Stop(1, Color.web("#D5AD4E"))));
        head.setStroke(NAVY);
        head.setStrokeWidth(3.2);

        Ellipse highlight = new Ellipse(48, 41, 22, 7);
        highlight.setFill(Color.WHITE.deriveColor(0, 1, 1, 0.48));

        cheekL.setFill(new RadialGradient(0, 0, 0.35, 0.32, 0.9, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#F49AA9", 0.82)),
            new Stop(1, Color.web("#F49AA9", 0.18))));
        cheekR.setFill(new RadialGradient(0, 0, 0.35, 0.32, 0.9, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#F49AA9", 0.82)),
            new Stop(1, Color.web("#F49AA9", 0.18))));

        Polygon nose = new Polygon(56, 67, 64, 67, 60, 72);
        nose.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFAAC0")), new Stop(1, Color.web("#E76182"))));

        Group torso = new Group(pawL, pawR, body, belly, pawHighlightL, pawHighlightR);
        QuadCurve collar = new QuadCurve(43, 94, 60, 104, 77, 94);
        collar.setFill(null);
        collar.setStroke(Color.web("#28CBB8"));
        collar.setStrokeWidth(4.5);
        collar.setStrokeLineCap(StrokeLineCap.ROUND);
        Circle bell = new Circle(60, 102, 4.5);
        bell.setFill(new RadialGradient(0, 0, 0.3, 0.25, 0.9, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#F4FFD2")), new Stop(1, Color.web("#A4D97E"))));
        bell.setStroke(NAVY);
        bell.setStrokeWidth(1.5);
        cat.getChildren().addAll(
            tail, torso,
            earL, earR, innerL, innerR, head, highlight, collar, bell,
            cheekL, cheekR, leftEye, rightEye, nose, mouthL, mouthR,
            whisker(24, 66, 6, 62), whisker(24, 72, 6, 74),
            whisker(96, 66, 114, 62), whisker(96, 72, 114, 74), pointLeft, pointRight);
        pointLeft.setVisible(false);
        pointRight.setVisible(false);
        cat.setEffect(new DropShadow(18, 2, 8, Color.web("#14213D", 0.23)));

        Rectangle boxBody = new Rectangle(17, 103, 86, 49);
        boxBody.setArcWidth(8);
        boxBody.setArcHeight(8);
        boxBody.setFill(new LinearGradient(0, 0, 0.9, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFD08B")),
            new Stop(0.52, Color.web("#F5AE65")),
            new Stop(1, Color.web("#D98243"))));
        boxBody.setStroke(NAVY);
        boxBody.setStrokeWidth(3);

        Polygon leftFlap = new Polygon(17, 106, 57, 118, 60, 106);
        Polygon rightFlap = new Polygon(60, 106, 103, 106, 63, 119);
        leftFlap.setFill(new LinearGradient(0, 0, 0.8, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFE0AA")), new Stop(1, Color.web("#E9A25C"))));
        rightFlap.setFill(new LinearGradient(0, 0, 0.8, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFE0AA")), new Stop(1, Color.web("#E9A25C"))));
        leftFlap.setStroke(NAVY);
        rightFlap.setStroke(NAVY);
        boxBack.getChildren().addAll(boxBody, leftFlap, rightFlap);
        boxBack.setEffect(new DropShadow(12, 1, 5, Color.web("#14213D", 0.18)));

        Polygon boxFrontPanel = new Polygon(17, 115, 60, 127, 103, 115, 103, 152, 17, 152);
        boxFrontPanel.setFill(new LinearGradient(0, 0, 0.92, 0.88, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFD08B")),
            new Stop(0.55, Color.web("#F5AE65")),
            new Stop(1, Color.web("#D98243"))));
        boxFrontPanel.setStroke(NAVY);
        boxFrontPanel.setStrokeWidth(3);
        Polygon boxSeam = new Polygon(57, 124, 63, 126, 63, 152, 57, 152);
        boxSeam.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFE6B7")), new Stop(1, Color.web("#E8A15B"))));
        Line boxEdgeHighlight = new Line(20, 120, 20, 147);
        boxEdgeHighlight.setStroke(Color.WHITE.deriveColor(0, 1, 1, 0.52));
        boxEdgeHighlight.setStrokeWidth(2);
        boxFront.getChildren().addAll(boxFrontPanel, boxEdgeHighlight, boxSeam);
        boxFront.setEffect(new DropShadow(12, 1, 5, Color.web("#14213D", 0.18)));

        Polygon leftSparkle = sparkle(11);
        leftSparkle.setTranslateX(14);
        leftSparkle.setTranslateY(51);
        Polygon rightSparkle = sparkle(9);
        rightSparkle.setTranslateX(106);
        rightSparkle.setTranslateY(41);
        sparkleEffects.getChildren().addAll(leftSparkle, rightSparkle);
        sparkleEffects.setVisible(false);

        Polygon sweatDrop = new Polygon(103, 34, 109, 43, 108, 49, 103, 52, 99, 48, 99, 43);
        sweatDrop.setFill(Color.web("#76D9EA"));
        sweatDrop.setStroke(NAVY);
        sweatDrop.setStrokeWidth(1.5);
        missEffects.getChildren().add(sweatDrop);
        missEffects.setVisible(false);
        heartLeft.setTranslateX(28);
        heartLeft.setTranslateY(58);
        heartCenter.setTranslateX(58);
        heartCenter.setTranslateY(31);
        heartRight.setTranslateX(88);
        heartRight.setTranslateY(54);
        loveEffects.getChildren().addAll(heartLeft, heartCenter, heartRight);
        loveEffects.setVisible(false);
        sleepyLabel.getStyleClass().add("sleepy");
        sleepyLabel.setLayoutX(77);
        sleepyLabel.setLayoutY(8);
        sleepyLabel.setManaged(false);
        sleepyLabel.setVisible(false);

        holder = new Pane(boxBack, cat, boxFront, sparkleEffects, missEffects, sleepyLabel, loveEffects);
        holder.setPrefSize(120, 160);
        holder.setMinSize(120, 160);
        getChildren().addAll(bubble, holder);
        yawnMouth.setFill(NAVY);
        yawnTongue.setFill(Color.web("#F49AA9"));
        yawnMouth.setVisible(false);
        yawnTongue.setVisible(false);
        cat.getChildren().addAll(yawnMouth, yawnTongue);
        cat.getChildren().add(costumeLayer);
        broomLayer.getChildren().setAll(broomArtwork());
        broomLayer.setVisible(false);
        cat.getChildren().add(0, broomLayer);
        cat.setTranslateY(18);
        cat.setScaleX(0.84);
        cat.setScaleY(0.84);

        tailWag = new RotateTransition(Duration.millis(380), tail);
        tailWag.setFromAngle(-8);
        tailWag.setToAngle(10);
        tailWag.setAutoReverse(true);
        tailWag.setCycleCount(Animation.INDEFINITE);
        tailWag.play();

        ScaleTransition breathe = new ScaleTransition(Duration.seconds(1.7), torso);
        breathe.setFromY(1);
        breathe.setToY(1.035);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Animation.INDEFINITE);
        breathe.setInterpolator(Interpolator.EASE_BOTH);
        breathe.play();

        // gentle bobbing, always on
        bob.setNode(cat);
        bob.setByY(-6);
        bob.setAutoReverse(true);
        bob.setCycleCount(Animation.INDEFINITE);
        bob.setInterpolator(Interpolator.EASE_BOTH);
        bob.play();

        // blink every few seconds
        blink = new Timeline(
            new KeyFrame(Duration.seconds(3.2),
                new KeyValue(leftEye.scaleYProperty(), 1), new KeyValue(rightEye.scaleYProperty(), 1)),
            new KeyFrame(Duration.seconds(3.3),
                new KeyValue(leftEye.scaleYProperty(), 0.1), new KeyValue(rightEye.scaleYProperty(), 0.1)),
            new KeyFrame(Duration.seconds(3.4),
                new KeyValue(leftEye.scaleYProperty(), 1), new KeyValue(rightEye.scaleYProperty(), 1)));
        blink.setCycleCount(Animation.INDEFINITE);
        blink.play();

        sceneProperty().addListener((obs, oldScene, scene) -> {
            if (oldScene != null) {
                oldScene.removeEventFilter(MouseEvent.MOUSE_MOVED, mouseMovedHandler);
                oldScene.removeEventFilter(MouseEvent.MOUSE_PRESSED, mouseActivityHandler);
                oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, keyActivityHandler);
            }
            if (scene != null) {
                scene.addEventFilter(MouseEvent.MOUSE_MOVED, mouseMovedHandler);
                scene.addEventFilter(MouseEvent.MOUSE_PRESSED, mouseActivityHandler);
                scene.addEventFilter(KeyEvent.KEY_PRESSED, keyActivityHandler);
            }
        });
        idleTimer.setOnFinished(e -> sleep());
        yawnTimer.setOnFinished(e -> {
            if (!sleeping) doYawn();
        });
        expressionTimer.setOnFinished(e -> setExpression(Expression.NEUTRAL));
        missEffectTimer.setOnFinished(e -> {
            FadeTransition fade = new FadeTransition(Duration.millis(180), missEffects);
            fade.setToValue(0);
            fade.setOnFinished(done -> missEffects.setVisible(false));
            fade.play();
        });
        resetIdleTimer();

        // click: squish + soft mew + new line
        cat.setCursor(Cursor.HAND);
        cat.setOnMouseClicked(e -> {
            reactToPet();
            say(idle[idleIndex++ % idle.length]);
        });
    }

    /** Keep Schrödinger in the box until the notebook has its first mistake. */
    public void setHasMistakes(boolean hasMistakes) {
        if (this.hasMistakes == hasMistakes) return;
        this.hasMistakes = hasMistakes;
        bob.stop();
        if (hop != null) hop.stop();
        if (boxTransition != null) boxTransition.stop();
        boxBack.setVisible(true);
        boxFront.setVisible(true);

        if (hasMistakes) {
            boxBack.setOpacity(1);
            boxFront.setOpacity(1);
            cat.setTranslateY(18);
            cat.setScaleX(0.84);
            cat.setScaleY(0.84);
            boxTransition = new Timeline(new KeyFrame(Duration.millis(520),
                new KeyValue(cat.opacityProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(cat.translateYProperty(), 0, Interpolator.EASE_OUT),
                new KeyValue(cat.scaleXProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(cat.scaleYProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(boxBack.opacityProperty(), 0, Interpolator.EASE_BOTH),
                new KeyValue(boxFront.opacityProperty(), 0, Interpolator.EASE_BOTH)));
            boxTransition.setOnFinished(e -> {
                boxBack.setVisible(false);
                boxFront.setVisible(false);
                bob.playFromStart();
            });
        } else {
            boxBack.setOpacity(0);
            boxFront.setOpacity(0);
            cat.setTranslateY(0);
            cat.setScaleX(1);
            cat.setScaleY(1);
            boxTransition = new Timeline(new KeyFrame(Duration.millis(420),
                new KeyValue(cat.translateYProperty(), 18, Interpolator.EASE_BOTH),
                new KeyValue(cat.scaleXProperty(), 0.84, Interpolator.EASE_BOTH),
                new KeyValue(cat.scaleYProperty(), 0.84, Interpolator.EASE_BOTH),
                new KeyValue(boxBack.opacityProperty(), 1, Interpolator.EASE_BOTH),
                new KeyValue(boxFront.opacityProperty(), 1, Interpolator.EASE_BOTH)));
            boxTransition.setOnFinished(e -> bob.playFromStart());
        }
        boxTransition.play();
    }

    /** Show only the box and let it gently rattle before the welcome reveal. */
    public void prepareForWelcome() {
        hasMistakes = false;
        bob.stop();
        if (hop != null) hop.stop();
        if (boxTransition != null) boxTransition.stop();
        welcomeBoxAction = null;
        boxBack.setOnMouseClicked(null);
        boxFront.setOnMouseClicked(null);
        boxBack.setCursor(Cursor.DEFAULT);
        boxFront.setCursor(Cursor.DEFAULT);
        holder.setScaleX(1.18);
        holder.setScaleY(1.18);

        bubble.setVisible(false);
        bubble.setManaged(false);
        cat.setOpacity(0);
        cat.setTranslateY(18);
        cat.setScaleX(0.84);
        cat.setScaleY(0.84);
        boxBack.setVisible(true);
        boxFront.setVisible(true);
        boxBack.setOpacity(1);
        boxFront.setOpacity(1);
        boxBack.setTranslateX(0);
        boxFront.setTranslateX(0);

        boxTransition = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(boxBack.translateXProperty(), 0),
                new KeyValue(boxFront.translateXProperty(), 0)),
            new KeyFrame(Duration.millis(110),
                new KeyValue(boxBack.translateXProperty(), -3),
                new KeyValue(boxFront.translateXProperty(), -3)),
            new KeyFrame(Duration.millis(220),
                new KeyValue(boxBack.translateXProperty(), 3),
                new KeyValue(boxFront.translateXProperty(), 3)),
            new KeyFrame(Duration.millis(330),
                new KeyValue(boxBack.translateXProperty(), -2),
                new KeyValue(boxFront.translateXProperty(), -2)),
            new KeyFrame(Duration.millis(440),
                new KeyValue(boxBack.translateXProperty(), 0),
                new KeyValue(boxFront.translateXProperty(), 0)));
        boxTransition.setCycleCount(4);
        boxTransition.setOnFinished(event -> {
            boxBack.setTranslateX(0);
            boxFront.setTranslateX(0);
        });
        boxTransition.play();
        SoundManager.tapTap();
    }

    /** Run the welcome reveal only when the user clicks the box. */
    public void setWelcomeBoxAction(Runnable action) {
        welcomeBoxAction = action;
        boxBack.setCursor(Cursor.HAND);
        boxFront.setCursor(Cursor.HAND);
        boxBack.setOnMouseClicked(this::handleWelcomeBoxClick);
        boxFront.setOnMouseClicked(this::handleWelcomeBoxClick);
    }

    private void handleWelcomeBoxClick(MouseEvent event) {
        if (welcomeBoxAction == null) return;
        Runnable action = welcomeBoxAction;
        welcomeBoxAction = null;
        boxBack.setOnMouseClicked(null);
        boxFront.setOnMouseClicked(null);
        boxBack.setCursor(Cursor.DEFAULT);
        boxFront.setCursor(Cursor.DEFAULT);
        event.consume();
        action.run();
    }

    /** Reveal Schrödinger from the box with a surprised, happy greeting. */
    public void revealForWelcome() {
        if (boxTransition != null) boxTransition.stop();
        boxBack.setTranslateX(0);
        boxFront.setTranslateX(0);
        bubble.setManaged(true);
        bubble.setVisible(true);
        setHasMistakes(true);
        showExpression(Expression.SURPRISED, Duration.seconds(1.4));
        say("Meow! Ready to learn?");
        SoundManager.mew();
    }

    /** Give the full-body mascot a quick hop after an XP reward. */
    public void jump() {
        if (!hasMistakes) return;
        wake();
        if (boxTransition != null && boxTransition.getStatus() == Animation.Status.RUNNING) {
            PauseTransition waitForReveal = new PauseTransition(Duration.millis(540));
            waitForReveal.setOnFinished(e -> jump());
            waitForReveal.play();
            return;
        }
        bob.stop();
        if (hop != null) hop.stop();
        cat.setTranslateY(0);
        hop = new TranslateTransition(Duration.millis(190), cat);
        hop.setByY(-24);
        hop.setAutoReverse(true);
        hop.setCycleCount(2);
        hop.setInterpolator(Interpolator.EASE_OUT);
        hop.setOnFinished(e -> bob.playFromStart());
        hop.play();
    }

    /** Celebrate a review win with a hop, twinkling stars and a slight 3D turn. */
    public void celebrate() {
        jump();
        if (!hasMistakes) return;
        showExpression(Expression.HAPPY, Duration.seconds(1.6));

        sparkleEffects.setVisible(true);
        sparkleEffects.setOpacity(0);
        sparkleEffects.setScaleX(0.45);
        sparkleEffects.setScaleY(0.45);
        FadeTransition fade = new FadeTransition(Duration.millis(260), sparkleEffects);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setAutoReverse(true);
        fade.setCycleCount(2);
        ScaleTransition burst = new ScaleTransition(Duration.millis(260), sparkleEffects);
        burst.setFromX(0.45);
        burst.setFromY(0.45);
        burst.setToX(1.2);
        burst.setToY(1.2);
        burst.setAutoReverse(true);
        burst.setCycleCount(2);
        ParallelTransition sparkle = new ParallelTransition(fade, burst);
        sparkle.setOnFinished(e -> sparkleEffects.setVisible(false));
        sparkle.play();

        RotateTransition turn = new RotateTransition(Duration.millis(300), cat);
        turn.setAxis(Rotate.Y_AXIS);
        turn.setFromAngle(0);
        turn.setToAngle(14);
        turn.setAutoReverse(true);
        turn.setCycleCount(2);
        turn.play();
    }

    /** A soft visual pulse and low-volume purr for a saved note or correct answer. */
    public void purr() {
        wake();
        showExpression(Expression.HAPPY, Duration.seconds(1.8));
        ScaleTransition pulse = new ScaleTransition(Duration.millis(145), belly);
        pulse.setFromY(1);
        pulse.setToY(1.055);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(4);
        pulse.setInterpolator(Interpolator.EASE_BOTH);
        pulse.play();
        SoundManager.purr();
    }

    /** React to a friendly click with a squish, happy eyes, and a quiet purr. */
    public void reactToPet() {
        wake();
        showExpression(Expression.HAPPY, Duration.seconds(1.8));
        ScaleTransition squish = new ScaleTransition(Duration.millis(140), cat);
        squish.setToX(1.1);
        squish.setToY(0.9);
        squish.setAutoReverse(true);
        squish.setCycleCount(2);
        squish.play();
        ScaleTransition pulse = new ScaleTransition(Duration.millis(145), belly);
        pulse.setFromY(1);
        pulse.setToY(1.055);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(4);
        pulse.play();
        if (loveReaction != null) loveReaction.stop();
        loveEffects.setVisible(true);
        loveReaction = new ParallelTransition(
            heartAnimation(heartLeft, 0, 58),
            heartAnimation(heartCenter, 110, 31),
            heartAnimation(heartRight, 220, 54));
        loveReaction.setOnFinished(e -> loveEffects.setVisible(false));
        loveReaction.playFromStart();
        SoundManager.purr();
    }

    /** A small curious tilt when the user flips a review card. */
    public void reactToFlip() {
        if (!hasMistakes) return;
        wake();
        showExpression(Expression.CURIOUS, Duration.seconds(1.1));
        if (reactionTilt != null) reactionTilt.stop();
        reactionTilt = new RotateTransition(Duration.millis(170), cat);
        reactionTilt.setAxis(Rotate.Z_AXIS);
        reactionTilt.setFromAngle(0);
        reactionTilt.setToAngle(4);
        reactionTilt.setAutoReverse(true);
        reactionTilt.setCycleCount(2);
        reactionTilt.play();
    }

    /** Point toward the currently highlighted component during the user guide. */
    public void pointToward(boolean targetIsLeft) {
        pointLeft.setVisible(targetIsLeft);
        pointRight.setVisible(!targetIsLeft);
        showExpression(Expression.CURIOUS, Duration.seconds(1.1));
    }

    public void stopPointing() {
        pointLeft.setVisible(false);
        pointRight.setVisible(false);
        setExpression(Expression.NEUTRAL);
    }

    public void reactToSurprise() {
        wake();
        showExpression(Expression.SURPRISED, Duration.seconds(1.2));
        jump();
        SoundManager.pop();
    }

    public void reactToOops() {
        if (!hasMistakes) setHasMistakes(true);
        wake();
        reactToMiss();
        SoundManager.soft();
    }

    public void wink() {
        wake();
        showExpression(Expression.HAPPY, Duration.seconds(1.8));
        leftEye.setScaleY(0.08);
        PauseTransition reopen = new PauseTransition(Duration.millis(380));
        reopen.setOnFinished(e -> leftEye.setScaleY(0.62));
        reopen.play();
        SoundManager.mew();
    }

    public void yawn() {
        wake();
        doYawn();
    }

    private void doYawn() {
        showExpression(Expression.YAWNING, Duration.seconds(1.7));
        say("*yawn*... quiet in here.");
        ScaleTransition open = new ScaleTransition(Duration.millis(320), yawnMouth);
        open.setFromY(0.35);
        open.setToY(1);
        open.setAutoReverse(true);
        open.setCycleCount(2);
        open.play();
        SoundManager.yawn();
    }

    public void previewSleep() {
        idleTimer.stop();
        yawnTimer.stop();
        sleep();
        say("Zzz... cozy.");
    }

    public void wakeUp() {
        wake();
    }

    public void setVerticalSpeechLayout() {
        holder.setMaxSize(120, 160);
        VBox vertical = new VBox(10, bubble, holder);
        vertical.setAlignment(Pos.CENTER);
        getChildren().clear();
        getChildren().setAll(vertical);
        setAlignment(Pos.CENTER);
    }

    public void setSpeechBubbleMaxWidth(double maxWidth) {
        bubble.setMaxWidth(maxWidth);
    }

    public void setCostume(Costume next) {
        if (costumeAnimation != null) costumeAnimation.stop();
        costume = next;
        activeCostume = costumeArtwork(next);
        costumeLayer.getChildren().setAll(activeCostume);
        broomLayer.setVisible(next == Costume.CHAT);
        broomLayer.setOpacity(1);
    }

    public void transformTo(Costume next) {
        if (costumeAnimation != null) {
            costumeAnimation.stop();
            setCostume(costume);
        }

        Costume previousMode = costume;
        Group previous = activeCostume;
        Group incoming = costumeArtwork(next);
        incoming.setOpacity(0);
        incoming.setScaleX(0.72);
        incoming.setScaleY(0.72);
        costumeLayer.getChildren().add(incoming);

        FadeTransition reveal = new FadeTransition(Duration.millis(240), incoming);
        reveal.setToValue(1);
        ScaleTransition popIn = new ScaleTransition(Duration.millis(260), incoming);
        popIn.setToX(1);
        popIn.setToY(1);
        popIn.setInterpolator(Interpolator.EASE_OUT);
        ScaleTransition squish = new ScaleTransition(Duration.millis(150), cat);
        squish.setByX(0.08);
        squish.setByY(-0.11);
        squish.setAutoReverse(true);
        squish.setCycleCount(2);
        squish.setInterpolator(Interpolator.EASE_BOTH);

        costumeAnimation = new ParallelTransition(reveal, popIn, squish);
        if (previous != null) {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(150), previous);
            fadeOut.setToValue(0);
            costumeAnimation.getChildren().add(fadeOut);
        }
        boolean showBroom = next == Costume.CHAT;
        boolean wasRiding = previousMode == Costume.CHAT;
        if (showBroom && !wasRiding) {
            broomLayer.setVisible(true);
            broomLayer.setOpacity(0);
            FadeTransition broomReveal = new FadeTransition(Duration.millis(260), broomLayer);
            broomReveal.setToValue(1);
            costumeAnimation.getChildren().add(broomReveal);
        } else if (!showBroom && wasRiding) {
            FadeTransition broomHide = new FadeTransition(Duration.millis(150), broomLayer);
            broomHide.setToValue(0);
            costumeAnimation.getChildren().add(broomHide);
        }
        costume = next;
        costumeAnimation.setOnFinished(event -> {
            if (previous != null) costumeLayer.getChildren().remove(previous);
            activeCostume = incoming;
            broomLayer.setVisible(showBroom);
            broomLayer.setOpacity(1);
            costumeAnimation = null;
        });
        costumeAnimation.playFromStart();
        SoundManager.pop();
    }

    private static Group costumeArtwork(Costume costume) {
        return switch (costume) {
            case NOTEBOOK -> notebookCostume();
            case REVIEW -> reviewCostume();
            case CHAT -> chatCostume();
            case RECALL -> recallCostume();
            case GUIDE -> guideCostume();
        };
    }

    private static Group notebookCostume() {
        Line pencil = new Line(94, 36, 102, 20);
        pencil.setStroke(Color.web("#28CBB8"));
        pencil.setStrokeWidth(5);
        pencil.setStrokeLineCap(StrokeLineCap.ROUND);
        Line pencilTip = new Line(102, 20, 104, 16);
        pencilTip.setStroke(Color.web("#D98243"));
        pencilTip.setStrokeWidth(3);
        Line pencilEraser = new Line(93, 38, 95, 34);
        pencilEraser.setStroke(Color.web("#E97991"));
        pencilEraser.setStrokeWidth(4);
        Polygon leftPage = new Polygon(78, 108, 86, 110, 86, 123, 78, 121);
        leftPage.setFill(Color.web("#FFFBE4"));
        leftPage.setStroke(Color.web("#087F83"));
        Polygon rightPage = new Polygon(87, 110, 95, 108, 95, 121, 87, 123);
        rightPage.setFill(Color.web("#E7FFF6"));
        rightPage.setStroke(Color.web("#087F83"));
        Line bookSpine = new Line(86.5, 110, 86.5, 123);
        bookSpine.setStroke(Color.web("#D5A63A"));
        return new Group(pencil, pencilTip, pencilEraser, leftPage, rightPage, bookSpine);
    }

    private static Group reviewCostume() {
        Polygon cap = new Polygon(38, 25, 60, 9, 82, 25, 60, 31);
        cap.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#34446D")), new Stop(1, Color.web("#14213D"))));
        cap.setStroke(Color.web("#D5A63A"));
        cap.setStrokeWidth(1.8);
        Ellipse capBand = new Ellipse(60, 28, 23, 4);
        capBand.setFill(Color.web("#D5A63A"));
        Line tassel = new Line(60, 11, 72, 22);
        tassel.setStroke(Color.web("#D5A63A"));
        tassel.setStrokeWidth(2);
        Circle tasselEnd = new Circle(72, 23, 2.5, Color.web("#D5A63A"));
        Ellipse leftLens = new Ellipse(42, 58, 8, 9);
        Ellipse rightLens = new Ellipse(78, 58, 8, 9);
        for (Ellipse lens : new Ellipse[] {leftLens, rightLens}) {
            lens.setFill(Color.TRANSPARENT);
            lens.setStroke(Color.web("#D5A63A"));
            lens.setStrokeWidth(1.8);
        }
        Line bridge = new Line(50, 57, 70, 57);
        bridge.setStroke(Color.web("#D5A63A"));
        bridge.setStrokeWidth(1.8);
        return new Group(cap, capBand, tassel, tasselEnd, leftLens, rightLens, bridge);
    }

    private static Group chatCostume() {
        Polygon hat = new Polygon(43, 30, 60, 3, 78, 30);
        hat.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#9D8ADE")), new Stop(1, Color.web("#55428F"))));
        hat.setStroke(Color.web("#14213D"));
        hat.setStrokeWidth(2);
        Ellipse brim = new Ellipse(60, 30, 29, 5);
        brim.setFill(Color.web("#4F3B87"));
        brim.setStroke(Color.web("#14213D"));
        brim.setStrokeWidth(2);
        Line hatBand = new Line(47, 29, 73, 29);
        hatBand.setStroke(Color.web("#F3D76F"));
        hatBand.setStrokeWidth(3);

        Polygon hatStar = new Polygon(
            60, 11, 62, 16, 67, 16, 63, 19, 65, 24,
            60, 21, 55, 24, 57, 19, 53, 16, 58, 16);
        hatStar.setFill(Color.web("#FFE889"));
        hatStar.setStroke(Color.web("#D5A63A"));
        hatStar.setStrokeWidth(0.8);

        Polygon leftCape = new Polygon(40, 94, 51, 98, 55, 112, 49, 129, 39, 120);
        leftCape.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#9D8ADE")), new Stop(1, Color.web("#55428F"))));
        leftCape.setStroke(Color.web("#14213D"));
        leftCape.setStrokeWidth(1.6);
        Polygon rightCape = new Polygon(80, 94, 69, 98, 65, 112, 71, 129, 81, 120);
        rightCape.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#8D78CC")), new Stop(1, Color.web("#49377F"))));
        rightCape.setStroke(Color.web("#14213D"));
        rightCape.setStrokeWidth(1.6);
        Polygon collar = new Polygon(50, 95, 60, 103, 70, 95, 66, 108, 54, 108);
        collar.setFill(Color.web("#28CBB8"));
        collar.setStroke(Color.web("#14213D"));
        collar.setStrokeWidth(1.3);
        Circle clasp = new Circle(60, 106, 3.5, Color.web("#FFE889"));
        clasp.setStroke(Color.web("#D5A63A"));
        clasp.setStrokeWidth(1);
        return new Group(leftCape, rightCape, collar, clasp, hat, brim, hatBand, hatStar);
    }

    private static Group recallCostume() {
        Ellipse capCrown = new Ellipse(60, 20, 13, 9);
        capCrown.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#7CE3C5")), new Stop(1, Color.web("#087F83"))));
        capCrown.setStroke(Color.web("#14213D"));
        capCrown.setStrokeWidth(1.5);
        Ellipse capBrim = new Ellipse(60, 26, 22, 4);
        capBrim.setFill(Color.web("#D5A63A"));
        Circle capButton = new Circle(60, 12, 2.5, Color.web("#FFF3A6"));
        Circle lens = new Circle(91, 96, 10, Color.web("#EAFBFF", 0.4));
        lens.setStroke(Color.web("#087F83"));
        lens.setStrokeWidth(3);
        Line magnifierHandle = new Line(98, 103, 107, 112);
        magnifierHandle.setStroke(Color.web("#D5A63A"));
        magnifierHandle.setStrokeWidth(4);
        magnifierHandle.setStrokeLineCap(StrokeLineCap.ROUND);
        return new Group(capCrown, capBrim, capButton, lens, magnifierHandle);
    }

    private static Group guideCostume() {
        Ellipse capCrown = new Ellipse(60, 20, 15, 9);
        capCrown.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#7CE3C5")), new Stop(1, Color.web("#087F83"))));
        capCrown.setStroke(Color.web("#14213D"));
        capCrown.setStrokeWidth(1.5);
        Ellipse capBrim = new Ellipse(60, 26, 23, 4);
        capBrim.setFill(Color.web("#087F83"));
        capBrim.setStroke(Color.web("#D5A63A"));
        capBrim.setStrokeWidth(1.5);

        Line sashOutline = new Line(47, 96, 73, 139);
        sashOutline.setStroke(Color.web("#087F83"));
        sashOutline.setStrokeWidth(9);
        sashOutline.setStrokeLineCap(StrokeLineCap.ROUND);
        Line sash = new Line(47, 96, 73, 139);
        sash.setStroke(Color.web("#F3D76F"));
        sash.setStrokeWidth(5);
        sash.setStrokeLineCap(StrokeLineCap.ROUND);

        Polygon starBadge = new Polygon(
            69, 108, 71, 113, 77, 113, 72, 117, 74, 123,
            69, 119, 64, 123, 66, 117, 61, 113, 67, 113);
        starBadge.setFill(Color.web("#FFE889"));
        starBadge.setStroke(Color.web("#14213D"));
        starBadge.setStrokeWidth(1);

        Rectangle map = new Rectangle(80, 106, 13, 19);
        map.setArcWidth(3);
        map.setArcHeight(3);
        map.setFill(Color.web("#FFFBE4"));
        map.setStroke(Color.web("#087F83"));
        map.setStrokeWidth(1.5);
        Line mapFold = new Line(86.5, 107, 86.5, 124);
        mapFold.setStroke(Color.web("#D5A63A"));
        mapFold.setStrokeWidth(1);
        return new Group(capCrown, capBrim, sashOutline, sash, map, mapFold, starBadge);
    }

    private static Group broomArtwork() {
        Polygon bristles = new Polygon(18, 146, 7, 139, 1, 154, 17, 158);
        bristles.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#F3D76F")), new Stop(1, Color.web("#D98243"))));
        bristles.setStroke(Color.web("#14213D"));
        bristles.setStrokeWidth(1.7);
        Line handle = new Line(13, 149, 109, 136);
        handle.setStroke(Color.web("#8C5A32"));
        handle.setStrokeWidth(5);
        handle.setStrokeLineCap(StrokeLineCap.ROUND);
        Line handleHighlight = new Line(17, 147, 104, 135);
        handleHighlight.setStroke(Color.web("#D5A16B"));
        handleHighlight.setStrokeWidth(1.4);
        handleHighlight.setStrokeLineCap(StrokeLineCap.ROUND);
        Line binding = new Line(14, 144, 18, 151);
        binding.setStroke(Color.web("#087F83"));
        binding.setStrokeWidth(3);
        return new Group(handle, handleHighlight, bristles, binding);
    }

    /** A quick sweat-and-wobble reaction when a review answer is missed. */
    public void reactToMiss() {
        if (!hasMistakes) return;
        wake();
        showExpression(Expression.WORRIED, Duration.seconds(1.4));
        if (missReaction != null) missReaction.stop();
        missEffects.setVisible(true);
        missEffects.setOpacity(0);
        FadeTransition appear = new FadeTransition(Duration.millis(150), missEffects);
        appear.setFromValue(0);
        appear.setToValue(1);
        appear.play();

        bob.stop();
        missReaction = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(cat.translateXProperty(), 0)),
            new KeyFrame(Duration.millis(70), new KeyValue(cat.translateXProperty(), -5)),
            new KeyFrame(Duration.millis(140), new KeyValue(cat.translateXProperty(), 5)),
            new KeyFrame(Duration.millis(210), new KeyValue(cat.translateXProperty(), -4)),
            new KeyFrame(Duration.millis(280), new KeyValue(cat.translateXProperty(), 4)),
            new KeyFrame(Duration.millis(360), new KeyValue(cat.translateXProperty(), 0)));
        missReaction.setOnFinished(e -> {
            if (!sleeping) bob.playFromStart();
        });
        missReaction.play();

        missEffectTimer.playFromStart();
    }

    /** Show a message in the speech bubble with a small pop-in. */
    public void say(String text) {
        bubble.setText(text);
        Anim.pop(bubble);
        FadeTransition ft = new FadeTransition(Duration.millis(200), bubble);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    private void onMouseMoved(MouseEvent event) {
        lookAt(event.getSceneX(), event.getSceneY());
        wake();
    }

    private void onActivity(MouseEvent event) {
        wake();
    }

    private void onKeyActivity(KeyEvent event) {
        wake();
    }

    private void resetIdleTimer() {
        idleTimer.playFromStart();
        yawnTimer.playFromStart();
    }

    private void sleep() {
        if (sleeping) return;
        sleeping = true;
        expressionTimer.stop();
        bob.setRate(0.35);
        blink.pause();
        setExpression(Expression.SLEEPY);
        tailWag.stop();
        sleepyLabel.setVisible(true);
    }

    private void wake() {
        resetIdleTimer();
        if (!sleeping) return;
        sleeping = false;
        bob.setRate(1);
        blink.play();
        showExpression(Expression.SURPRISED, Duration.millis(650));
        tailWag.play();
        sleepyLabel.setVisible(false);
    }

    private void showExpression(Expression expression, Duration duration) {
        expressionTimer.stop();
        setExpression(expression);
        if (duration != null) {
            expressionTimer.setDuration(duration);
            expressionTimer.playFromStart();
        }
    }

    private void setExpression(Expression expression) {
        double eyeScale = switch (expression) {
            case HAPPY -> 0.62;
            case WORRIED -> 1.04;
            case CURIOUS, SURPRISED -> 1.14;
            case SLEEPY, YAWNING -> 0.1;
            case NEUTRAL -> 1;
        };
        double mouthStartY = expression == Expression.WORRIED ? 74 : 72;
        double mouthControlY = switch (expression) {
            case HAPPY -> 84;
            case WORRIED -> 69;
            case CURIOUS, SURPRISED -> 77;
            case SLEEPY, YAWNING, NEUTRAL -> 80;
        };
        double mouthEndY = expression == Expression.WORRIED ? 80 : 75;
        leftEye.setScaleY(eyeScale);
        rightEye.setScaleY(eyeScale);
        mouthL.setStartY(mouthStartY);
        mouthR.setStartY(mouthStartY);
        mouthL.setControlY(mouthControlY);
        mouthR.setControlY(mouthControlY);
        mouthL.setEndY(mouthEndY);
        mouthR.setEndY(mouthEndY);
        boolean yawning = expression == Expression.YAWNING;
        mouthL.setVisible(!yawning);
        mouthR.setVisible(!yawning);
        yawnMouth.setVisible(yawning);
        yawnTongue.setVisible(yawning);
        double blush = expression == Expression.HAPPY ? 1
            : expression == Expression.WORRIED ? 0.9 : 0.7;
        cheekL.setOpacity(blush);
        cheekR.setOpacity(blush);
    }

    /** Slide both eyes a few pixels toward the mouse. */
    private void lookAt(double sceneX, double sceneY) {
        Point2D p = cat.sceneToLocal(sceneX, sceneY);
        if (p == null) return;
        double dx = p.getX() - 60;
        double dy = p.getY() - 58;
        double dist = Math.hypot(dx, dy);
        if (dist < 1) return;
        double k = Math.min(1.0, dist / 140.0);   // closer mouse = smaller move
        double tx = dx / dist * 3.5 * k;
        double ty = dy / dist * 3.0 * k;
        leftEye.setTranslateX(tx);
        leftEye.setTranslateY(ty);
        rightEye.setTranslateX(tx);
        rightEye.setTranslateY(ty);
    }

    private static Group eye(double cx) {
        Ellipse e = new Ellipse(cx, 58, 5, 7);
        e.setFill(new RadialGradient(0, 0, 0.28, 0.18, 0.9, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#34446D")),
            new Stop(0.55, NAVY),
            new Stop(1, Color.web("#070B18"))));
        Circle glint = new Circle(cx - 1.6, 55, 1.8, Color.WHITE);
        Circle glintSmall = new Circle(cx + 1.4, 59, 0.8, Color.web("#FFFFFF", 0.72));
        return new Group(e, glint, glintSmall);
    }

    private static RadialGradient furGradient() {
        return new RadialGradient(0, 0, 0.3, 0.2, 0.88, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFFDE0")),
            new Stop(0.48, Color.web("#FFF3A6")),
            new Stop(0.84, Color.web("#F3D76F")),
            new Stop(1, Color.web("#D5AD4E")));
    }

    private static SVGPath heart() {
        SVGPath heart = new SVGPath();
        heart.setContent("M 0 5 C -12 -3 -8 -12 0 -7 C 8 -12 12 -3 0 5 Z");
        heart.setFill(Color.web("#F47F98"));
        heart.setStroke(Color.web("#C95878"));
        heart.setStrokeWidth(0.8);
        return heart;
    }

    private static Timeline heartAnimation(SVGPath heart, double delayMillis, double startY) {
        double appearAt = delayMillis + 100;
        double finishAt = delayMillis + 760;
        return new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(heart.opacityProperty(), 0),
                new KeyValue(heart.translateYProperty(), startY),
                new KeyValue(heart.scaleXProperty(), 0.5),
                new KeyValue(heart.scaleYProperty(), 0.5)),
            new KeyFrame(Duration.millis(appearAt),
                new KeyValue(heart.opacityProperty(), 1),
                new KeyValue(heart.scaleXProperty(), 1),
                new KeyValue(heart.scaleYProperty(), 1)),
            new KeyFrame(Duration.millis(finishAt),
                new KeyValue(heart.opacityProperty(), 0),
                new KeyValue(heart.translateYProperty(), startY - 34),
                new KeyValue(heart.scaleXProperty(), 0.75),
                new KeyValue(heart.scaleYProperty(), 0.75)));
    }

    private static Group pointingArm(boolean right) {
        double shoulderX = right ? 86 : 34;
        double elbowX = right ? 99 : 21;
        double pawX = right ? 114 : 6;
        double pawY = 96;
        QuadCurve outline = new QuadCurve(shoulderX, 109, elbowX, 99, pawX, pawY);
        outline.setFill(null);
        outline.setStroke(NAVY);
        outline.setStrokeWidth(8);
        outline.setStrokeLineCap(StrokeLineCap.ROUND);
        QuadCurve fur = new QuadCurve(shoulderX, 109, elbowX, 99, pawX, pawY);
        fur.setFill(null);
        fur.setStroke(Color.web("#FFF0A0"));
        fur.setStrokeWidth(5);
        fur.setStrokeLineCap(StrokeLineCap.ROUND);
        Circle paw = new Circle(pawX, pawY, 4, Color.web("#FFF0A0"));
        paw.setStroke(NAVY);
        paw.setStrokeWidth(1.6);
        return new Group(outline, fur, paw);
    }

    private static Polygon ear(String fill, double... pts) {
        Polygon p = new Polygon(pts);
        Color fur = Color.web(fill);
        p.setFill(new RadialGradient(0, 0, 0.28, 0.2, 0.92, true, CycleMethod.NO_CYCLE,
            new Stop(0, fur.deriveColor(0, 1, 1.08, 1)),
            new Stop(0.7, fur),
            new Stop(1, fur.deriveColor(0, 1, 0.78, 1))));
        p.setStroke(NAVY);
        p.setStrokeWidth(3);
        p.setStrokeLineJoin(StrokeLineJoin.ROUND);
        return p;
    }

    private static Polygon sparkle(double size) {
        Polygon star = new Polygon(
            0, -size, size * 0.24, -size * 0.24, size, 0,
            size * 0.24, size * 0.24, 0, size,
            -size * 0.24, size * 0.24, -size, 0, -size * 0.24, -size * 0.24);
        star.setFill(Color.WHITE);
        return star;
    }

    private static QuadCurve mouth(double sx, double sy, double cx, double cy, double ex, double ey) {
        QuadCurve q = new QuadCurve(sx, sy, cx, cy, ex, ey);
        q.setFill(null);
        q.setStroke(NAVY);
        q.setStrokeWidth(2.6);
        q.setStrokeLineCap(StrokeLineCap.ROUND);
        return q;
    }

    private static Line whisker(double x1, double y1, double x2, double y2) {
        Line l = new Line(x1, y1, x2, y2);
        l.setStroke(NAVY);
        l.setStrokeWidth(2);
        l.setStrokeLineCap(StrokeLineCap.ROUND);
        return l;
    }
}
