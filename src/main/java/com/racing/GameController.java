package com.racing;

import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Affine;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class GameController extends Pane {

    private final Stage stage;
    private final Vehicle player1;
    private final Vehicle player2;

    private Group car1;
    private Group car2;

    private final Label countdown = new Label("3");
    private final Label hud = new Label();

    private final Set<KeyCode> keys = new HashSet<>();

    private final int totalLaps;

    private long lastTime;
    private long raceStartTime;
    private long countdownStart;

    private int lastCountdownNumber = Integer.MIN_VALUE;

    private boolean racing = false;
    private boolean raceFinished = false;
    private boolean paused = false;

    private final AnimationTimer timer;

    private final Button pauseButton = new Button("PAUSE");
    private StackPane pauseOverlay;

    private double player1StuckTime = 0;
    private double player2StuckTime = 0;

    private double player1SampleTime = 0;
    private double player2SampleTime = 0;

    private double player1LastX;
    private double player1LastY;

    private double player2LastX;
    private double player2LastY;

    private double player1WallSoundCooldown = 0;
    private double player2WallSoundCooldown = 0;
    private double carCollisionSoundCooldown = 0;

    private final double vehicleCollisionRadius = 16.5;

    private final double trackBoundary =
            TrackMap.ROAD_WIDTH / 2.0 - 2.0;

    private final Pane world = new Pane();
    private final Affine camera = new Affine();

    private final double screenWidth = 1400;
    private final double screenHeight = 900;

    private final double roadWidth = TrackMap.ROAD_WIDTH;

    private final double[] trackPoints;

    private final TrackMap trackMap;

    private final double startX = 450;
    private final double startY = 250;

    private final double[][] checkpoints = {
            {1250, 250},
            {1750, 550},
            {1100, 800},
            {1200, 1150},
            {500, 1300}
    };

    private final List<CheckpointLine> checkpointLines =
            new ArrayList<>();

    private CheckpointLine finishLine;

    private int player1NextCheckpoint = 0;
    private int player2NextCheckpoint = 0;

    // Last successfully crossed checkpoint.
    // -1 means the player has not crossed one yet.
    private int player1LastCheckpoint = -1;
    private int player2LastCheckpoint = -1;

    private int player1Laps = 0;
    private int player2Laps = 0;

    private double player1PreviousX;
    private double player1PreviousY;

    private double player2PreviousX;
    private double player2PreviousY;

    private boolean player1WasBraking = false;
    private boolean player2WasBraking = false;

    private final List<TrackObject> trackObjects =
            new ArrayList<>();

    private final List<Node> objectGraphics =
            new ArrayList<>();

    private final Random random = new Random();

    private int objectLap = 0;

    public GameController(
            Stage stage,
            String vehicle1,
            String vehicle2,
            int laps) {

        this.stage = stage;
        this.totalLaps = laps;

        player1 = createVehicle(vehicle1);
        player2 = createVehicle(vehicle2);

        trackMap = new TrackMap();
        trackPoints = trackMap.getTrackPoints();

        setPrefSize(screenWidth, screenHeight);
        setStyle("-fx-background-color: #397B43;");

        world.setPrefSize(
                TrackMap.MAP_WIDTH,
                TrackMap.MAP_HEIGHT
        );

        world.getTransforms().add(camera);

        getChildren().add(world);
        world.getChildren().add(trackMap);

        drawStartLine();
        drawCheckpoints();

        setupTrackObjects();
        setupCars();

        setupHUD();
        setupCountdown();

        setupControls();
        setupPauseButton();

        initializeStuckDetection();
        updateCamera();

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updateGame(now);
            }
        };

        countdownStart = System.nanoTime();

        timer.start();

        setFocusTraversable(true);
        requestFocus();
    }

    // ==========================================
    // CREATE VEHICLES
    // ==========================================

    private Vehicle createVehicle(String type) {

        switch (type) {

            case "Truck":
                return new Truck();

            case "Bike":
                return new Bike();

            default:
                return new SportsCar();
        }
    }

    // ==========================================
    // VEHICLE GRAPHICS
    // ==========================================

    private Group createVehicleGraphic(
            Vehicle vehicle,
            Color mainColor) {

        Group graphic = new Group();

        String type = vehicle.getVehicleType();

        if (type.equalsIgnoreCase("Truck")) {
            drawTruck(graphic, mainColor);
        } else if (type.equalsIgnoreCase("Bike")) {
            drawBike(graphic, mainColor);
        } else {
            drawSportsCar(graphic, mainColor);
        }

        return graphic;
    }

    private void drawSportsCar(Group car, Color color) {

        Rectangle shadow = new Rectangle(3, 4, 34, 18);

        shadow.setArcWidth(9);
        shadow.setArcHeight(9);
        shadow.setFill(Color.rgb(0, 0, 0, 0.35));

        addWheel(car, 7, 2);
        addWheel(car, 7, 18);
        addWheel(car, 28, 2);
        addWheel(car, 28, 18);

        Rectangle body = new Rectangle(2, 2, 33, 16);

        body.setArcWidth(10);
        body.setArcHeight(10);
        body.setFill(color);
        body.setStroke(Color.WHITE);
        body.setStrokeWidth(0.8);

        Polygon windshield = new Polygon(
                23.0, 4.0,
                29.0, 5.0,
                29.0, 15.0,
                23.0, 16.0
        );

        windshield.setFill(Color.web("#152B3B"));

        Polygon rearWindow = new Polygon(
                9.0, 5.0,
                17.0, 5.0,
                17.0, 15.0,
                9.0, 15.0
        );

        rearWindow.setFill(Color.web("#152B3B"));

        Rectangle stripe = new Rectangle(19, 3, 2, 14);
        stripe.setFill(Color.WHITE);

        Circle light1 = new Circle(33, 6, 1.5, Color.YELLOW);
        Circle light2 = new Circle(33, 14, 1.5, Color.YELLOW);

        car.getChildren().addAll(
                shadow,
                body,
                rearWindow,
                windshield,
                stripe,
                light1,
                light2
        );
    }

    private void drawTruck(Group car, Color color) {

        addWheel(car, 7, 2);
        addWheel(car, 7, 18);
        addWheel(car, 28, 2);
        addWheel(car, 28, 18);

        Rectangle cargo = new Rectangle(2, 3, 19, 14);

        cargo.setArcWidth(3);
        cargo.setArcHeight(3);
        cargo.setFill(color);
        cargo.setStroke(Color.WHITE);

        Rectangle cabin = new Rectangle(21, 4, 13, 12);

        cabin.setArcWidth(4);
        cabin.setArcHeight(4);
        cabin.setFill(color.brighter());
        cabin.setStroke(Color.WHITE);

        Rectangle windshield = new Rectangle(29, 5, 4, 10);
        windshield.setFill(Color.web("#152B3B"));

        Line line1 = new Line(6, 5, 6, 15);
        Line line2 = new Line(12, 5, 12, 15);
        Line line3 = new Line(18, 5, 18, 15);

        line1.setStroke(Color.WHITE);
        line2.setStroke(Color.WHITE);
        line3.setStroke(Color.WHITE);

        car.getChildren().addAll(
                cargo,
                cabin,
                windshield,
                line1,
                line2,
                line3
        );
    }

    private void drawBike(Group car, Color color) {

        Circle rearWheel = new Circle(7, 10, 5);
        Circle frontWheel = new Circle(29, 10, 5);

        rearWheel.setFill(Color.BLACK);
        frontWheel.setFill(Color.BLACK);

        rearWheel.setStroke(Color.WHITE);
        frontWheel.setStroke(Color.WHITE);

        Circle rearCenter = new Circle(7, 10, 2);
        Circle frontCenter = new Circle(29, 10, 2);

        rearCenter.setFill(Color.SILVER);
        frontCenter.setFill(Color.SILVER);

        Line frame1 = new Line(7, 10, 17, 5);
        Line frame2 = new Line(17, 5, 29, 10);
        Line frame3 = new Line(7, 10, 17, 15);

        frame1.setStroke(color);
        frame2.setStroke(color);
        frame3.setStroke(color);

        frame1.setStrokeWidth(3);
        frame2.setStrokeWidth(3);
        frame3.setStrokeWidth(3);

        Circle tank = new Circle(18, 9, 5);

        tank.setFill(color);
        tank.setStroke(Color.WHITE);

        Circle light = new Circle(31, 7, 2, Color.YELLOW);

        car.getChildren().addAll(
                rearWheel,
                frontWheel,
                frame1,
                frame2,
                frame3,
                tank,
                rearCenter,
                frontCenter,
                light
        );
    }

    private void addWheel(Group car, double x, double y) {

        Rectangle wheel = new Rectangle(
                x - 3,
                y - 3,
                7,
                6
        );

        wheel.setArcWidth(3);
        wheel.setArcHeight(3);

        wheel.setFill(Color.BLACK);
        wheel.setStroke(Color.DARKGRAY);

        car.getChildren().add(wheel);
    }

    // ==========================================
    // START LINE AND CHECKPOINTS
    // ==========================================

    private void drawStartLine() {

        finishLine = new CheckpointLine(
                startX,
                startY,
                1,
                0,
                roadWidth / 2 + 10
        );

        Line line = finishLine.createGraphic();

        line.setStroke(Color.WHITE);
        line.setStrokeWidth(8);

        world.getChildren().add(line);
    }

    private void drawCheckpoints() {

        checkpointLines.clear();

        int pointCount = trackPoints.length / 2;

        for (int i = 0; i < checkpoints.length; i++) {

            double referenceX = checkpoints[i][0];
            double referenceY = checkpoints[i][1];

            int nearestIndex = 0;

            double minimumDistance = Double.MAX_VALUE;

            for (int j = 0; j < pointCount - 1; j++) {

                double x = trackPoints[j * 2];
                double y = trackPoints[j * 2 + 1];

                double distance = Math.hypot(
                        referenceX - x,
                        referenceY - y
                );

                if (distance < minimumDistance) {

                    minimumDistance = distance;
                    nearestIndex = j;
                }
            }

            double centerX = trackPoints[nearestIndex * 2];
            double centerY = trackPoints[nearestIndex * 2 + 1];

            double nextX = trackPoints[(nearestIndex + 1) * 2];
            double nextY = trackPoints[(nearestIndex + 1) * 2 + 1];

            double tangentX = nextX - centerX;
            double tangentY = nextY - centerY;

            CheckpointLine checkpoint = new CheckpointLine(
                    centerX,
                    centerY,
                    tangentX,
                    tangentY,
                    roadWidth / 2 + 10
            );

            // Keep the checkpoint for detection,
            // but do not add any visible graphics or numbers.
            checkpointLines.add(checkpoint);
        }
    }

    // ==========================================
    // TRACK OBJECTS
    // ==========================================

    private void setupTrackObjects() {

        clearTrackObjects();

        int boostCount = 2;
        int coneCount = 5;
        int oilCount = 2;

        for (int i = 0; i < boostCount; i++) {

            TrackObject object = createRandomObject(0);

            if (object != null) {
                addTrackObject(object);
            }
        }

        for (int i = 0; i < coneCount; i++) {

            TrackObject object = createRandomObject(1);

            if (object != null) {
                addTrackObject(object);
            }
        }

        for (int i = 0; i < oilCount; i++) {

            TrackObject object = createRandomObject(2);

            if (object != null) {
                addTrackObject(object);
            }
        }
    }

    private boolean isNearProtectedCheckpoint(
            double x,
            double y) {

        // Protect every checkpoint crossing area.
        for (CheckpointLine checkpoint : checkpointLines) {

            double distance = Math.hypot(
                    x - checkpoint.centerX,
                    y - checkpoint.centerY
            );

            if (distance < 190) {
                return true;
            }
        }

        // Also protect the starting line.
        return Math.hypot(
                x - startX,
                y - startY
        ) < 200;
    }

    private TrackObject createRandomObject(int type) {

        int pointCount = trackPoints.length / 2;

        // More attempts because checkpoint areas are protected.
        for (int attempt = 0; attempt < 250; attempt++) {

            int segment = random.nextInt(pointCount - 1);

            double x1 = trackPoints[segment * 2];
            double y1 = trackPoints[segment * 2 + 1];

            double x2 = trackPoints[(segment + 1) * 2];
            double y2 = trackPoints[(segment + 1) * 2 + 1];

            double t = 0.25 + random.nextDouble() * 0.5;

            double x = x1 + (x2 - x1) * t;
            double y = y1 + (y2 - y1) * t;

            if (isNearProtectedCheckpoint(x, y)) {
                continue;
            }

            /*
             * Do not place objects on the central island
             * or on the old road that is now blocked.
             */

            if (x > 650 && x < 1150 &&
                    Math.abs(y - 250) < 140) {
                continue;
            }

            if (trackMap.isInsideRockFormation(x, y)) {
                continue;
            }

            boolean tooClose = false;

            for (TrackObject existing : trackObjects) {

                if (Math.hypot(
                        x - existing.getX(),
                        y - existing.getY()
                ) < 115) {

                    tooClose = true;
                    break;
                }
            }

            if (tooClose) {
                continue;
            }

            if (type == 0) {
                return new SpeedBoost(x, y);
            }

            if (type == 1) {
                return new Cone(x, y);
            }

            return new OilSpill(x, y);
        }

        return null;
    }

    private void addTrackObject(TrackObject object) {

        trackObjects.add(object);

        double angle = getTrackAngle(
                object.getX(),
                object.getY()
        );

        Group graphic;

        if (object instanceof SpeedBoost) {

            graphic = createBoostGraphic();

        } else if (object instanceof Cone) {

            graphic = createConeGraphic();

        } else if (object instanceof OilSpill) {

            graphic = createOilGraphic();

        } else {

            graphic = createConeGraphic();
        }

        graphic.setLayoutX(object.getX());
        graphic.setLayoutY(object.getY());

        graphic.setRotate(Math.toDegrees(angle));

        world.getChildren().add(graphic);

        objectGraphics.add(graphic);
    }

    // ==========================================
    // TRAFFIC CONE
    // ==========================================

    private Group createConeGraphic() {

        Group cone = new Group();

        Ellipse shadow = new Ellipse(
                2,
                7,
                13,
                6
        );

        shadow.setFill(Color.rgb(0, 0, 0, 0.4));

        Polygon base = new Polygon(
                -13.0, 5.0,
                13.0, 5.0,
                10.0, 10.0,
                -10.0, 10.0
        );

        base.setFill(Color.web("#333333"));
        base.setStroke(Color.BLACK);
        base.setStrokeWidth(1);

        Polygon body = new Polygon(
                -9.0, 5.0,
                9.0, 5.0,
                3.5, -13.0,
                -3.5, -13.0
        );

        body.setFill(Color.web("#FF7518"));
        body.setStroke(Color.web("#C94A08"));
        body.setStrokeWidth(1);

        Polygon whiteStripe = new Polygon(
                -7.0, -1.0,
                7.0, -1.0,
                5.5, 3.0,
                -5.5, 3.0
        );

        whiteStripe.setFill(Color.WHITE);

        Polygon top = new Polygon(
                -3.5, -13.0,
                3.5, -13.0,
                1.5, -16.0,
                -1.5, -16.0
        );

        top.setFill(Color.web("#F5A05D"));

        cone.getChildren().addAll(
                shadow,
                base,
                body,
                whiteStripe,
                top
        );

        return cone;
    }

    // ==========================================
    // OIL PUDDLE
    // ==========================================

    private Group createOilGraphic() {

        Group oil = new Group();

        Ellipse shadow = new Ellipse(
                0,
                4,
                27,
                15
        );

        shadow.setFill(Color.rgb(0, 0, 0, 0.4));

        Ellipse puddle = new Ellipse(
                0,
                0,
                27,
                15
        );

        puddle.setFill(Color.web("#151719"));
        puddle.setStroke(Color.web("#08090A"));
        puddle.setStrokeWidth(2);

        Ellipse puddle2 = new Ellipse(
                -12,
                -3,
                13,
                10
        );

        puddle2.setFill(Color.web("#202427"));

        Ellipse puddle3 = new Ellipse(
                13,
                3,
                11,
                8
        );

        puddle3.setFill(Color.web("#101214"));

        Ellipse highlight1 = new Ellipse(
                -8,
                -6,
                9,
                2
        );

        highlight1.setFill(Color.rgb(160, 170, 175, 0.65));

        Ellipse highlight2 = new Ellipse(
                9,
                5,
                6,
                1.5
        );

        highlight2.setFill(Color.rgb(100, 115, 120, 0.5));

        Ellipse reflection = new Ellipse(
                1,
                -2,
                5,
                2
        );

        reflection.setFill(Color.rgb(75, 90, 95, 0.5));

        oil.getChildren().addAll(
                shadow,
                puddle,
                puddle2,
                puddle3,
                highlight1,
                highlight2,
                reflection
        );

        return oil;
    }

    // ==========================================
    // SPEED BOOST PAD
    // ==========================================

    private Group createBoostGraphic() {

        Group boost = new Group();

        Rectangle shadow = new Rectangle(
                -31,
                -15,
                62,
                30
        );

        shadow.setArcWidth(5);
        shadow.setArcHeight(5);
        shadow.setFill(Color.rgb(0, 0, 0, 0.4));

        Rectangle pad = new Rectangle(
                -30,
                -17,
                60,
                30
        );

        pad.setArcWidth(4);
        pad.setArcHeight(4);

        pad.setFill(Color.web("#116B4B"));
        pad.setStroke(Color.web("#7CFFD1"));
        pad.setStrokeWidth(2);

        Rectangle inner = new Rectangle(
                -26,
                -13,
                52,
                22
        );

        inner.setArcWidth(3);
        inner.setArcHeight(3);

        inner.setFill(Color.web("#0B382E"));
        inner.setStroke(Color.web("#2DDAA2"));
        inner.setStrokeWidth(1);

        boost.getChildren().addAll(
                shadow,
                pad,
                inner
        );

        for (int i = -1; i <= 1; i++) {

            Polygon arrow = new Polygon(
                    -4.0, i * 7 - 4,
                    4.0, i * 7,
                    -4.0, i * 7 + 4
            );

            arrow.setFill(Color.web("#9DFFE3"));

            boost.getChildren().add(arrow);
        }

        return boost;
    }

    // ==========================================
    // FIND TRACK DIRECTION
    // ==========================================

    private double getTrackAngle(double x, double y) {

        double minimumDistance = Double.MAX_VALUE;

        double angle = 0;

        int count = trackPoints.length / 2;

        for (int i = 0; i < count - 1; i++) {

            double x1 = trackPoints[i * 2];
            double y1 = trackPoints[i * 2 + 1];

            double x2 = trackPoints[(i + 1) * 2];
            double y2 = trackPoints[(i + 1) * 2 + 1];

            double distance = Math.hypot(
                    x - (x1 + x2) / 2,
                    y - (y1 + y2) / 2
            );

            if (distance < minimumDistance) {

                minimumDistance = distance;

                angle = Math.atan2(
                        y2 - y1,
                        x2 - x1
                );
            }
        }

        return angle;
    }

    private void clearTrackObjects() {

        world.getChildren().removeAll(objectGraphics);

        objectGraphics.clear();
        trackObjects.clear();
    }

    // ==========================================
    // SETUP CARS
    // ==========================================

    private void setupCars() {

        car1 = createVehicleGraphic(player1, Color.CYAN);
        car2 = createVehicleGraphic(player2, Color.RED);

        player1.setPosition(382.5, 215);
        player2.setPosition(382.5, 250);

        player1.setAngle(0);
        player2.setAngle(0);

        world.getChildren().addAll(car1, car2);

        updateCarPositions();
    }

    // ==========================================
    // HUD AND COUNTDOWN
    // ==========================================

    private void setupHUD() {

        hud.setStyle(
                "-fx-background-color: rgba(16,24,32,0.9);" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 16px;" +
                "-fx-padding: 15px;" +
                "-fx-background-radius: 10px;"
        );

        hud.setLayoutX(20);
        hud.setLayoutY(20);

        getChildren().add(hud);
    }

    private void setupCountdown() {

        countdown.setStyle(
                "-fx-font-size: 75px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #00E5FF;"
        );

        countdown.setLayoutX(680);
        countdown.setLayoutY(400);

        getChildren().add(countdown);
    }

    // ==========================================
    // PAUSE BUTTON
    // ==========================================

    private void setupPauseButton() {

        pauseButton.setLayoutX(1260);
        pauseButton.setLayoutY(20);

        pauseButton.setPrefWidth(110);

        pauseButton.setStyle(
                "-fx-background-color: #101820;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;" +
                "-fx-border-color: #00E5FF;" +
                "-fx-border-radius: 8px;"
        );

        pauseButton.setFocusTraversable(false);

        pauseButton.setOnAction(event -> togglePause());

        getChildren().add(pauseButton);
    }

    private void togglePause() {

        if (raceFinished) {
            return;
        }

        if (paused) {
            resumeGame();
        } else {
            pauseGame();
        }
    }

    private void pauseGame() {

        if (paused || raceFinished) {
            return;
        }

        paused = true;

        keys.clear();

        player1WasBraking = false;
        player2WasBraking = false;

        SoundManager.stopAllRaceAudio();

        pauseButton.setText("RESUME");

        Label title = new Label("GAME PAUSED");

        title.setStyle(
                "-fx-font-size: 38px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #00E5FF;"
        );

        Button resumeButton = new Button("RESUME");
        Button restartButton = new Button("RESTART RACE");
        Button menuButton = new Button("BACK TO MENU");

        styleMenuButton(resumeButton);
        styleMenuButton(restartButton);
        styleMenuButton(menuButton);

        resumeButton.setOnAction(event -> resumeGame());
        restartButton.setOnAction(event -> restartRace());
        menuButton.setOnAction(event -> returnToMenu());

        VBox pauseBox = new VBox(
                22,
                title,
                resumeButton,
                restartButton,
                menuButton
        );

        pauseBox.setAlignment(Pos.CENTER);

        pauseBox.setStyle(
                "-fx-background-color: #101820;" +
                "-fx-padding: 45px;" +
                "-fx-background-radius: 15px;" +
                "-fx-border-color: #00E5FF;" +
                "-fx-border-radius: 15px;"
        );

        pauseOverlay = new StackPane(pauseBox);

        pauseOverlay.setPrefSize(
                screenWidth,
                screenHeight
        );

        pauseOverlay.setStyle(
                "-fx-background-color: rgba(0,0,0,0.85);"
        );

        pauseOverlay.setLayoutX(0);
        pauseOverlay.setLayoutY(0);

        getChildren().add(pauseOverlay);
    }

    private void resumeGame() {

        if (!paused) {
            return;
        }

        paused = false;

        keys.clear();

        if (pauseOverlay != null) {

            getChildren().remove(pauseOverlay);
            pauseOverlay = null;
        }

        pauseButton.setText("PAUSE");

        lastTime = 0;

        if (racing) {
            SoundManager.playBackgroundMusic();
        }

        requestFocus();
    }

    private void styleMenuButton(Button button) {

        button.setPrefWidth(230);
        button.setPrefHeight(45);

        button.setStyle(
                "-fx-background-color: #00B8D4;" +
                "-fx-text-fill: #101820;" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;"
        );
    }

    // ==========================================
    // RESTART AND MENU
    // ==========================================

    private void restartRace() {

        timer.stop();

        SoundManager.stopAllRaceAudio();

        GameController newGame = new GameController(
                stage,
                player1.getVehicleType(),
                player2.getVehicleType(),
                totalLaps
        );

        stage.setScene(new Scene(newGame, 1400, 900));

        newGame.requestFocus();
    }

    private void returnToMenu() {

        timer.stop();

        SoundManager.stopAllRaceAudio();

        GameMenu menu = new GameMenu(stage);

        stage.setScene(new Scene(menu, 1400, 900));
    }

    // ==========================================
    // CONTROLS
    // ==========================================

    private void setupControls() {

        setOnKeyPressed(event -> {

            KeyCode code = event.getCode();

            if (code == KeyCode.P || code == KeyCode.ESCAPE) {
                togglePause();
                return;
            }

            if (!paused && !raceFinished) {
                keys.add(code);
            }
        });

        setOnKeyReleased(event -> keys.remove(event.getCode()));
    }

    // ==========================================
    // STUCK DETECTION
    // ==========================================

    private void initializeStuckDetection() {

        player1LastX = player1.getX();
        player1LastY = player1.getY();

        player2LastX = player2.getX();
        player2LastY = player2.getY();

        player1PreviousX = player1.getX() + 18.5;
        player1PreviousY = player1.getY() + 10;

        player2PreviousX = player2.getX() + 18.5;
        player2PreviousY = player2.getY() + 10;
    }

    private void checkStuck(
            Vehicle vehicle,
            int playerNumber,
            KeyCode accelerate,
            double delta) {

        if (raceFinished || paused) {
            return;
        }

        boolean accelerating = keys.contains(accelerate);

        if (!accelerating) {

            resetStuckTimer(playerNumber);
            return;
        }

        double elapsed;
        double lastX;
        double lastY;

        if (playerNumber == 1) {

            player1SampleTime += delta;

            elapsed = player1SampleTime;
            lastX = player1LastX;
            lastY = player1LastY;

        } else {

            player2SampleTime += delta;

            elapsed = player2SampleTime;
            lastX = player2LastX;
            lastY = player2LastY;
        }

        // Sample movement twice per second.
        if (elapsed >= 0.5) {

            double distance = Math.hypot(
                    vehicle.getX() - lastX,
                    vehicle.getY() - lastY
            );

            if (distance < 8) {

                if (playerNumber == 1) {
                    player1StuckTime += elapsed;
                } else {
                    player2StuckTime += elapsed;
                }

            } else {

                if (playerNumber == 1) {
                    player1StuckTime = 0;
                } else {
                    player2StuckTime = 0;
                }
            }

            if (playerNumber == 1) {

                player1LastX = vehicle.getX();
                player1LastY = vehicle.getY();

                player1SampleTime = 0;

            } else {

                player2LastX = vehicle.getX();
                player2LastY = vehicle.getY();

                player2SampleTime = 0;
            }
        }

        double stuckTime = playerNumber == 1
                ? player1StuckTime
                : player2StuckTime;

        // Recover after approximately 1.5 seconds of being stuck.
        if (stuckTime >= 1.5) {
            teleportToLastCheckpoint(vehicle, playerNumber);
        }
    }

    private void resetStuckTimer(int playerNumber) {

        if (playerNumber == 1) {

            player1StuckTime = 0;
            player1SampleTime = 0;

            player1LastX = player1.getX();
            player1LastY = player1.getY();

        } else {

            player2StuckTime = 0;
            player2SampleTime = 0;

            player2LastX = player2.getX();
            player2LastY = player2.getY();
        }
    }

    private void teleportToLastCheckpoint(
            Vehicle vehicle,
            int playerNumber) {

        int lastCheckpoint = playerNumber == 1
                ? player1LastCheckpoint
                : player2LastCheckpoint;

        double targetX;
        double targetY;
        double targetAngle;

        if (lastCheckpoint >= 0 &&
                lastCheckpoint < checkpointLines.size()) {

            CheckpointLine checkpoint =
                    checkpointLines.get(lastCheckpoint);

            // Respawn slightly beyond the last crossed line.
            targetX = checkpoint.centerX
                    + checkpoint.tangentX * 35;

            targetY = checkpoint.centerY
                    + checkpoint.tangentY * 35;

            targetAngle = Math.atan2(
                    checkpoint.tangentY,
                    checkpoint.tangentX
            );

        } else {

            // No checkpoint crossed yet: return near start.
            targetX = startX - 35;
            targetY = startY;

            targetAngle = 0;
        }

        vehicle.setPosition(
                targetX - 18.5,
                targetY - 10
        );

        vehicle.setAngle(targetAngle);

        vehicle.slowDown(1000);

        if (playerNumber == 1) {

            player1PreviousX = targetX;
            player1PreviousY = targetY;

        } else {

            player2PreviousX = targetX;
            player2PreviousY = targetY;
        }

        resetStuckTimer(playerNumber);

        updateCarPositions();
        updateCamera();

        String destination = lastCheckpoint >= 0
                ? "checkpoint " + (lastCheckpoint + 1)
                : "the starting line";

        System.out.println(
                "Player " + playerNumber +
                " was stuck and returned to " +
                destination
        );
    }

    // ==========================================
    // MAIN GAME LOOP
    // ==========================================

    private void updateGame(long now) {

        if (raceFinished || paused) {
            return;
        }

        if (lastTime == 0) {

            lastTime = now;
            return;
        }

        double delta = Math.min(
                (now - lastTime) / 1_000_000_000.0,
                0.05
        );

        lastTime = now;

        player1WallSoundCooldown =
                Math.max(0, player1WallSoundCooldown - delta);

        player2WallSoundCooldown =
                Math.max(0, player2WallSoundCooldown - delta);

        carCollisionSoundCooldown =
                Math.max(0, carCollisionSoundCooldown - delta);

        if (!racing) {

            double elapsed =
                    (now - countdownStart) / 1_000_000_000.0;

            int number = 3 - (int) elapsed;

            if (number > 0) {

                countdown.setText(String.valueOf(number));

                if (number != lastCountdownNumber) {

                    SoundManager.playSound("countdown.wav");

                    lastCountdownNumber = number;
                }

            } else if (number == 0) {

                countdown.setText("GO!");

                if (number != lastCountdownNumber) {

                    SoundManager.playSound("countdown.wav");

                    lastCountdownNumber = number;
                }

            } else {

                countdown.setVisible(false);

                racing = true;
                raceStartTime = now;

                SoundManager.playBackgroundMusic();
            }

            return;
        }

        updatePlayer(
                player1,
                delta,
                KeyCode.W,
                KeyCode.S,
                KeyCode.A,
                KeyCode.D,
                1
        );

        updatePlayer(
                player2,
                delta,
                KeyCode.UP,
                KeyCode.DOWN,
                KeyCode.LEFT,
                KeyCode.RIGHT,
                2
        );

        resolveCarCollision();

        checkStuck(player1, 1, KeyCode.W, delta);
        checkStuck(player2, 2, KeyCode.UP, delta);

        updateCarPositions();

        checkPlayerCheckpoints(player1, 1);

        if (!raceFinished) {
            checkPlayerCheckpoints(player2, 2);
        }

        if (!raceFinished) {

            checkTrackObjects();

            updateCamera();

            updateHUD(now);
        }
    }

    // ==========================================
    // VEHICLE MOVEMENT
    // ==========================================

    private void updatePlayer(
            Vehicle vehicle,
            double delta,
            KeyCode accelerate,
            KeyCode brake,
            KeyCode left,
            KeyCode right,
            int playerNumber) {

        if (keys.contains(accelerate)) {

            vehicle.accelerate(delta);

        } else {

            vehicle.slowDown(15 * delta);
        }

        boolean braking = keys.contains(brake);

        if (braking) {

            vehicle.brake(delta);

            if (playerNumber == 1 && !player1WasBraking) {
                SoundManager.playSound("brake.wav");
            }

            if (playerNumber == 2 && !player2WasBraking) {
                SoundManager.playSound("brake.wav");
            }
        }

        if (playerNumber == 1) {
            player1WasBraking = braking;
        } else {
            player2WasBraking = braking;
        }

        if (keys.contains(left)) {
            vehicle.steer(-1, delta);
        }

        if (keys.contains(right)) {
            vehicle.steer(1, delta);
        }

        double oldX = vehicle.getX();
        double oldY = vehicle.getY();
        double oldAngle = vehicle.getAngle();

        vehicle.update(delta);

        double attemptedX = vehicle.getX();
        double attemptedY = vehicle.getY();
        double attemptedAngle = vehicle.getAngle();

        boolean collision = false;

        if (!isVehicleInsideTrack(vehicle)) {

            collision = true;

            /*
             * Try keeping the attempted movement.
             * If it is invalid, test movement along each
             * individual axis to allow sliding along walls.
             */

            boolean xValid = tryVehiclePose(
                    vehicle,
                    attemptedX,
                    oldY,
                    attemptedAngle
            );

            boolean yValid = tryVehiclePose(
                    vehicle,
                    oldX,
                    attemptedY,
                    attemptedAngle
            );

            if (xValid || yValid) {

                double xMovement = Math.abs(attemptedX - oldX);
                double yMovement = Math.abs(attemptedY - oldY);

                if (xValid && (!yValid || xMovement >= yMovement)) {

                    vehicle.setPosition(attemptedX, oldY);
                    vehicle.setAngle(attemptedAngle);

                } else {

                    vehicle.setPosition(oldX, attemptedY);
                    vehicle.setAngle(attemptedAngle);
                }

            } else {

                // If rotation caused the collision, try the
                // same movement using the previous angle.
                boolean xOldAngleValid = tryVehiclePose(
                        vehicle,
                        attemptedX,
                        oldY,
                        oldAngle
                );

                boolean yOldAngleValid = tryVehiclePose(
                        vehicle,
                        oldX,
                        attemptedY,
                        oldAngle
                );

                if (xOldAngleValid || yOldAngleValid) {

                    double xMovement = Math.abs(attemptedX - oldX);
                    double yMovement = Math.abs(attemptedY - oldY);

                    if (xOldAngleValid &&
                            (!yOldAngleValid || xMovement >= yMovement)) {

                        vehicle.setPosition(attemptedX, oldY);
                        vehicle.setAngle(oldAngle);

                    } else {

                        vehicle.setPosition(oldX, attemptedY);
                        vehicle.setAngle(oldAngle);
                    }

                } else {

                    vehicle.setPosition(oldX, oldY);
                    vehicle.setAngle(oldAngle);
                }
            }

            vehicle.slowDown(12);

            if (playerNumber == 1) {

                if (player1WallSoundCooldown <= 0) {

                    SoundManager.playSound("collision.wav");

                    player1WallSoundCooldown = 0.6;
                }

            } else {

                if (player2WallSoundCooldown <= 0) {

                    SoundManager.playSound("collision.wav");

                    player2WallSoundCooldown = 0.6;
                }
            }
        }

        SoundManager.updateEngineSound(
                playerNumber,
                vehicle.getSpeed(),
                vehicle.getMaxSpeed()
        );
    }

    private boolean tryVehiclePose(
            Vehicle vehicle,
            double x,
            double y,
            double angle) {

        vehicle.setPosition(x, y);
        vehicle.setAngle(angle);

        return isVehicleInsideTrack(vehicle);
    }

    // ==========================================
    // ROAD AND ROCK COLLISION
    // ==========================================

    private boolean isVehicleInsideTrack(Vehicle vehicle) {

        double centerX = vehicle.getX() + 18.5;
        double centerY = vehicle.getY() + 10;

        double angle = vehicle.getAngle();

        double cos = Math.cos(angle);
        double sin = Math.sin(angle);

        double[][] corners = {
                {-16.5, -10},
                {16.5, -10},
                {16.5, 10},
                {-16.5, 10}
        };

        for (double[] corner : corners) {

            double worldX = centerX
                    + corner[0] * cos
                    - corner[1] * sin;

            double worldY = centerY
                    + corner[0] * sin
                    + corner[1] * cos;

            if (trackMap.distanceToTrack(worldX, worldY)
                    > trackBoundary) {

                return false;
            }

            if (trackMap.isInsideRockFormation(worldX, worldY)) {
                return false;
            }
        }

        return true;
    }

    private double distanceToTrack(double x, double y) {

        return trackMap.distanceToTrack(x, y);
    }

    // ==========================================
    // PLAYER-TO-PLAYER COLLISION
    // ==========================================

    private void resolveCarCollision() {

        double p1X = player1.getX() + 18.5;
        double p1Y = player1.getY() + 10;

        double p2X = player2.getX() + 18.5;
        double p2Y = player2.getY() + 10;

        double dx = p2X - p1X;
        double dy = p2Y - p1Y;

        double distance = Math.hypot(dx, dy);

        double minimumDistance = vehicleCollisionRadius * 2;

        if (distance >= minimumDistance) {
            return;
        }

        if (distance < 0.001) {

            dx = 1;
            dy = 0;

            distance = 1;
        }

        double normalX = dx / distance;
        double normalY = dy / distance;

        double overlap = minimumDistance - distance;

        double oldP1X = player1.getX();
        double oldP1Y = player1.getY();

        double oldP2X = player2.getX();
        double oldP2Y = player2.getY();

        double push = overlap / 2.0 + 0.5;

        player1.setPosition(
                oldP1X - normalX * push,
                oldP1Y - normalY * push
        );

        player2.setPosition(
                oldP2X + normalX * push,
                oldP2Y + normalY * push
        );

        if (!isVehicleInsideTrack(player1)) {
            player1.setPosition(oldP1X, oldP1Y);
        }

        if (!isVehicleInsideTrack(player2)) {
            player2.setPosition(oldP2X, oldP2Y);
        }

        player1.slowDown(30);
        player2.slowDown(30);

        if (carCollisionSoundCooldown <= 0) {

            SoundManager.playSound("collision.wav");

            carCollisionSoundCooldown = 0.6;
        }
    }

    // ==========================================
    // UPDATE CAR GRAPHICS
    // ==========================================

    private void updateCarPositions() {

        car1.setLayoutX(player1.getX());
        car1.setLayoutY(player1.getY());

        car1.setRotate(
                Math.toDegrees(player1.getAngle())
        );

        car2.setLayoutX(player2.getX());
        car2.setLayoutY(player2.getY());

        car2.setRotate(
                Math.toDegrees(player2.getAngle())
        );
    }

    // ==========================================
    // CHECKPOINTS AND LAPS
    // ==========================================

    private void checkPlayerCheckpoints(
            Vehicle vehicle,
            int playerNumber) {

        double oldX;
        double oldY;

        if (playerNumber == 1) {

            oldX = player1PreviousX;
            oldY = player1PreviousY;

            if (player1Laps >= totalLaps) {
                return;
            }

        } else {

            oldX = player2PreviousX;
            oldY = player2PreviousY;

            if (player2Laps >= totalLaps) {
                return;
            }
        }

        double newX = vehicle.getX() + 18.5;
        double newY = vehicle.getY() + 10;

        int nextCheckpoint = playerNumber == 1
                ? player1NextCheckpoint
                : player2NextCheckpoint;

        if (nextCheckpoint < checkpointLines.size()) {

            CheckpointLine checkpoint =
                    checkpointLines.get(nextCheckpoint);

            if (checkpoint.crossesForward(
                    oldX,
                    oldY,
                    newX,
                    newY)) {

                // Save the checkpoint before advancing.
                if (playerNumber == 1) {
                    player1LastCheckpoint = nextCheckpoint;
                    player1NextCheckpoint++;
                } else {
                    player2LastCheckpoint = nextCheckpoint;
                    player2NextCheckpoint++;
                }

                System.out.println(
                        "Player " + playerNumber +
                        " crossed checkpoint " +
                        (nextCheckpoint + 1)
                );
            }

        } else {

            if (finishLine.crossesForward(
                    oldX,
                    oldY,
                    newX,
                    newY)) {

                if (playerNumber == 1) {

                    player1Laps++;
                    player1NextCheckpoint = 0;

                } else {

                    player2Laps++;
                    player2NextCheckpoint = 0;
                }

                System.out.println(
                        "Player " + playerNumber +
                        " completed lap " +
                        (playerNumber == 1
                                ? player1Laps
                                : player2Laps)
                );

                refreshObjectsIfNeeded();

                if (playerNumber == 1 &&
                        player1Laps >= totalLaps) {

                    finishRace(player1);

                } else if (playerNumber == 2 &&
                        player2Laps >= totalLaps) {

                    finishRace(player2);
                }
            }
        }

        if (playerNumber == 1) {

            player1PreviousX = newX;
            player1PreviousY = newY;

        } else {

            player2PreviousX = newX;
            player2PreviousY = newY;
        }
    }

    private void refreshObjectsIfNeeded() {

        int completedByBoth = Math.min(
                player1Laps,
                player2Laps
        );

        if (completedByBoth > objectLap) {

            objectLap = completedByBoth;

            setupTrackObjects();

            System.out.println("New lap objects generated!");
        }
    }

    // ==========================================
    // OBJECT COLLISIONS
    // ==========================================

    private void checkTrackObjects() {

        checkObjectsForPlayer(player1);
        checkObjectsForPlayer(player2);
    }

    private void checkObjectsForPlayer(Vehicle vehicle) {

        double carX = vehicle.getX() + 18.5;
        double carY = vehicle.getY() + 10;

        for (int i = 0; i < trackObjects.size(); i++) {

            TrackObject object = trackObjects.get(i);

            if (object instanceof Cone &&
                    !objectGraphics.get(i).isVisible()) {

                continue;
            }

            double distance = Math.hypot(
                    carX - object.getX(),
                    carY - object.getY()
            );

            double collisionDistance =
                    object instanceof OilSpill ? 28 : 22;

            if (distance < collisionDistance &&
                    object.tryApplyEffect(vehicle)) {

                if (object instanceof SpeedBoost) {

                    SoundManager.playSound("boost.wav");

                } else {

                    SoundManager.playSound("collision.wav");
                }

                if (object instanceof Cone) {

                    objectGraphics.get(i).setVisible(false);
                }
            }
        }
    }

    // ==========================================
    // CAMERA
    // ==========================================

    private void updateCamera() {

        double p1X = player1.getX() + 17.5;
        double p1Y = player1.getY() + 10;

        double p2X = player2.getX() + 17.5;
        double p2Y = player2.getY() + 10;

        double centerX = (p1X + p2X) / 2;
        double centerY = (p1Y + p2Y) / 2;

        double distance = Math.hypot(
                p1X - p2X,
                p1Y - p2Y
        );

        double zoom = Math.min(
                0.85,
                Math.min(
                        1200 / (distance + 450),
                        760 / (distance * 0.55 + 500)
                )
        );

        zoom = Math.max(0.42, zoom);

        double translateX =
                screenWidth / 2 - centerX * zoom;

        double translateY =
                screenHeight / 2 - centerY * zoom;

        camera.setToTransform(
                zoom,
                0,
                translateX,
                0,
                zoom,
                translateY
        );
    }

    // ==========================================
    // HUD
    // ==========================================

    private void updateHUD(long now) {

        double elapsed =
                (now - raceStartTime) / 1_000_000_000.0;

        hud.setText(
                "PLAYER 1 | " + player1.getName() +
                " | Speed: " + (int) player1.getSpeed() +
                " | Lap: " + player1Laps + "/" + totalLaps +

                "\nPLAYER 2 | " + player2.getName() +
                " | Speed: " + (int) player2.getSpeed() +
                " | Lap: " + player2Laps + "/" + totalLaps +

                "\nTime: " + String.format("%.1f", elapsed) +

                "\nP1: W A S D     P2: ARROW KEYS" +
                "\nP / ESC: PAUSE"
        );
    }

    // ==========================================
    // RACE RESULTS SCREEN
    // ==========================================

    private void finishRace(Vehicle winner) {

        if (raceFinished) {
            return;
        }

        raceFinished = true;
        racing = false;

        timer.stop();

        SoundManager.stopAllRaceAudio();
        SoundManager.playSound("victory.wav");

        double elapsed =
                (System.nanoTime() - raceStartTime)
                        / 1_000_000_000.0;

        int winnerNumber = winner == player1 ? 1 : 2;

        String winnerName = "PLAYER " + winnerNumber;

        String winnerVehicle = winner.getVehicleType();

        Label trophy = new Label("🏆");

        trophy.setStyle("-fx-font-size: 65px;");

        Label title = new Label("RACE FINISHED!");

        title.setStyle(
                "-fx-font-size: 38px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #00E5FF;"
        );

        Label winnerLabel = new Label(winnerName + " WINS!");

        winnerLabel.setStyle(
                "-fx-font-size: 31px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #FFD700;"
        );

        Label winnerVehicleLabel = new Label(
                "Winning vehicle: " + winnerVehicle
        );

        winnerVehicleLabel.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-text-fill: white;"
        );

        Label timeLabel = new Label(
                "TOTAL RACE TIME: " +
                String.format("%.2f", elapsed) +
                " SECONDS"
        );

        timeLabel.setStyle(
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #00E5FF;"
        );

        Label player1Result = new Label(
                "PLAYER 1\n" +
                "Vehicle: " + player1.getVehicleType() + "\n" +
                "Completed laps: " + player1Laps + "/" + totalLaps
        );

        Label player2Result = new Label(
                "PLAYER 2\n" +
                "Vehicle: " + player2.getVehicleType() + "\n" +
                "Completed laps: " + player2Laps + "/" + totalLaps
        );

        player1Result.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-color: #153747;" +
                "-fx-padding: 20px;" +
                "-fx-background-radius: 10px;"
        );

        player2Result.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-color: #471D27;" +
                "-fx-padding: 20px;" +
                "-fx-background-radius: 10px;"
        );

        HBox playerResults = new HBox(
                25,
                player1Result,
                player2Result
        );

        playerResults.setAlignment(Pos.CENTER);

        Button restartButton = new Button("PLAY AGAIN");
        Button menuButton = new Button("MAIN MENU");

        styleMenuButton(restartButton);
        styleMenuButton(menuButton);

        restartButton.setPrefWidth(200);
        menuButton.setPrefWidth(200);

        restartButton.setOnAction(event -> restartRace());
        menuButton.setOnAction(event -> returnToMenu());

        HBox buttons = new HBox(
                20,
                restartButton,
                menuButton
        );

        buttons.setAlignment(Pos.CENTER);

        VBox resultsBox = new VBox(
                17,
                trophy,
                title,
                winnerLabel,
                winnerVehicleLabel,
                timeLabel,
                playerResults,
                buttons
        );

        resultsBox.setAlignment(Pos.CENTER);
        resultsBox.setMaxWidth(650);

        resultsBox.setStyle(
                "-fx-background-color: #101820;" +
                "-fx-padding: 35px;" +
                "-fx-background-radius: 20px;" +
                "-fx-border-color: #00E5FF;" +
                "-fx-border-width: 2px;" +
                "-fx-border-radius: 20px;"
        );

        StackPane overlay = new StackPane(resultsBox);

        overlay.setStyle(
                "-fx-background-color: rgba(0,0,0,0.88);"
        );

        overlay.setPrefSize(
                screenWidth,
                screenHeight
        );

        getChildren().add(overlay);
    }

    // ==========================================
    // CHECKPOINT LINE HELPER
    // ==========================================

    private static class CheckpointLine {

        private final double centerX;
        private final double centerY;

        private final double tangentX;
        private final double tangentY;

        private final double normalX;
        private final double normalY;

        private final double halfLength;

        private CheckpointLine(
                double centerX,
                double centerY,
                double tangentX,
                double tangentY,
                double halfLength) {

            this.centerX = centerX;
            this.centerY = centerY;

            double length = Math.hypot(
                    tangentX,
                    tangentY
            );

            if (length < 0.000001) {
                length = 1;
            }

            this.tangentX = tangentX / length;
            this.tangentY = tangentY / length;

            this.normalX = -this.tangentY;
            this.normalY = this.tangentX;

            this.halfLength = halfLength;
        }

        private Line createGraphic() {

            double x1 = centerX - normalX * halfLength;
            double y1 = centerY - normalY * halfLength;

            double x2 = centerX + normalX * halfLength;
            double y2 = centerY + normalY * halfLength;

            Line line = new Line(
                    x1,
                    y1,
                    x2,
                    y2
            );

            line.setStroke(Color.TRANSPARENT);
            line.setStrokeWidth(5);

            return line;
        }

        private boolean crossesForward(
                double oldX,
                double oldY,
                double newX,
                double newY) {

            double oldDistance =
                    (oldX - centerX) * tangentX +
                    (oldY - centerY) * tangentY;

            double newDistance =
                    (newX - centerX) * tangentX +
                    (newY - centerY) * tangentY;

            if (oldDistance > 0 || newDistance <= 0) {
                return false;
            }

            double denominator = oldDistance - newDistance;

            if (Math.abs(denominator) < 0.000001) {
                return false;
            }

            double t = oldDistance / denominator;

            double intersectionX =
                    oldX + (newX - oldX) * t;

            double intersectionY =
                    oldY + (newY - oldY) * t;

            double lateralDistance =
                    (intersectionX - centerX) * normalX +
                    (intersectionY - centerY) * normalY;

            return Math.abs(lateralDistance) <= halfLength;
        }
    }
}