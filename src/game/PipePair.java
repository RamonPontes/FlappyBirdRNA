package game;

import java.awt.*;

public class PipePair {
    private final Pipe topPipe;
    private final Pipe bottomPipe;
    private final int gap;
    private final int baseOpeningY;
    private final int movementAmplitude;
    private final double movementSpeed;
    private int pipeOpeningY;
    private double movementPhase;
    private static final int MIN_OPENING_Y = 100;

    public PipePair(int gap, int pipeOpeningY) {
        this.gap = gap;
        this.movementAmplitude = FlappyBird.PIPE_MOVEMENT_MIN_AMPLITUDE +
                (int) (Math.random() * (FlappyBird.PIPE_MOVEMENT_MAX_AMPLITUDE -
                        FlappyBird.PIPE_MOVEMENT_MIN_AMPLITUDE + 1));
        this.movementSpeed = FlappyBird.PIPE_MOVEMENT_MIN_SPEED +
                Math.random() * (FlappyBird.PIPE_MOVEMENT_MAX_SPEED -
                        FlappyBird.PIPE_MOVEMENT_MIN_SPEED);
        int maxOpeningY = FlappyBird.HEIGHT - gap - MIN_OPENING_Y;
        this.baseOpeningY = Math.max(MIN_OPENING_Y + movementAmplitude,
                Math.min(pipeOpeningY, maxOpeningY - movementAmplitude));
        this.pipeOpeningY = baseOpeningY;
        this.movementPhase = Math.random() * Math.PI * 2;

        this.topPipe = new Pipe(this.pipeOpeningY, 0, true);
        this.bottomPipe = new Pipe(FlappyBird.HEIGHT - this.pipeOpeningY - gap,
                this.pipeOpeningY + gap, false);
    }

    public void draw(Graphics g) {
        topPipe.draw(g);
        bottomPipe.draw(g);
    }

    public void update() {
        topPipe.update();
        bottomPipe.update();

        if (FlappyBird.PIPE_MOVEMENT_ENABLED) {
            movementPhase += movementSpeed;
            pipeOpeningY = baseOpeningY + (int) (Math.sin(movementPhase) * movementAmplitude);

            topPipe.setHeight(pipeOpeningY);
            bottomPipe.setHeight(FlappyBird.HEIGHT - pipeOpeningY - gap);
            bottomPipe.setY(pipeOpeningY + gap);
        }
    }

    public Rectangle getGoodZoneBounds(int startX) {
        return new Rectangle(
                startX,
                pipeOpeningY,
                topPipe.getX() + Pipe.WIDTH - startX,
                gap
        );
    }

    public boolean isOffScreen() {
        return topPipe.getX() + Pipe.WIDTH < 0;
    }

    public Pipe getTopPipe() {
        return topPipe;
    }

    public Pipe getBottomPipe() {
        return bottomPipe;
    }

    public int getPipeOpeningY() {
        return pipeOpeningY;
    }

    public int getPipeClosingY() {
        return pipeOpeningY + gap;
    }
}