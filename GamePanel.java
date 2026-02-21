import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.util.*;
import java.awt.Image;
import java.awt.image.*;
import javax.imageio.ImageIO;
import java.io.File;

public class GamePanel extends JPanel implements Runnable{
    
    static final int gameWidth = 1000;
    static final int gameHeight = (int)(gameWidth * (0.5555));
    static final Dimension screenSize = new Dimension(gameWidth, gameHeight);
    static final int ballDiameter = 20;
    static final int paddleWidth = 25;
    static final int paddleHeight = 100;
    
    static BufferedImage galaxy;
    
    Thread gameThread;
    Image image;
    Graphics graphics;
    Random random;
    Paddle paddle1;
    Paddle paddle2;
    Ball ball;
    Score score;
    
    GamePanel(){
        newPaddles();
        newBall();
        score = new Score(gameWidth, gameHeight);
        this.setFocusable(true);
        this.addKeyListener(new ActionList());
        this.setPreferredSize(screenSize);
        
        gameThread = new Thread(this);
        gameThread.start();
    }
    
    public void newBall(){
        random = new Random();
        ball = new Ball((gameWidth / 2) - (ballDiameter / 2), random.nextInt(gameHeight - ballDiameter), ballDiameter, ballDiameter);
    }
    
    public void newPaddles(){
        paddle1 = new Paddle(0, (gameHeight/2)-(paddleHeight/2), paddleWidth, paddleHeight, 1);
        paddle2 = new Paddle(gameWidth - paddleWidth, (gameHeight/2)-(paddleHeight/2), paddleWidth, paddleHeight, 2);
    }
    
    public void draw(Graphics g){
        paddle1.draw(g);
        paddle2.draw(g);
        ball.draw(g);
        score.draw(g);
    }
    
    public void paint(Graphics g){
        
        image = createImage(getWidth(),getHeight());
        graphics = image.getGraphics();
        draw(graphics);
        g.drawImage(image, 0, 0, this);
        
        /*
        try{
            galaxy = ImageIO.read(new File("galaxy.jpg"));
        }
        catch(Exception e){
            System.out.println("Error loading image");
        }
        g.drawImage(galaxy, 0, 0, gameWidth, gameHeight, this);
        */
    }
    
    
    public void move(){
        paddle1.move();
        paddle2.move();
        ball.move();
    }
    
    public void checkCollision(){
        //ball bounce
        if(ball.y <= 0){
            ball.setYDirection(-ball.yVelocity);
        }
        if(ball.y >= gameHeight - ballDiameter){
            ball.setYDirection(-ball.yVelocity);
        }
        
        //bounce ball and paddles
        if(ball.intersects(paddle1)){
            ball.xVelocity = Math.abs(ball.xVelocity);
            ball.xVelocity++;
            if(ball.yVelocity > 0){
                ball.yVelocity++;
            }
            else{
                ball.yVelocity--;
            }
            ball.setXDirection(ball.xVelocity);
            ball.setYDirection(ball.yVelocity);
        }
        
        if(ball.intersects(paddle2)){
            ball.xVelocity = Math.abs(ball.xVelocity);
            ball.xVelocity++;
            if(ball.yVelocity > 0){
                ball.yVelocity++;
            }
            else{
                ball.yVelocity--;
            }
            ball.setXDirection(-ball.xVelocity);
            ball.setYDirection(ball.yVelocity);
        }
        
        //stops paddles at windows edges
        if(paddle1.y <= 0){
            paddle1.y = 0;
        }
        if(paddle1.y >= (gameHeight - paddleHeight)){
            paddle1.y = gameHeight - paddleHeight;
        }
        if(paddle2.y <= 0){
            paddle2.y = 0;
        }
        if(paddle2.y >= (gameHeight - paddleHeight)){
            paddle2.y = gameHeight - paddleHeight;
        }
        
        // give 1 point and create new ball & paddles
        if(ball.x <= 0){
            score.player2++;
            newPaddles();
            newBall();
            
        }
        
        if(ball.x >= gameWidth - ballDiameter){
            score.player1++;
            newPaddles();
            newBall();
            
        }
    }
    
    public void run(){
        //game loop
        long lastTime = System.nanoTime();
        double amountOfTicks = 60.0;
        double ns = 1000000000 / amountOfTicks;
        double delta = 0;
        while(true){
            long now = System.nanoTime();
            delta +=(now - lastTime) / ns; 
            lastTime = now;
            if(delta >= 1){
                move();
                checkCollision();
                repaint();
                delta--;
            }
        }
    }
    
    public class ActionList extends KeyAdapter{
        public void keyPressed(KeyEvent e){
            paddle1.keyPressed(e);
            paddle2.keyPressed(e);
        }
        
        public void keyReleased(KeyEvent e) {
            paddle1.keyReleased(e);
            paddle2.keyReleased(e);
        }
    }
}