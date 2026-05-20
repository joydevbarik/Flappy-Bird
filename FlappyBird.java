import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {

    int WIDTH = 1200;
    int HEIGHT = 750;

    int birdX = 220;
    int birdY = 300;

    int birdWidth = 70;
    int birdHeight = 50;

    int velocity = 0;
    int gravity = 1;

    int pipeWidth = 100;
    int gap = 280;

    int score = 0;

    boolean gameOver = false;

    Timer timer;

    Random random = new Random();

    ArrayList<Rectangle> pipes = new ArrayList<>();

    ArrayList<Point> stars = new ArrayList<>();

    ArrayList<Point> clouds = new ArrayList<>();

    public FlappyBird() {

        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));

        this.setFocusable(true);

        this.addKeyListener(this);

        for (int i = 0; i < 120; i++) {

            stars.add(new Point(
                    random.nextInt(WIDTH),
                    random.nextInt(HEIGHT)
            ));
        }

        for (int i = 0; i < 8; i++) {

            clouds.add(new Point(
                    random.nextInt(WIDTH),
                    random.nextInt(250)
            ));
        }

        createPipe();
        createPipe();
        createPipe();

        timer = new Timer(20, this);

        timer.start();
    }

    public void createPipe() {

        int topHeight = random.nextInt(250) + 120;

        Rectangle topPipe = new Rectangle(
                WIDTH,
                0,
                pipeWidth,
                topHeight
        );

        Rectangle bottomPipe = new Rectangle(
                WIDTH,
                topHeight + gap,
                pipeWidth,
                HEIGHT
        );

        pipes.add(topPipe);

        pipes.add(bottomPipe);
    }

    public void move() {

        velocity += gravity;

        birdY += velocity;

        for (Rectangle pipe : pipes) {

            pipe.x -= 5;
        }

        for (Point star : stars) {

            star.x -= 1;

            if (star.x < 0) {

                star.x = WIDTH;

                star.y = random.nextInt(HEIGHT);
            }
        }

        for (Point cloud : clouds) {

            cloud.x -= 2;

            if (cloud.x < -200) {

                cloud.x = WIDTH;

                cloud.y = random.nextInt(250);
            }
        }

        if (pipes.get(0).x + pipeWidth < 0) {

            pipes.remove(0);
            pipes.remove(0);

            createPipe();

            score++;
        }
    }

    public void checkCollision() {

        Rectangle bird = new Rectangle(
                birdX + 8,
                birdY + 8,
                birdWidth - 16,
                birdHeight - 16
        );

        for (Rectangle pipe : pipes) {

            if (bird.intersects(pipe)) {

                gameOver = true;
            }
        }

        if (birdY < 0 || birdY > HEIGHT - birdHeight) {

            gameOver = true;
        }

        if (gameOver) {

            timer.stop();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (!gameOver) {

            move();

            checkCollision();
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;

        GradientPaint sky = new GradientPaint(
                0,
                0,
                new Color(8, 8, 30),
                0,
                HEIGHT,
                new Color(25, 25, 80)
        );

        g2d.setPaint(sky);

        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        drawStars(g2d);

        drawClouds(g2d);

        drawMoon(g2d);

        drawPipes(g2d);

        Graphics2D birdGraphics = (Graphics2D) g2d.create();

        birdGraphics.rotate(
                Math.toRadians(velocity * 2),
                birdX + birdWidth / 2,
                birdY + birdHeight / 2
        );

        drawBird(birdGraphics);

        birdGraphics.dispose();

        drawGlassUI(g2d);

        if (gameOver) {

            drawGameOver(g2d);
        }
    }

    public void drawStars(Graphics2D g2d) {

        g2d.setColor(Color.white);

        for (Point star : stars) {

            int size = random.nextInt(3) + 1;

            g2d.fillOval(star.x, star.y, size, size);
        }
    }

    public void drawClouds(Graphics2D g2d) {

        g2d.setColor(new Color(255, 255, 255, 40));

        for (Point cloud : clouds) {

            g2d.fillOval(cloud.x, cloud.y, 100, 50);

            g2d.fillOval(cloud.x + 30, cloud.y - 20, 90, 60);

            g2d.fillOval(cloud.x + 60, cloud.y, 100, 50);
        }
    }

    public void drawMoon(Graphics2D g2d) {

        g2d.setColor(new Color(240, 240, 240));

        g2d.fillOval(930, 70, 120, 120);

        g2d.setColor(new Color(15, 15, 45));

        g2d.fillOval(960, 60, 120, 120);
    }

    public void drawPipes(Graphics2D g2d) {

        for (Rectangle pipe : pipes) {

            g2d.setColor(new Color(0, 255, 120, 40));

            g2d.fillRoundRect(
                    pipe.x - 8,
                    pipe.y,
                    pipe.width + 16,
                    pipe.height,
                    50,
                    50
            );

            GradientPaint pipeGradient = new GradientPaint(
                    pipe.x,
                    pipe.y,
                    new Color(0, 255, 120),
                    pipe.x + pipe.width,
                    pipe.y,
                    new Color(0, 120, 60)
            );

            g2d.setPaint(pipeGradient);

            g2d.fillRoundRect(
                    pipe.x,
                    pipe.y,
                    pipe.width,
                    pipe.height,
                    40,
                    40
            );

            g2d.setColor(new Color(255, 255, 255, 60));

            g2d.drawRoundRect(
                    pipe.x,
                    pipe.y,
                    pipe.width,
                    pipe.height,
                    40,
                    40
            );
        }
    }

    public void drawBird(Graphics2D g2d) {

        g2d.setColor(new Color(255, 220, 0));

        g2d.fillOval(birdX, birdY, birdWidth, birdHeight);

        g2d.setColor(new Color(255, 200, 0));

        g2d.fillOval(birdX + 15, birdY + 20, 35, 20);

        int[] wingX = {
                birdX + 20,
                birdX + 45,
                birdX + 20
        };

        int[] wingY = {
                birdY + 25,
                birdY + 35,
                birdY + 45
        };

        g2d.setColor(new Color(255, 180, 0));

        g2d.fillPolygon(wingX, wingY, 3);

        int[] beakX = {
                birdX + 68,
                birdX + 88,
                birdX + 68
        };

        int[] beakY = {
                birdY + 20,
                birdY + 28,
                birdY + 35
        };

        g2d.setColor(Color.orange);

        g2d.fillPolygon(beakX, beakY, 3);

        g2d.setColor(Color.white);

        g2d.fillOval(birdX + 45, birdY + 10, 16, 16);

        g2d.setColor(Color.black);

        g2d.fillOval(birdX + 50, birdY + 15, 7, 7);

        int[] tailX = {
                birdX - 10,
                birdX,
                birdX
        };

        int[] tailY = {
                birdY + 20,
                birdY + 10,
                birdY + 30
        };

        g2d.setColor(new Color(255, 170, 0));

        g2d.fillPolygon(tailX, tailY, 3);
    }

    public void drawGlassUI(Graphics2D g2d) {

        g2d.setColor(new Color(255, 255, 255, 40));

        g2d.fillRoundRect(20, 20, 240, 90, 35, 35);

        g2d.setColor(Color.white);

        g2d.setFont(new Font(
                "Arial",
                Font.BOLD,
                45 + (score % 2) * 3
        ));

        g2d.drawString("Score: " + score, 40, 75);
    }

    public void drawGameOver(Graphics2D g2d) {

        g2d.setColor(new Color(0, 0, 0, 170));

        g2d.fillRoundRect(300, 220, 600, 250, 40, 40);

        g2d.setColor(Color.red);

        g2d.setFont(new Font("Arial", Font.BOLD, 75));

        g2d.drawString("GAME OVER", 350, 320);

        g2d.setColor(Color.white);

        g2d.setFont(new Font("Arial", Font.BOLD, 35));

        g2d.drawString("Final Score : " + score, 450, 380);

        g2d.drawString("Press R to Restart", 410, 430);
    }

    @Override
    public void keyPressed(KeyEvent e) {

        if (e.getKeyCode() == KeyEvent.VK_SPACE) {

            velocity = -11;
        }

        if (gameOver && e.getKeyCode() == KeyEvent.VK_R) {

            birdY = 300;

            velocity = 0;

            score = 0;

            pipes.clear();

            createPipe();
            createPipe();
            createPipe();

            gameOver = false;

            timer.start();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {

        JFrame frame = new JFrame("Night Flappy Bird");

       FlappyBird game = new FlappyBird();

        frame.add(game);

        frame.pack();

        frame.setLocationRelativeTo(null);

        frame.setResizable(false);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setVisible(true);
    }
}