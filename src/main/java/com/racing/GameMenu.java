package com.racing;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class GameMenu extends BorderPane {

    private final Stage stage;

    private final ComboBox<String> player1Choice = new ComboBox<>();
    private final ComboBox<String> player2Choice = new ComboBox<>();
    private final ComboBox<Integer> lapChoice = new ComboBox<>();

    private Label player1Stats;
    private Label player2Stats;

    public GameMenu(Stage stage) {

        this.stage = stage;

        setPrefSize(1400, 900);

        setBackground(new Background(
                new BackgroundFill(
                        Color.web("#10131c"),
                        CornerRadii.EMPTY,
                        Insets.EMPTY
                )
        ));

        SoundManager.playBackgroundMusic();

        createHeader();
        createSelectionArea();
        createFooter();
    }

    // ==========================================
    // HEADER
    // ==========================================

    private void createHeader() {

        VBox header = new VBox(12);

        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(35, 20, 15, 20));

        Label title = new Label("LEGENDARY RACING");

        title.setFont(Font.font(
                "Arial",
                FontWeight.EXTRA_BOLD,
                52
        ));

        title.setTextFill(Color.web("#00e5ff"));

        Label subtitle = new Label(
                "CHOOSE YOUR VEHICLE. OWN THE TRACK."
        );

        subtitle.setFont(Font.font(
                "Arial",
                FontWeight.BOLD,
                17
        ));

        subtitle.setTextFill(Color.LIGHTGRAY);

        header.getChildren().addAll(title, subtitle);

        setTop(header);
    }

    // ==========================================
    // SELECTION AREA
    // ==========================================

    private void createSelectionArea() {

        VBox mainContent = new VBox(25);

        mainContent.setAlignment(Pos.CENTER);
        mainContent.setPadding(new Insets(10, 60, 20, 60));

        HBox players = new HBox(35);

        players.setAlignment(Pos.CENTER);

        VBox player1Card = createPlayerCard(
                "PLAYER 1",
                player1Choice,
                true
        );

        VBox player2Card = createPlayerCard(
                "PLAYER 2",
                player2Choice,
                false
        );

        players.getChildren().addAll(
                player1Card,
                player2Card
        );

        HBox lapSection = createLapSelection();

        Button startButton = new Button("START RACE");

        startButton.setFont(Font.font(
                "Arial",
                FontWeight.EXTRA_BOLD,
                23
        ));

        startButton.setTextFill(Color.WHITE);

        startButton.setBackground(new Background(
                new BackgroundFill(
                        Color.web("#00a8c6"),
                        new CornerRadii(12),
                        Insets.EMPTY
                )
        ));

        startButton.setPadding(
                new Insets(16, 75, 16, 75)
        );

        startButton.setOnMouseEntered(e ->
                startButton.setBackground(new Background(
                        new BackgroundFill(
                                Color.web("#00d9ff"),
                                new CornerRadii(12),
                                Insets.EMPTY
                        )
                ))
        );

        startButton.setOnMouseExited(e ->
                startButton.setBackground(new Background(
                        new BackgroundFill(
                                Color.web("#00a8c6"),
                                new CornerRadii(12),
                                Insets.EMPTY
                        )
                ))
        );

        startButton.setOnAction(e -> startRace());

        mainContent.getChildren().addAll(
                players,
                lapSection,
                startButton
        );

        setCenter(mainContent);
    }

    // ==========================================
    // PLAYER CARD
    // ==========================================

    private VBox createPlayerCard(
            String playerName,
            ComboBox<String> vehicleChoice,
            boolean isPlayer1) {

        VBox card = new VBox(13);

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(22));

        card.setPrefWidth(530);
        card.setMinHeight(490);
        card.setMaxHeight(490);

        Color accent = isPlayer1
                ? Color.web("#00d9ff")
                : Color.web("#ff5252");

        card.setBackground(new Background(
                new BackgroundFill(
                        Color.web("#1b2230"),
                        new CornerRadii(18),
                        Insets.EMPTY
                )
        ));

        card.setBorder(new Border(
                new BorderStroke(
                        accent,
                        BorderStrokeStyle.SOLID,
                        new CornerRadii(18),
                        new BorderWidths(2)
                )
        ));

        Label playerLabel = new Label(playerName);

        playerLabel.setFont(Font.font(
                "Arial",
                FontWeight.EXTRA_BOLD,
                27
        ));

        playerLabel.setTextFill(accent);

        vehicleChoice.getItems().setAll(
                "Sports Car",
                "Truck",
                "Bike"
        );

        vehicleChoice.setValue("Sports Car");
        vehicleChoice.setPrefWidth(230);

        vehicleChoice.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-background-color: #303b4d;"
        );

        Label chooseLabel = new Label("SELECT YOUR VEHICLE");

        chooseLabel.setTextFill(Color.LIGHTGRAY);

        chooseLabel.setFont(Font.font(
                "Arial",
                FontWeight.BOLD,
                14
        ));

        Pane preview = createVehiclePreview(
                "Sports Car",
                isPlayer1
        );

        Label vehicleName = new Label("SPORTS CAR");

        vehicleName.setFont(Font.font(
                "Arial",
                FontWeight.BOLD,
                19
        ));

        vehicleName.setTextFill(Color.WHITE);

        Label stats = new Label();

        stats.setFont(Font.font(
                "Arial",
                FontWeight.BOLD,
                15
        ));

        stats.setTextFill(Color.web("#d5e3ee"));

        stats.setAlignment(Pos.CENTER);
        stats.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        updateVehicleStats("Sports Car", stats);

        vehicleChoice.setOnAction(e -> {

            String selected = vehicleChoice.getValue();

            if (selected == null) {
                return;
            }

            preview.getChildren().setAll(
                    createVehicleShapes(selected, isPlayer1)
            );

            vehicleName.setText(selected.toUpperCase());

            updateVehicleStats(selected, stats);
        });

        if (isPlayer1) {
            player1Stats = stats;
        } else {
            player2Stats = stats;
        }

        card.getChildren().addAll(
                playerLabel,
                chooseLabel,
                vehicleChoice,
                preview,
                vehicleName,
                stats
        );

        return card;
    }

    // ==========================================
    // VEHICLE STATISTICS
    // ==========================================

    private void updateVehicleStats(
            String vehicle,
            Label statsLabel) {

        double maxSpeed;
        double acceleration;
        double handling;

        switch (vehicle) {

            case "Truck":

                maxSpeed = 180;
                acceleration = 65;
                handling = 1.4;

                break;

            case "Bike":

                maxSpeed = 240;
                acceleration = 95;
                handling = 3.5;

                break;

            default:

                maxSpeed = 300;
                acceleration = 120;
                handling = 2.8;

                break;
        }

        statsLabel.setText(
                "MAX SPEED: " + formatStat(maxSpeed) +
                "\nACCELERATION: " + formatStat(acceleration) +
                "\nHANDLING: " + formatStat(handling)
        );
    }

    private String formatStat(double value) {

        if (value == Math.floor(value)) {
            return String.valueOf((int) value);
        }

        return String.valueOf(value);
    }

    // ==========================================
    // VEHICLE PREVIEW
    // ==========================================

    private Pane createVehiclePreview(
            String vehicle,
            boolean isPlayer1) {

        Pane preview = new Pane();

        preview.setPrefSize(350, 115);
        preview.setMinSize(350, 115);
        preview.setMaxSize(350, 115);

        preview.getChildren().addAll(
                createVehicleShapes(vehicle, isPlayer1)
        );

        return preview;
    }

    private List<javafx.scene.Node> createVehicleShapes(
            String vehicle,
            boolean isPlayer1) {

        List<javafx.scene.Node> shapes = new ArrayList<>();

        Color bodyColor = isPlayer1
                ? Color.web("#00bcd4")
                : Color.web("#ff4545");

        if (vehicle.equals("Sports Car")) {

            Polygon body = new Polygon(
                    55, 78,
                    85, 48,
                    145, 38,
                    220, 48,
                    270, 78,
                    280, 95,
                    45, 95
            );

            body.setFill(bodyColor);

            Polygon window = new Polygon(
                    100, 50,
                    145, 43,
                    185, 48,
                    205, 70,
                    85, 70
            );

            window.setFill(Color.web("#bdeeff"));

            shapes.add(body);
            shapes.add(window);

            addWheels(shapes, 90, 92);
            addWheels(shapes, 225, 92);

        } else if (vehicle.equals("Truck")) {

            Rectangle cabin = new Rectangle(
                    65, 48, 95, 55
            );

            cabin.setArcWidth(10);
            cabin.setArcHeight(10);
            cabin.setFill(bodyColor);

            Rectangle cabinWindow = new Rectangle(
                    85, 55, 45, 25
            );

            cabinWindow.setFill(Color.web("#bdeeff"));

            Rectangle cargo = new Rectangle(
                    160, 30, 125, 73
            );

            cargo.setArcWidth(8);
            cargo.setArcHeight(8);
            cargo.setFill(bodyColor.darker());

            shapes.add(cabin);
            shapes.add(cabinWindow);
            shapes.add(cargo);

            addWheels(shapes, 100, 100);
            addWheels(shapes, 240, 100);

        } else {

            Circle rearWheel = new Circle(
                    110, 85, 19, Color.BLACK
            );

            Circle frontWheel = new Circle(
                    235, 85, 19, Color.BLACK
            );

            Rectangle frame = new Rectangle(
                    135, 55, 80, 9
            );

            frame.setRotate(-12);
            frame.setFill(bodyColor);

            Circle seat = new Circle(
                    145, 47, 10, Color.DARKGRAY
            );

            Circle tank = new Circle(
                    175, 58, 17, bodyColor
            );

            Rectangle handle = new Rectangle(
                    218, 35, 8, 35
            );

            handle.setRotate(-25);
            handle.setFill(Color.LIGHTGRAY);

            shapes.add(rearWheel);
            shapes.add(frontWheel);
            shapes.add(frame);
            shapes.add(seat);
            shapes.add(tank);
            shapes.add(handle);
        }

        return shapes;
    }

    private void addWheels(
            List<javafx.scene.Node> shapes,
            double x,
            double y) {

        Circle wheel = new Circle(
                x,
                y,
                17,
                Color.BLACK
        );

        Circle center = new Circle(
                x,
                y,
                7,
                Color.LIGHTGRAY
        );

        shapes.add(wheel);
        shapes.add(center);
    }

    // ==========================================
    // LAP SELECTION
    // ==========================================

    private HBox createLapSelection() {

        HBox section = new HBox(18);

        section.setAlignment(Pos.CENTER);

        Label label = new Label("NUMBER OF LAPS:");

        label.setFont(Font.font(
                "Arial",
                FontWeight.BOLD,
                17
        ));

        label.setTextFill(Color.WHITE);

        lapChoice.getItems().setAll(
                1,
                3,
                5
        );

        lapChoice.setValue(3);
        lapChoice.setPrefWidth(100);

        lapChoice.setStyle(
                "-fx-font-size: 16px;"
        );

        section.getChildren().addAll(
                label,
                lapChoice
        );

        return section;
    }

    // ==========================================
    // FOOTER
    // ==========================================

    private void createFooter() {

        Label footer = new Label(
                "LEGENDARY RACING  |  TWO PLAYERS  |  ONE WINNER"
        );

        footer.setFont(Font.font(
                "Arial",
                FontWeight.BOLD,
                13
        ));

        footer.setTextFill(Color.GRAY);
        footer.setPadding(new Insets(12));

        BorderPane.setAlignment(
                footer,
                Pos.CENTER
        );

        setBottom(footer);
    }

    // ==========================================
    // START RACE
    // ==========================================

    private void startRace() {

        String player1Vehicle = player1Choice.getValue();
        String player2Vehicle = player2Choice.getValue();

        int laps = lapChoice.getValue();

        SoundManager.stopBackgroundMusic();

        GameController game = new GameController(
                stage,
                player1Vehicle,
                player2Vehicle,
                laps
        );

        Scene scene = new Scene(
                game,
                1400,
                900
        );

        stage.setScene(scene);

        game.requestFocus();
    }
}