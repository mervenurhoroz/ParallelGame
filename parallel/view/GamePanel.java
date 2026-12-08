
package com.parallel.view;

import com.parallel.engine.GameEngine;
import com.parallel.input.InputHandler;
import com.parallel.model.Platform;
import com.parallel.model.Player;
import com.parallel.model.WorldSide;
import com.parallel.view.WorldRenderer;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel {
    
    private int width = 1000;
    private int heigth = 600;
    
    private Player dayPlayer;
    private Player nightPlayer;
    private List<Platform> platforms;
    private WorldRenderer renderer;
    private InputHandler input;
    private GameEngine engine;
    
    public GamePanel(){
        setPreferredSize(new Dimension(width, heigth));
        setFocusable(true);
        
        dayPlayer = new Player(120, 350, WorldSide.DAY);
        nightPlayer = new Player(620, 350, WorldSide.NIGHT);
        
        platforms = new ArrayList<>();
        platforms.add(new Platform(0, 520, 500, 80, WorldSide.DAY));
        platforms.add(new Platform(120, 400, 180, 20, WorldSide.DAY));
        
        platforms.add(new Platform(500, 520, 500, 80, WorldSide.NIGHT));
        platforms.add(new Platform(620, 400, 180, 20, WorldSide.NIGHT));
        
        renderer = new WorldRenderer();
        input = new InputHandler();
        addKeyListener(input);
        
        engine = new GameEngine(dayPlayer, nightPlayer, input, platforms, this::repaint); 
        engine.start();
    }
    
    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        if(g instanceof Graphics2D){
            renderer.render((Graphics2D) g , getWidth(), getHeight(), dayPlayer, nightPlayer, platforms);
        }
    }
}

