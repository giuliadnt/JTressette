package view;


import java.awt.*;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;
import javax.swing.*;

import model.Card;
import model.Game;
import model.Player;
import strategies.HumanStrategy;
import utils.AudioManager;
import utils.ImageManager;

/**
 * Classe che rappresenta il la vista principale del gioco
 * @author Giulia Donato
 * @version 1.0
**/
public class GameView extends JPanel implements Observer {

    private static final long serialVersionUID = 1L;
    private Image backgroundImage;
    private JPanel trickArea;
    private JPanel southPlayer, northPlayer, eastPlayer, westPlayer;
    private JLabel cardCounter; 
    private JPanel scoreBoard;
    private Game gameReference;
    private JPanel sideBar;
    private boolean showText = true;   
    private Timer blinkTimer;          
    private Timer scoreboardTimer;
	private Runnable gameOverCallback;

	/**
	 * Costruttore della classe
	 */
    public GameView() {
        // Container principale
        setLayout(new BorderLayout());
        backgroundImage = ImageManager.tableBackground().getImage();
        
        // Crea area gioco
        JPanel gameArea = new JPanel(new BorderLayout());
        gameArea.setOpaque(false);
        
        // Inizializza area centrale (tavolo)
        this.trickArea = new JPanel(new GridBagLayout());
        this.trickArea.setOpaque(false);
        gameArea.add(trickArea, BorderLayout.CENTER);
        
        // Inizializza giocatori
        this.southPlayer = new PlayerPanel("SOUTH");
        this.northPlayer = new PlayerPanel("NORTH");
        this.eastPlayer = new PlayerPanel("EAST");
        this.westPlayer = new PlayerPanel("WEST");
        
        gameArea.add(southPlayer, BorderLayout.SOUTH);
        gameArea.add(northPlayer, BorderLayout.NORTH);
        gameArea.add(eastPlayer, BorderLayout.EAST);
        gameArea.add(westPlayer, BorderLayout.WEST);
        
        add(gameArea, BorderLayout.CENTER);
        
        // Pannello laterale
        this.sideBar = new JPanel();
        this.sideBar.setPreferredSize(new Dimension(250, 0));
        this.sideBar.setBackground(new Color(248, 241, 238));
        this.sideBar.setOpaque(true);
        fillSideBar(this.sideBar);
        add(this.sideBar, BorderLayout.EAST);
    }

    /**
     * Riempi il pannello laterale con i punteggi della mano
     * Mostra carte nel mazzo rimanenti
     * @param sideBar pannello laterale
     */
    private void fillSideBar(JPanel sideBar) {
        sideBar.setLayout(new BoxLayout(sideBar, BoxLayout.Y_AXIS));
        
        // Mostra il contatore carte nel mazzo
        this.cardCounter = new JLabel("Carte rimaste: 40");
        this.cardCounter.setAlignmentX(CENTER_ALIGNMENT);
        this.cardCounter.setFont(new Font("Impact", Font.BOLD, 16));
        
        JLabel deckLabel = new JLabel(ImageManager.cardBack());
        deckLabel.setAlignmentX(CENTER_ALIGNMENT);
        
        // Tabella punteggi mano
        this.scoreBoard = new JPanel(new GridBagLayout());
        this.scoreBoard.setOpaque(false);
        
        JLabel scoreBoardLabel = new JLabel("Punteggi Mano");
        scoreBoardLabel.setFont(new Font("Arial", Font.BOLD, 20)); 
        scoreBoardLabel.setAlignmentX(CENTER_ALIGNMENT);
        
        sideBar.add(Box.createVerticalStrut(20));
        sideBar.add(this.cardCounter);
        sideBar.add(Box.createVerticalStrut(10)); 
        sideBar.add(deckLabel);
        sideBar.add(Box.createVerticalStrut(200));
        sideBar.add(scoreBoardLabel);
        sideBar.add(Box.createVerticalStrut(5));
        sideBar.add(scoreBoard); // Don't forget to add this!
    }

    @Override
    public void update(Observable o, Object arg) {
        if (!(o instanceof Game)) return;
        Game game = (Game) o;
        this.gameReference = game;

        SwingUtilities.invokeLater(() -> {
        	
        	// Se due giocatori 
        	// 1. mostra contatore mazzo
        	// 2. non mostrare pannelli giocatore EST/OVEST
        	boolean isTwoPlayer = game.getPlayers().size() == 2;
            westPlayer.setVisible(!isTwoPlayer);
            eastPlayer.setVisible(!isTwoPlayer);
            this.cardCounter.setText("Carte rimaste: " + game.getDeckSize());

            // Aggiungi carta giocata a area centrale
            if (arg instanceof Object[]) {
                Object[] data = (Object[]) arg;
                Player p = (Player) data[0];
                Card playedCard = (Card) data[1];

                refreshPlayerPanel(p, game);
                addCardToTrickArea(p, playedCard, game);
            } 
            
            // Aggiorna le carte in mano
            else if ("AGGIORNA_MANO".equals(arg)) {
                for (Player p : game.getPlayers()) {
                    refreshPlayerPanel(p, game);
                }
            }
            
            // Svuota l'area centrale
            else if ("CLEAR_TABLE".equals(arg)) {
                trickArea.removeAll();
                trickArea.revalidate();
                trickArea.repaint();
            }
            
            // Aggiorna tabella punteggi
            else if (arg instanceof Map) {
                updateScoreBoard((Map<Integer, Integer>) arg, game);
                
                for (Player p : game.getPlayers()) {
                    refreshPlayerPanel(p, game);
                }
            }
            
            // Comunica le azioni post fine gioco
            if ("GAME_OVER".equals(arg)) {
                // Nasconde il pannello laterale
                this.sideBar.setVisible(false); 
                this.revalidate(); 
                this.repaint();
                
                // Inizializza il timer per la scritta lampeggiante
                blinkTimer = new Timer(600, e -> {
                    showText = !showText;
                    repaint();
                });
                // Esecuzione timer
                blinkTimer.start();

                Timer transitionTimer = new Timer(4000, e -> {
                    blinkTimer.stop();
                    triggerHandleGameOver();
                });
                transitionTimer.setRepeats(false);
                transitionTimer.start();
                
                // Seleziona il suono in base all'esito della partita
                AudioManager.getInstance().play(game.getHumanWon() ? "src/assets/sounds/game_won.wav" : "src/assets/sounds/game_lost.wav");
            }
        });
    }
    
    /**
     * Esegue la callback
     */
    private void triggerHandleGameOver() {
        if (gameOverCallback != null) {
            gameOverCallback.run();
        }
    }

    /**
     * Aggiorna tabella punteggi
     * @param scores mappa punteggi
     * @param game gioco corrente
     */
    private void updateScoreBoard(Map<Integer, Integer> scores, Game game) {
        scoreBoard.removeAll(); 
        boolean isSimple = game.getType() == Game.GameType.SIMPLE;
        Map<Player, ImageIcon> avatars = ImageManager.getAvatars(game.getPlayers());

        for (Map.Entry<Integer, Integer> entry : scores.entrySet()) {
            int id = entry.getKey();
            int score = entry.getValue();
            
            // Determina cosa mostare nella tabella in base alla modalità di gioco
            ImageIcon icon = null;
            String text = "Squadra " + (id + 1) + ": " + score + " pt";

            if (isSimple) {
                Player p = game.getPlayers().get(id);
                icon = avatars.get(p);
                text = p.getName() + ": " + score + " pt";
            } else {
                Player p = game.getPlayers().get(id); // Team 0 -> Player 0, Team 1 -> Player 1
                icon = avatars.get(p);
            }

            if (icon != null) {
                // Ridimensiona avatar per pannello laterale
                Image img = icon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                JLabel avatarImg = new JLabel(new ImageIcon(img));
                
                GridBagConstraints gbcIcon = new GridBagConstraints();
                gbcIcon.gridx = 0;
                gbcIcon.gridy = id;
                gbcIcon.insets = new Insets(5, 5, 5, 10);
                scoreBoard.add(avatarImg, gbcIcon);
            }

            // Tabella punti
            JLabel scoreLabel = new JLabel(text);
            scoreLabel.setFont(new Font("Impact", Font.BOLD, 14));
            
            GridBagConstraints gbcText = new GridBagConstraints();
            gbcText.gridx = 1;
            gbcText.gridy = id;
            gbcText.anchor = GridBagConstraints.WEST;
            gbcText.insets = new Insets(5, 0, 5, 5);
            scoreBoard.add(scoreLabel, gbcText);
        }
        
        scoreBoard.revalidate();
        scoreBoard.repaint();
    }

    /**
     * Mostra la carta giocata nell'area centrale
     * @param p giocatore
     * @param card carta giocata
     * @param game gioco corrente
     */
    private void addCardToTrickArea(Player p, Card card, Game game) {
        int index = game.getPlayers().indexOf(p);
        int totalPlayers = game.getPlayers().size();
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // posizione carte giocate se i giocatori sono due
        if (totalPlayers == 2) {
            if (index == 0) { gbc.gridx = 1; gbc.gridy = 2; } // Giocatore Sud - umano (in basso al centro)
            else { gbc.gridx = 1; gbc.gridy = 0; }            // Giocatore Nord (in alto al centro)
        } else {
        	// posizione carte giocate se i giocatori sono quattro
            switch(index) {
                case 0: gbc.gridx = 1; gbc.gridy = 2; break; // SOUTH
                case 1: gbc.gridx = 0; gbc.gridy = 1; break; // WEST
                case 2: gbc.gridx = 1; gbc.gridy = 0; break; // NORTH
                case 3: gbc.gridx = 2; gbc.gridy = 1; break; // EAST
            }
        }

        trickArea.add(new JLabel(ImageManager.cardFront(card)), gbc);
        trickArea.revalidate();
        trickArea.repaint();
    }
    
    /**
     * Aggiorna Pannello giocatore
     * @param p giocatore
     * @param game partita corrente
     */
    private void refreshPlayerPanel(Player p, Game game) {
        int index = game.getPlayers().indexOf(p);
        int totalPlayers = game.getPlayers().size();
        PlayerPanel panel = null;

        // DEBUG
        //System.out.println("Giocatore " + index + " Nome: " + p.getName() + 
        //                   " | Strategia: " + p.getStrategy().getClass().getSimpleName());
        
        if (totalPlayers == 2) {
            // Due giocatori: 0 SOUTH, 1 NORTH
            if (index == 0) panel = (PlayerPanel) southPlayer;
            else if (index == 1) panel = (PlayerPanel) northPlayer;
        } else {
            // Quattro giocatori (Standard)
            if (index == 0) panel = (PlayerPanel) southPlayer;
            else if (index == 1) panel = (PlayerPanel) westPlayer;
            else if (index == 2) panel = (PlayerPanel) northPlayer;
            else if (index == 3) panel = (PlayerPanel) eastPlayer;
        }

        // Aggiornamento specifico giocatore umano
        if (panel != null) {
            boolean isHuman = p.getStrategy() instanceof HumanStrategy;
            ImageIcon avatar = ImageManager.getAvatars(game.getPlayers()).get(p);
            panel.updateHand(p, p.getPlayerCards(), isHuman, avatar);
        }
    }


    private void drawBackground(Graphics g) {
    	g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
    }
    
    /**
     * Mostra la schermata di Vittoria/Sconfitta
     * @param g
     */
    private void drawExitFrame(Graphics g) {
        if (gameReference == null) return; 
        Graphics2D g2d = (Graphics2D) g.create();
        
        g2d.setColor(gameReference.getHumanWon() ? new Color(255, 215, 0, 100) : new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Messaggio lampeggiante
        if (showText) {
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setFont(new Font("Impact", Font.BOLD, 70));
            g2d.setColor(Color.WHITE);
            
            String message = gameReference.getHumanWon() ? "HAI VINTO!" : "HAI PERSO";
            FontMetrics fm = g2d.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(message)) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2d.drawString(message, x, y);
        }
        g2d.dispose();
    }
    
    /**
     * Registra callback da eseguire a fine gioco
     * per permettere il display della schermata di esito
     * @param callback task da eseguire a fine gioco
     */
    public void setGameOverCallback(Runnable callback) {
	    this.gameOverCallback = callback;
	}

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); 
        drawBackground(g);
        if (gameReference != null && gameReference.getGameState() == Game.GameState.OVER) {
            drawExitFrame(g);   
        }   
            
    }

	// GETTERS
	public JPanel getEastPlayer() {return eastPlayer;}

	public JPanel getSouthPlayer() {return southPlayer;}

	public JPanel getWestPlayer() {return westPlayer;}

	public JPanel getNorthPlayer() {return northPlayer;}
	
	public Timer getScoreboardTimer() {return scoreboardTimer;}
	
	// TEST
	public static void main(String[] args) {
	    JFrame frame = new JFrame("Tressette Test");
	    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	    
	    GameView view = new GameView();
	    frame.add(view);
	    frame.pack();
	    frame.setVisible(true);
	   
	}
		
}