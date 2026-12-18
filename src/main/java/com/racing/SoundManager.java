package com.racing;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {

    private static MediaPlayer backgroundMusic;

    private static EngineSound enginePlayer1;
    private static EngineSound enginePlayer2;

    private static final Map<String, AudioClip> sounds =
            new HashMap<>();

    // Engine audio update interval: 50 milliseconds
    private static final long ENGINE_UPDATE_INTERVAL = 50_000_000L;

    // Engine activation and deactivation thresholds
    private static final double ENGINE_START_SPEED = 2.0;
    private static final double ENGINE_STOP_SPEED = 1.2;

    // Engine sound smoothing
    private static final double SMOOTHING_FACTOR = 0.25;

    // ==========================================
    // ENGINE SOUND CLASS
    // ==========================================

    private static class EngineSound {

        private final MediaPlayer player;

        private double currentVolume = 0.0;
        private double currentRate = 0.8;

        private long lastUpdateTime = 0;

        private boolean active = false;

        private EngineSound(MediaPlayer player) {
            this.player = player;
        }
    }

    // ==========================================
    // LOAD SOUND EFFECT
    // ==========================================

    private static AudioClip loadSound(String fileName) {

        try {

            AudioClip sound = sounds.get(fileName);

            if (sound != null) {
                return sound;
            }

            URL resource = SoundManager.class.getResource(
                    "/sounds/" + fileName
            );

            if (resource == null) {
                System.out.println("SOUND NOT FOUND: " + fileName);
                return null;
            }

            sound = new AudioClip(resource.toExternalForm());

            sound.setVolume(0.8);

            sounds.put(fileName, sound);

            return sound;

        } catch (Exception e) {

            System.out.println("SOUND ERROR: " + fileName);
            e.printStackTrace();

            return null;
        }
    }

    // ==========================================
    // PLAY SOUND EFFECT
    // ==========================================

    public static void playSound(String fileName) {

        AudioClip sound = loadSound(fileName);

        if (sound != null) {
            sound.play();
        }
    }

    // ==========================================
    // BACKGROUND MUSIC
    // ==========================================

    public static void playBackgroundMusic() {

        try {

            if (backgroundMusic != null &&
                    backgroundMusic.getStatus() ==
                            MediaPlayer.Status.PLAYING) {
                return;
            }

            stopBackgroundMusic();

            URL resource = SoundManager.class.getResource(
                    "/sounds/background.wav"
            );

            if (resource == null) {
                System.out.println("BACKGROUND MUSIC NOT FOUND!");
                return;
            }

            Media media = new Media(resource.toExternalForm());

            MediaPlayer player = new MediaPlayer(media);

            backgroundMusic = player;

            player.setCycleCount(MediaPlayer.INDEFINITE);

            player.setVolume(0.35);

            player.setOnError(() -> {
                System.out.println(
                        "BACKGROUND MUSIC ERROR: " +
                                player.getError()
                );
            });

            player.play();

        } catch (Exception e) {

            System.out.println("BACKGROUND MUSIC ERROR!");
            e.printStackTrace();
        }
    }

    // ==========================================
    // STOP BACKGROUND MUSIC
    // ==========================================

    public static void stopBackgroundMusic() {

        if (backgroundMusic != null) {

            backgroundMusic.stop();
            backgroundMusic.dispose();

            backgroundMusic = null;
        }
    }

    // ==========================================
    // CREATE ENGINE PLAYER
    // ==========================================

    private static EngineSound createEnginePlayer() {

        try {

            URL resource = SoundManager.class.getResource(
                    "/sounds/engine.wav"
            );

            if (resource == null) {
                System.out.println("ENGINE SOUND NOT FOUND!");
                return null;
            }

            Media media = new Media(resource.toExternalForm());

            MediaPlayer player = new MediaPlayer(media);

            player.setCycleCount(MediaPlayer.INDEFINITE);

            player.setVolume(0);

            player.setOnError(() -> {
                System.out.println(
                        "ENGINE ERROR: " + player.getError()
                );
            });

            return new EngineSound(player);

        } catch (Exception e) {

            System.out.println("ENGINE SOUND ERROR!");
            e.printStackTrace();

            return null;
        }
    }

    // ==========================================
    // GET ENGINE PLAYER
    // ==========================================

    private static EngineSound getEnginePlayer(int playerNumber) {

        if (playerNumber == 1) {

            if (enginePlayer1 == null) {
                enginePlayer1 = createEnginePlayer();
            }

            return enginePlayer1;
        }

        if (playerNumber == 2) {

            if (enginePlayer2 == null) {
                enginePlayer2 = createEnginePlayer();
            }

            return enginePlayer2;
        }

        return null;
    }

    // ==========================================
    // UPDATE ENGINE SOUND
    // ==========================================

    public static void updateEngineSound(
            int playerNumber,
            double speed,
            double maxSpeed) {

        EngineSound engine = getEnginePlayer(playerNumber);

        if (engine == null) {
            return;
        }

        if (maxSpeed <= 0) {
            stopEngine(engine);
            return;
        }

        // Make sure speed is valid
        speed = Math.max(0, speed);

        // Stop engine when the vehicle is almost stationary
        if (speed <= ENGINE_STOP_SPEED) {

            stopEngine(engine);

            return;
        }

        // Calculate normalized speed
        double ratio = Math.min(speed / maxSpeed, 1.0);

        // Target engine sound properties
        double targetRate = 0.8 + ratio * 0.7;

        double targetVolume = 0.2 + ratio * 0.5;

        // Start engine only once
        if (!engine.active) {

            engine.active = true;

            engine.currentVolume = 0.0;
            engine.currentRate = targetRate;

            engine.player.setRate(targetRate);
            engine.player.setVolume(0.0);

            engine.player.play();

            engine.lastUpdateTime = System.nanoTime();

            return;
        }

        // Avoid updating audio properties every frame
        long currentTime = System.nanoTime();

        if (currentTime - engine.lastUpdateTime <
                ENGINE_UPDATE_INTERVAL) {
            return;
        }

        engine.lastUpdateTime = currentTime;

        // Smooth volume changes
        engine.currentVolume +=
                (targetVolume - engine.currentVolume)
                        * SMOOTHING_FACTOR;

        // Smooth engine pitch changes
        engine.currentRate +=
                (targetRate - engine.currentRate)
                        * SMOOTHING_FACTOR;

        // Apply smooth changes
        engine.player.setVolume(engine.currentVolume);

        engine.player.setRate(engine.currentRate);
    }

    // ==========================================
    // STOP ONE ENGINE
    // ==========================================

    private static void stopEngine(EngineSound engine) {

        if (engine == null || !engine.active) {
            return;
        }

        engine.active = false;

        engine.currentVolume = 0.0;

        engine.player.setVolume(0.0);

        engine.player.pause();
    }

    // ==========================================
    // STOP ENGINE SOUNDS
    // ==========================================

    public static void stopEngineSounds() {

        stopEngine(enginePlayer1);
        stopEngine(enginePlayer2);
    }

    // ==========================================
    // STOP ALL RACE AUDIO
    // ==========================================

    public static void stopAllRaceAudio() {

        stopEngineSounds();

        stopBackgroundMusic();
    }

    // ==========================================
    // CLEANUP ALL AUDIO
    // ==========================================

    public static void disposeAll() {

        stopAllRaceAudio();

        if (enginePlayer1 != null) {

            enginePlayer1.player.dispose();

            enginePlayer1 = null;
        }

        if (enginePlayer2 != null) {

            enginePlayer2.player.dispose();

            enginePlayer2 = null;
        }

        for (AudioClip sound : sounds.values()) {
            sound.stop();
        }

        sounds.clear();
    }
}