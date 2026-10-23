package rna;

import game.Bird;
import game.GamePanel;

import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Population {
    private static final String BEST_BIRD_FILE = "best_bird.nn";
    private static final int SIZE = Integer.getInteger("flappy.population.size", 30000);

    private static NeuralNetwork theBest;
    private static int bestScore = -1;

    private final List<Bird> birds;
    private boolean playerDead;

    public Population() {
        if (game.FlappyBird.USER_PLAYING && game.FlappyBird.PLAYER_VS_AI) {
            theBest = readNetworkIfAvailable(BEST_BIRD_FILE);
        }

        int populationSize = game.FlappyBird.USER_PLAYING
                ? (game.FlappyBird.PLAYER_VS_AI ? 2 : 1)
                : SIZE;
        birds = new ArrayList<>(populationSize);
        if (game.FlappyBird.USER_PLAYING) {
            birds.add(new Bird(true));
            if (game.FlappyBird.PLAYER_VS_AI && theBest != null) {
                birds.add(createAiBird());
            }
        } else {
            for (int i = 0; i < populationSize; i++) {
                birds.add(new Bird());
            }
        }
    }

    public List<Bird> getBirds() {
        return birds;
    }

    public void update() {
        if (game.FlappyBird.USER_PLAYING && playerDead) {
            return;
        }

        for (Bird bird : birds) {
            bird.update(bird.isPlayerControlled());
        }

        if (game.FlappyBird.USER_PLAYING) {
            if (!birds.isEmpty() && birds.get(0).isPlayerControlled() && birds.get(0).verifyCollision()) {
                playerDead = true;
            }
            return;
        }

        birds.removeIf(b -> {
            if (b.verifyCollision() && b.getScore() > bestScore) {
                theBest = b.getNeuralNetwork();
                bestScore = b.getScore();
                return true;
            } else if (b.verifyCollision()) {
                return true;
            }

            return false;
        });

        if (birds.isEmpty()) {
            for (int i = 0; i < SIZE; i++) {
                birds.add(new Bird(theBest));
                GamePanel.reset();
            }
        }
    }

    public void flapPlayer() {
        if (game.FlappyBird.USER_PLAYING && playerDead) {
            restartPlayer();
        } else if (game.FlappyBird.USER_PLAYING && !birds.isEmpty()) {
            birds.get(0).flap();
        }
    }

    public boolean isPlayerDead() {
        return playerDead;
    }

    private void restartPlayer() {
        birds.clear();
        birds.add(new Bird(true));
        if (game.FlappyBird.PLAYER_VS_AI && theBest != null) {
            birds.add(createAiBird());
        }
        playerDead = false;
        GamePanel.reset();
    }

    private Bird createAiBird() {
        return theBest == null ? new Bird() : new Bird(theBest, false);
    }

    public void draw(Graphics g) {
        for (Bird bird : birds) {
            bird.draw(g);
        }
    }

    public void saveBest(String filename) {
        NeuralNetwork networkToSave = theBest;
        if (networkToSave == null && game.FlappyBird.PLAYER_VS_AI && birds.size() > 1) {
            networkToSave = birds.get(1).getNeuralNetwork();
        }
        if (networkToSave == null && !game.FlappyBird.PLAYER_VS_AI && !birds.isEmpty()) {
            networkToSave = birds.get(0).getNeuralNetwork();
        }
        if (networkToSave == null) {
            throw new IllegalStateException("Ainda não existe uma RNA para salvar.");
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(networkToSave);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível salvar a RNA em " + filename, e);
        }
    }

    public void loadBest(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            theBest = (NeuralNetwork) ois.readObject();
            playerDead = false;
            birds.clear();
            if (game.FlappyBird.USER_PLAYING) {
                birds.add(new Bird(theBest, false, true));
                if (game.FlappyBird.PLAYER_VS_AI) {
                    birds.add(new Bird(theBest, false));
                }
            } else {
                for (int i = 0; i < SIZE; i++) {
                    birds.add(new Bird(theBest, false));
                }
            }
            GamePanel.reset();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new IllegalStateException("Não foi possível carregar a RNA de " + filename, e);
        }
    }

    private NeuralNetwork readNetworkIfAvailable(String filename) {
        File modelFile = new File(filename);
        if (!modelFile.isFile()) {
            return null;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(modelFile))) {
            return (NeuralNetwork) ois.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new IllegalStateException("Não foi possível carregar a RNA de " + filename, e);
        }
    }
}
