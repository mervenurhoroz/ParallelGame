
package com.parallel.engine;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import com.parallel.input.InputHandler;

import com.parallel.model.Platform;
import com.parallel.model.Player;
import java.util.List;

public class GameEngine {
    
    // timer ile dt hesabı, Player ve Platform kullaniyoruz.
    
    private Player dayPlayer;
    private Player nightPlayer;
    private InputHandler input;
    private List<Platform> platforms;
    private Runnable onUpdate;
    
    private double dayStartX;
    private double nightStartX;
    private double dayStartY;
    private double nightStartY;
    
    private double moveSpeed = 260.0;
    private double gravity = 1150.0;
    private double jumpSpeed = -540.0;
    
    private Timer timer;
    private long lastTimeNanos;

    public GameEngine(Player dayPlayer, Player nightPlayer, InputHandler input, 
            List<Platform> platforms, Runnable onUpdate) {
        this.dayPlayer = dayPlayer;
        this.nightPlayer = nightPlayer;
        this.input = input;
        this.platforms = platforms;
        this.onUpdate = onUpdate;
        
        this.dayStartX = dayPlayer.x;
        this.dayStartY = dayPlayer.y;
        this.nightStartX = nightPlayer.x;
        this.nightStartY = nightPlayer.y;
    }
    
    public void start(){
        lastTimeNanos = System.nanoTime();
        
        timer = new Timer(16, (e) -> {
            long now = System.nanoTime();
            double dt = (now - lastTimeNanos) / 1_000_000_000.0;
            lastTimeNanos = now;

            if (dt > 0.05) {
                dt = 0.05;
            }

            update(dt);
            if (onUpdate != null) {
                onUpdate.run();
            }
        });
        timer.start();
    }
    
    public void update(double dt){
        updatePlayerInput(dayPlayer, input.dayLeft, input.dayRight, input.dayJump);
        updatePlayerInput(nightPlayer, input.nightLeft, input.nightRight, input.nightJump);

        moveHorizontal(dayPlayer, dt);
        moveHorizontal(nightPlayer, dt);

        moveVertical(dayPlayer, dt);
        moveVertical(nightPlayer, dt);
    }
    
    public void stop(){
        if(timer != null){
            timer.stop();
        }
    }
    
    public void resetGame(){
        dayPlayer.reset(dayStartX, dayStartY);
        nightPlayer.reset(nightStartX, nightStartY);
    }
    
    private void updatePlayerInput(Player p, boolean left, boolean right, boolean jump) {
        p.dx = 0;
        if (left) {
            p.dx -= moveSpeed;
        }
        if (right) {
            p.dx += moveSpeed;
        }
        if (jump && p.isGrounded) {
            p.dy = jumpSpeed;
            p.isGrounded = false;
        }
    }
    
    private void moveHorizontal(Player p, double dt) {
        p.x += p.dx * dt;
        Rectangle pBounds = p.getBounds();

        for (Platform plat : platforms) {
            Rectangle platBounds = plat.getBounds();
            if (pBounds.intersects(platBounds)) {
                if (p.dx > 0) {
                    p.x = platBounds.x - p.width;
                } else if (p.dx < 0) {
                    p.x = platBounds.x + platBounds.width;
                }
                pBounds = p.getBounds();
            }
        }
    }
    
    private void moveVertical(Player p, double dt) {
        p.dy += gravity * dt;
        p.y += p.dy * dt;
        p.isGrounded = false;

        Rectangle pBounds = p.getBounds();

        for (Platform plat : platforms) {
            Rectangle platBounds = plat.getBounds();
            if (pBounds.intersects(platBounds)) {
                if (p.dy > 0) {
                    p.y = platBounds.y - p.height;
                    p.dy = 0;
                    p.isGrounded = true;
                } else if (p.dy < 0) {
                    p.y = platBounds.y + platBounds.height;
                    p.dy = 0;
                }
                pBounds = p.getBounds();
            }
        }
    
    } 
}
