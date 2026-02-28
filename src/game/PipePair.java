package game;

import java.awt.*;

public class PipePair {
    private final Pipe topPipe;
    private final Pipe bottomPipe;
    private final int gap;
    private final int pipeOpeningY;

    public PipePair(int gap, int pipeOpeningY) {
        this.gap = gap;
        this.pipeOpeningY = pipeOpeningY;

        this.topPipe = new Pipe(pipeOpeningY, 0, true);
        this.bottomPipe = new Pipe(FlappyBird.HEIGHT - pipeOpeningY - gap, pipeOpeningY + gap, false);
    }

    public void draw(Graphics g) {
        topPipe.draw(g);
        bottomPipe.draw(g);
    }

    public void update() {
        topPipe.update();
        bottomPipe.update();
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