package game;

import rna.NeuralNetwork;

import javax.swing.*;
import java.awt.*;
import java.awt.AlphaComposite;

public class Bird {
    private static final byte SIZE = 25;
    private static final byte MAX_VELOCITY = 8;
    private static final byte FLAP_STRENGTH = 13;
    private static final Image BIRD_IMAGE = new ImageIcon("src/game/img/bird.png").getImage();

    private final short X;
    private final NeuralNetwork neuralNetwork;
    private final boolean playerControlled;
    private final Rectangle bound;
    private final double[] inputs = new double[5];

    private short y;
    private byte velocity = 0;
    private int score = 0;
    private PipePair nextPipe;

    public Bird() {
        this(false);
    }

    public Bird(boolean playerControlled) {
        this.X = (short) ((Math.random() * 50) + FlappyBird.WIDTH / 10);
        this.y = FlappyBird.HEIGHT / 3;
        this.bound = new Rectangle(X, y, SIZE, SIZE);
        this.neuralNetwork = new NeuralNetwork((byte) 5, (byte) 5);
        this.playerControlled = playerControlled;
    }

    public Bird(NeuralNetwork neuralNetwork) {
        this(neuralNetwork, true, false);
    }

    public Bird(NeuralNetwork neuralNetwork, boolean mutate) {
        this(neuralNetwork, mutate, false);
    }

    public Bird(NeuralNetwork neuralNetwork, boolean mutate, boolean playerControlled) {
        this.X = (short) ((Math.random() * 50) + FlappyBird.WIDTH / 10);
        this.y = FlappyBird.HEIGHT / 3;
        this.bound = new Rectangle(X, y, SIZE, SIZE);
        this.neuralNetwork = mutate
                ? new NeuralNetwork(neuralNetwork, 0.1, 0.5)
                : new NeuralNetwork(neuralNetwork, 0, 0);
        this.playerControlled = playerControlled;
    }

    public void draw(Graphics g) {
        Graphics2D graphics = (Graphics2D) g.create();
        if (FlappyBird.USER_PLAYING && FlappyBird.PLAYER_VS_AI) {
            Color markerColor = playerControlled ? new Color(40, 220, 90) : new Color(255, 150, 30);
            graphics.setColor(new Color(markerColor.getRed(), markerColor.getGreen(), markerColor.getBlue(), 85));
            graphics.fillOval(X - 5, y - 5, SIZE + 10, SIZE + 10);
            graphics.setColor(markerColor);
            graphics.setStroke(new BasicStroke(3));
            graphics.drawOval(X - 5, y - 5, SIZE + 10, SIZE + 10);
        }

        float opacity = playerControlled ? 1.0f : 0.7f;
        graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
        graphics.drawImage(BIRD_IMAGE, X, y, SIZE, SIZE, null);
        graphics.dispose();
    }

    public void update() {
        update(false);
    }

    public void update(boolean playerControlled) {
        velocity = (byte) Math.min(velocity + 1, MAX_VELOCITY);
        y += velocity;

        nextPipe = GamePanel.getNextPipe(this);
        if (GamePanel.isInGoodZone(X, y, SIZE)) {
            score++;
        }

        if (!playerControlled && neuralNetwork.predict(getInputs(nextPipe))) {
            flap();
        }
    }

    public void flap() {
        velocity = -FLAP_STRENGTH;
    }

    public boolean verifyCollision() {
        if (GamePanel.collidesWithPipe(X, y, SIZE)) {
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

    public boolean isPlayerControlled() {
        return playerControlled;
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