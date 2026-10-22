package game;

import rna.NeuralNetwork;

import javax.swing.*;
import java.awt.*;

public class Bird {
    private static final byte SIZE = 40;
    private static final byte MAX_VELOCITY = 8;
    private static final byte FLAP_STRENGTH = 10;
    private static final Image BIRD_IMAGE = new ImageIcon("src/game/img/bird.png").getImage();

    private final short X;
    private final NeuralNetwork neuralNetwork;
    private final Rectangle bound;
    private final double[] inputs = new double[5];

    private short y;
    private byte velocity = 0;
    private int score = 0;
    private PipePair nextPipe;

    public Bird() {
        this.X = (short) ((Math.random() * 50) + FlappyBird.WIDTH / 10);
        this.y = FlappyBird.HEIGHT / 3;
        this.bound = new Rectangle(X, y, SIZE, SIZE);
        this.neuralNetwork = new NeuralNetwork((byte) 5, (byte) 5);
    }

    public Bird(NeuralNetwork neuralNetwork) {
        this.X = (short) ((Math.random() * 50) + FlappyBird.WIDTH / 10);
        this.y = FlappyBird.HEIGHT / 3;
        this.bound = new Rectangle(X, y, SIZE, SIZE);
        this.neuralNetwork = new NeuralNetwork(neuralNetwork, 0.1, 0.5);
    }

    public void draw(Graphics g) {
        g.drawImage(BIRD_IMAGE, X, y, SIZE, SIZE, null);
    }

    public void update() {
        velocity = (byte) Math.min(velocity + 1, MAX_VELOCITY);
        y += velocity;

        nextPipe = GamePanel.getNextPipe(this);
        if (GamePanel.isInGoodZone(X, y, SIZE)) {
            score++;
        }

        if (neuralNetwork.predict(getInputs(nextPipe))) flap();
    }

    public void flap() {
        velocity = -FLAP_STRENGTH;
    }

    public boolean verifyCollision() {
        if (nextPipe != null &&
                (nextPipe.getTopPipe().intersects(X, y, SIZE, SIZE) ||
                        nextPipe.getBottomPipe().intersects(X, y, SIZE, SIZE))) {
            return true;
        }

        return y + SIZE >= FlappyBird.HEIGHT || y <= 0;
    }

    public Rectangle getBound() {
        bound.setLocation(X, y);
        return bound;
    }

    public int getX() {
        return X;
    }

    public int getScore() {
        return score;
    }

    public NeuralNetwork getNeuralNetwork() {
        return neuralNetwork;
    }

    public void drawInputs(Graphics g) {
        double[] inputs = getInputs(nextPipe);

        g.setColor(Color.WHITE);
        g.drawString("Y: " + inputs[0], X + SIZE + 5, y);
        g.drawString("Velocity: " + inputs[1], X + SIZE + 5, y + 15);
        g.drawString("Next Pipe X: " + inputs[2], X + SIZE + 5, y + 30);
        g.drawString("Next Pipe Opening Y: " + inputs[3], X + SIZE + 5, y + 45);
        g.drawString("Next Pipe Bottom Y: " + inputs[4], X + SIZE + 5, y + 60);
        g.drawString("Score: " + score, X + SIZE + 5, y + 75);

        short birdCenterY = (short) inputs[0];
        short birdCenterX = (short) (X + SIZE / 2);
        g.setColor(Color.YELLOW);

        g.drawLine(birdCenterX, birdCenterY, birdCenterX, 0);
        g.drawLine(birdCenterX, birdCenterY, (int) inputs[2], (int) inputs[3]);
        g.drawLine(birdCenterX, birdCenterY, (int) inputs[2], (int) inputs[4]);
        g.drawLine(birdCenterX, birdCenterY, (int) inputs[2], birdCenterY);
    }

    private double[] getInputs(PipePair nextPipe) {
        double nextPipeX = nextPipe != null ? nextPipe.getTopPipe().getX() : FlappyBird.WIDTH;
        double nextPipeOpeningY = nextPipe != null ? nextPipe.getPipeOpeningY() : FlappyBird.HEIGHT / 2.0;
        double nextPipeBottomY = nextPipe != null ? nextPipe.getPipeClosingY() : FlappyBird.HEIGHT / 2.0;

        inputs[0] = y + SIZE / 2.0;
        inputs[1] = velocity;
        inputs[2] = nextPipeX;
        inputs[3] = nextPipeOpeningY;
        inputs[4] = nextPipeBottomY;
        return inputs;
    }
}