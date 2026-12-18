package com.racing;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Path;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.Group;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TrackMap extends Pane {

    public static final double MAP_WIDTH = 2400;
    public static final double MAP_HEIGHT = 1600;
    public static final double ROAD_WIDTH = 150;

    private static final int CURVE_SMOOTHNESS = 15;

    private static final double BYPASS_ROAD_WIDTH = 115;

    private static final double BYPASS_START_X = 700;
    private static final double BYPASS_END_X = 1100;

    private static final double BYPASS_COLLISION_LIMIT =
            BYPASS_ROAD_WIDTH / 2.0 - 8.0;

    private final double[] controlPoints = {
            250, 250,
            650, 250,
            1050, 250,
            1450, 250,

            1650, 320,
            1780, 480,
            1750, 650,
            1600, 760,

            1250, 800,
            900, 800,

            750, 740,
            650, 620,
            500, 600,
            380, 700,

            300, 850,
            350, 1000,
            500, 1100,

            850, 1150,
            1200, 1150,

            1400, 1080,
            1550, 950,
            1750, 980,
            1900, 1120,

            2050, 1250,
            2000, 1400,
            1800, 1450,
            1500, 1400,

            1200, 1450,
            900, 1400,
            600, 1350,

            400, 1300,
            220, 1150,
            140, 1000,
            110, 820,
            110, 650,
            130, 480,
            180, 330
    };

    private final double[] trackPoints;
    private final double[] upperBypass;
    private final double[] lowerBypass;

    private final Random random = new Random(12);

    public TrackMap() {

        setPrefSize(MAP_WIDTH, MAP_HEIGHT);
        setMinSize(MAP_WIDTH, MAP_HEIGHT);

        trackPoints = generateSmoothTrack();

        upperBypass = generateBypass(100);
        lowerBypass = generateBypass(400);

        drawGrass();
        drawDecorations();
        drawTrack();

        drawBypassRoutes();
        drawCentralIsland();
        drawRockFormation();

        drawTrees();
    }

    private double[] generateSmoothTrack() {

        List<Double> points = new ArrayList<>();

        int count = controlPoints.length / 2;

        for (int i = 0; i < count; i++) {

            int p0 = (i - 1 + count) % count;
            int p1 = i;
            int p2 = (i + 1) % count;
            int p3 = (i + 2) % count;

            double x0 = controlPoints[p0 * 2];
            double y0 = controlPoints[p0 * 2 + 1];

            double x1 = controlPoints[p1 * 2];
            double y1 = controlPoints[p1 * 2 + 1];

            double x2 = controlPoints[p2 * 2];
            double y2 = controlPoints[p2 * 2 + 1];

            double x3 = controlPoints[p3 * 2];
            double y3 = controlPoints[p3 * 2 + 1];

            for (int j = 0; j < CURVE_SMOOTHNESS; j++) {

                double t = (double) j / CURVE_SMOOTHNESS;

                double t2 = t * t;
                double t3 = t2 * t;

                double x = 0.5 * (
                        2 * x1
                        + (-x0 + x2) * t
                        + (2 * x0 - 5 * x1 + 4 * x2 - x3) * t2
                        + (-x0 + 3 * x1 - 3 * x2 + x3) * t3
                );

                double y = 0.5 * (
                        2 * y1
                        + (-y0 + y2) * t
                        + (2 * y0 - 5 * y1 + 4 * y2 - y3) * t2
                        + (-y0 + 3 * y1 - 3 * y2 + y3) * t3
                );

                points.add(x);
                points.add(y);
            }
        }

        points.add(controlPoints[0]);
        points.add(controlPoints[1]);

        double[] result = new double[points.size()];

        for (int i = 0; i < points.size(); i++) {
            result[i] = points.get(i);
        }

        return result;
    }

    private double[] generateBypass(double middleY) {

        List<Double> points = new ArrayList<>();

        double startX = BYPASS_START_X;
        double startY = 250;

        double control1X = 760;
        double control1Y = middleY;

        double control2X = 1040;
        double control2Y = middleY;

        double endX = BYPASS_END_X;
        double endY = 250;

        int samples = 100;

        for (int i = 0; i <= samples; i++) {

            double t = (double) i / samples;
            double inverse = 1 - t;

            double x =
                    inverse * inverse * inverse * startX
                    + 3 * inverse * inverse * t * control1X
                    + 3 * inverse * t * t * control2X
                    + t * t * t * endX;

            double y =
                    inverse * inverse * inverse * startY
                    + 3 * inverse * inverse * t * control1Y
                    + 3 * inverse * t * t * control2Y
                    + t * t * t * endY;

            points.add(x);
            points.add(y);
        }

        double[] result = new double[points.size()];

        for (int i = 0; i < points.size(); i++) {
            result[i] = points.get(i);
        }

        return result;
    }

    private void drawGrass() {

        Rectangle grass = new Rectangle(
                0, 0, MAP_WIDTH, MAP_HEIGHT
        );

        grass.setFill(Color.web("#315D32"));

        getChildren().add(grass);

        for (int i = 0; i < 700; i++) {

            double x = random.nextDouble() * MAP_WIDTH;
            double y = random.nextDouble() * MAP_HEIGHT;

            if (distanceToTrack(x, y) > ROAD_WIDTH / 2 + 45) {

                Circle detail = new Circle(
                        x,
                        y,
                        random.nextDouble() * 2 + 1
                );

                detail.setFill(
                        random.nextBoolean()
                                ? Color.web("#3B7138", 0.55)
                                : Color.web("#244D2A", 0.55)
                );

                getChildren().add(detail);
            }
        }
    }

    private void drawDecorations() {

        for (int i = 0; i < 180; i++) {

            double x = random.nextDouble() * MAP_WIDTH;
            double y = random.nextDouble() * MAP_HEIGHT;

            if (distanceToTrack(x, y) > ROAD_WIDTH / 2 + 65) {

                Circle detail = new Circle(
                        x,
                        y,
                        random.nextDouble() * 5 + 2
                );

                detail.setFill(Color.web("#426B36", 0.55));

                getChildren().add(detail);
            }
        }
    }

    private void drawTrack() {

        Path outerBarrier = createTrackPath();

        outerBarrier.setStroke(Color.web("#292D30"));
        outerBarrier.setStrokeWidth(ROAD_WIDTH + 35);
        outerBarrier.setFill(Color.TRANSPARENT);

        outerBarrier.setStrokeLineCap(StrokeLineCap.ROUND);
        outerBarrier.setStrokeLineJoin(StrokeLineJoin.ROUND);

        getChildren().add(outerBarrier);

        Path asphalt = createTrackPath();

        asphalt.setStroke(Color.web("#454B50"));
        asphalt.setStrokeWidth(ROAD_WIDTH);
        asphalt.setFill(Color.TRANSPARENT);

        asphalt.setStrokeLineCap(StrokeLineCap.ROUND);
        asphalt.setStrokeLineJoin(StrokeLineJoin.ROUND);

        getChildren().add(asphalt);

        Path edge = createTrackPath();

        edge.setStroke(Color.web("#E5E5E5"));
        edge.setStrokeWidth(4);
        edge.setFill(Color.TRANSPARENT);
        edge.setStrokeLineCap(StrokeLineCap.ROUND);

        getChildren().add(edge);

        Path centerLine = createTrackPath();

        centerLine.setStroke(Color.web("#F2D35C"));
        centerLine.setStrokeWidth(3);

        centerLine.getStrokeDashArray().setAll(
                22.0, 18.0
        );

        centerLine.setFill(Color.TRANSPARENT);
        centerLine.setStrokeLineCap(StrokeLineCap.BUTT);

        getChildren().add(centerLine);
    }

    private void drawBypassRoutes() {

        drawSingleBypass(100);
        drawSingleBypass(400);
    }

    private void drawSingleBypass(double curveY) {

        Path barrier = createBypassPath(curveY);

        barrier.setStroke(Color.web("#292D30"));
        barrier.setStrokeWidth(BYPASS_ROAD_WIDTH + 35);

        barrier.setFill(Color.TRANSPARENT);

        barrier.setStrokeLineCap(StrokeLineCap.BUTT);
        barrier.setStrokeLineJoin(StrokeLineJoin.ROUND);

        Path asphalt = createBypassPath(curveY);

        asphalt.setStroke(Color.web("#454B50"));
        asphalt.setStrokeWidth(BYPASS_ROAD_WIDTH);

        asphalt.setFill(Color.TRANSPARENT);
        asphalt.setStrokeLineCap(StrokeLineCap.BUTT);
        asphalt.setStrokeLineJoin(StrokeLineJoin.ROUND);

        Path edge = createBypassPath(curveY);

        edge.setStroke(Color.web("#E5E5E5"));
        edge.setStrokeWidth(4);

        edge.setFill(Color.TRANSPARENT);
        edge.setStrokeLineCap(StrokeLineCap.BUTT);

        Path center = createBypassPath(curveY);

        center.setStroke(Color.web("#F2D35C"));
        center.setStrokeWidth(3);

        center.getStrokeDashArray().setAll(
                22.0, 18.0
        );

        center.setFill(Color.TRANSPARENT);
        center.setStrokeLineCap(StrokeLineCap.BUTT);

        getChildren().addAll(
                barrier,
                asphalt,
                edge,
                center
        );
    }

    private Path createBypassPath(double curveY) {

        Path path = new Path();

        path.getElements().add(
                new MoveTo(BYPASS_START_X, 250)
        );

        path.getElements().add(
                new CubicCurveTo(
                        760,
                        curveY,
                        1040,
                        curveY,
                        BYPASS_END_X,
                        250
                )
        );

        return path;
    }

    private void drawCentralIsland() {

        Group island = new Group();

        Ellipse shadow = new Ellipse(
                900,
                255,
                63,
                46
        );

        shadow.setFill(
                Color.web("#172A1A", 0.5)
        );

        Ellipse grassIsland = new Ellipse(
                900,
                250,
                58,
                42
        );

        grassIsland.setFill(Color.web("#315D32"));

        grassIsland.setStroke(Color.web("#292D30"));
        grassIsland.setStrokeWidth(4);

        Ellipse innerGrass = new Ellipse(
                900,
                250,
                51,
                35
        );

        innerGrass.setFill(Color.web("#376C37"));

        innerGrass.setStroke(Color.web("#54824A"));
        innerGrass.setStrokeWidth(2);

        island.getChildren().addAll(
                shadow,
                grassIsland,
                innerGrass
        );

        getChildren().add(island);
    }

    private Path createTrackPath() {

        Path path = new Path();

        path.getElements().add(
                new MoveTo(
                        trackPoints[0],
                        trackPoints[1]
                )
        );

        for (int i = 2; i < trackPoints.length; i += 2) {

            path.getElements().add(
                    new LineTo(
                            trackPoints[i],
                            trackPoints[i + 1]
                    )
            );
        }

        path.getElements().add(new ClosePath());

        return path;
    }

    private void drawRockFormation() {

        Group rocks = new Group();

        Ellipse mainRock = new Ellipse(
                900,
                250,
                44,
                31
        );

        mainRock.setFill(Color.web("#68645D"));

        mainRock.setStroke(Color.web("#383631"));
        mainRock.setStrokeWidth(4);

        rocks.getChildren().add(mainRock);

        addRock(870, 228, 20, 14, rocks);
        addRock(928, 226, 18, 13, rocks);
        addRock(868, 267, 17, 12, rocks);
        addRock(930, 268, 20, 14, rocks);

        Ellipse highlight1 = new Ellipse(
                890,
                239,
                13,
                6
        );

        highlight1.setFill(
                Color.web("#A29B8D", 0.65)
        );

        Ellipse highlight2 = new Ellipse(
                920,
                255,
                10,
                5
        );

        highlight2.setFill(
                Color.web("#A29B8D", 0.55)
        );

        rocks.getChildren().addAll(
                highlight1,
                highlight2
        );

        getChildren().add(rocks);
    }

    private void addRock(
            double x,
            double y,
            double radiusX,
            double radiusY,
            Group group) {

        Ellipse rock = new Ellipse(
                x,
                y,
                radiusX,
                radiusY
        );

        rock.setFill(Color.web("#777269"));

        rock.setStroke(Color.web("#403D38"));
        rock.setStrokeWidth(3);

        group.getChildren().add(rock);
    }

    private void drawTrees() {

        double[][] positions = {
                {300, 400}, {420, 420}, {550, 430},
                {700, 420}, {1100, 420}, {1250, 420},
                {1500, 470}, {1850, 550}, {1900, 700},
                {1800, 850}, {1500, 900}, {1100, 950},
                {700, 950}, {400, 1050}, {250, 1200},
                {700, 1250}, {1050, 1300}, {1400, 1300},
                {1750, 1320}, {2100, 1050}
        };

        for (double[] position : positions) {

            double x = position[0];
            double y = position[1];

            if (distanceToTrack(x, y) > ROAD_WIDTH / 2 + 55) {
                drawTree(x, y);
            }
        }
    }

    private void drawTree(double x, double y) {

        Circle shadow = new Circle(
                x + 5,
                y + 7,
                19
        );

        shadow.setFill(Color.web("#172A1A", 0.4));

        Circle trunk = new Circle(
                x,
                y,
                8
        );

        trunk.setFill(Color.web("#65452C"));

        Circle leaves = new Circle(
                x,
                y - 5,
                19
        );

        leaves.setFill(Color.web("#174D27"));

        leaves.setStroke(Color.web("#103A20"));
        leaves.setStrokeWidth(2);

        Circle highlight = new Circle(
                x - 6,
                y - 11,
                7
        );

        highlight.setFill(
                Color.web("#3C7737", 0.75)
        );

        getChildren().addAll(
                shadow,
                trunk,
                leaves,
                highlight
        );
    }

    // ==========================================
    // COLLISION DISTANCE
    // ==========================================

    public double distanceToTrack(double x, double y) {

        /*
         * IMPORTANT:
         * The bypass routes are only used in the central
         * upper section of the map.
         *
         * Previously, the bypass calculation was selected
         * using X alone. This incorrectly affected the
         * lower road near checkpoint 3.
         */

        boolean insideBypassRegion =
                x >= BYPASS_START_X - 30 &&
                x <= BYPASS_END_X + 30 &&
                y >= 50 &&
                y <= 500;

        if (insideBypassRegion) {

            double upperDistance =
                    distanceToPolyline(x, y, upperBypass);

            double lowerDistance =
                    distanceToPolyline(x, y, lowerBypass);

            double actualDistance = Math.min(
                    upperDistance,
                    lowerDistance
            );

            return actualDistance *
                    ((ROAD_WIDTH / 2.0 - 2.0)
                            / BYPASS_COLLISION_LIMIT);
        }

        return distanceToPolyline(
                x,
                y,
                trackPoints
        );
    }

    private double distanceToPolyline(
            double x,
            double y,
            double[] points) {

        double minimumDistance = Double.MAX_VALUE;

        for (int i = 0; i < points.length - 2; i += 2) {

            double distance = distanceToSegment(
                    x,
                    y,
                    points[i],
                    points[i + 1],
                    points[i + 2],
                    points[i + 3]
            );

            minimumDistance = Math.min(
                    minimumDistance,
                    distance
            );
        }

        return minimumDistance;
    }

    private double distanceToSegment(
            double px,
            double py,
            double x1,
            double y1,
            double x2,
            double y2) {

        double dx = x2 - x1;
        double dy = y2 - y1;

        double lengthSquared =
                dx * dx + dy * dy;

        if (lengthSquared == 0) {

            return Math.hypot(
                    px - x1,
                    py - y1
            );
        }

        double t = (
                (px - x1) * dx +
                (py - y1) * dy
        ) / lengthSquared;

        t = Math.max(
                0,
                Math.min(1, t)
        );

        double closestX = x1 + t * dx;
        double closestY = y1 + t * dy;

        return Math.hypot(
                px - closestX,
                py - closestY
        );
    }

    public boolean isInsideRockFormation(
            double x,
            double y) {

        double normalizedX =
                (x - 900) / 53.0;

        double normalizedY =
                (y - 250) / 39.0;

        return normalizedX * normalizedX
                + normalizedY * normalizedY <= 1.0;
    }

    public double[] getTrackPoints() {

        return trackPoints.clone();
    }
}