package controller;
import view.MenuView;
import view.ScoreBoardView;
import view.GameView;
import view.MainFrame;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import model.Game;
import model.Player;
import strategies.ComputerStrategy;
import strategies.HumanStrategy;
import utils.ProfileManager;

/**
 * Classe per il controller del gioco
 * @author Giulia Donato
 * @version 1.0
**/
public class GameController {

    private MenuView menuView;
    private GameView gameView;
    private ScoreBoardView scoreBoardView;
    private MainFrame frame;
    private List<Player> players; 
    private Game game; 

    /**
     * Costruttore della classe
     * @param frame frame principale del gioco
     * @param menuView vista menu
     * @param gameView vista tavolo da gioco
     * @param scoreBoardView vista tabella punteggi
     */
    public GameController(MainFrame frame, MenuView menuView, 
    		GameView gameView, ScoreBoardView scoreBoardView) {
    	this.frame = frame;
    	this.menuView = menuView;
    	this.gameView = gameView;
    	this.scoreBoardView = scoreBoardView;

    	// Funzionalità pulsanti
    	menuView.addStartListener(e -> startGame());
    	scoreBoardView.addStartListener(e -> goToMenu());
    	
    	gameView.setGameOverCallback(this::handleGameOver);
    
    }
    
    /**
     * Imposta una nuova partita: 
     * lista giocatori, punteggio da raggiungere, modalità
     * @return nuova partita 
     * @throws IOException
     */
    public Game setupGame() throws IOException {
        int points = menuView.getSelectedPoints();
        Game.GameType mode = menuView.getSelectedMode();
        String playerName = menuView.getHumanPlayerName();
        
        // Inizializza lista giocatori
        this.players = new ArrayList<>();
        
        // Giocatore umano
        Player humanPlayer = new Player(playerName, 0, new HumanStrategy());
        this.players.add(humanPlayer);
        
        // Inizializza profile manager per il giocatore umano
        ProfileManager pm = new ProfileManager(humanPlayer);
        // Carica il profilo del giocatore (se esistente)
        pm.loadProfile();
        
        System.out.println("[Start] Ciao " + humanPlayer.getName() + "!");
        // A seconda del tipo di gioco aggiungi uno o tre giocatori bot
        if (mode.toString().equalsIgnoreCase("SIMPLE")) {
            System.out.println("[Start] Numero giocatori: 2");
            this.players.add(new Player("bot1", 1, new ComputerStrategy()));
        } else {
            System.out.println("[Start] Numero giocatori: 4");
           
            this.players.add(new Player("bot1", 1, new ComputerStrategy()));
            this.players.add(new Player("bot2", 2, new ComputerStrategy()));
            this.players.add(new Player("bot3", 3, new ComputerStrategy()));
        }
        
        return new Game(points, this.players, mode);
    }
    
    /**
     * Torna al menu iniziale per giocare di nuovo
     */
    public void goToMenu() {
    	
    	this.game = null;
        this.players = null;
        frame.showView(MainFrame.MENU_VIEW);
    	
    }
    
    /**
     * Inizia il gioco
     */
    private void startGame() {
        try {
            game = setupGame(); 
            game.addObserver(gameView);
            
            frame.showView(MainFrame.GAME_VIEW);
            
            new Thread(() -> {
                try {
                	// Aspetta per consentire al MainFrame di cambiare vista
                    Thread.sleep(300); 
                    game.playTressette();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
       
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    
    /**
     * Gestisce lo stato di fine gioco
     */
    public void handleGameOver() {
    	
    	Player humanPlayer = game.getPlayers().get(0);

        // Controlla risultati del gioco e aggiorna il profilo utente umano
        if (game.getHumanWon()) {
        	humanPlayer.incrementWins(); 
            
            // Salva il profilo aggiornato
            ProfileManager pm = new ProfileManager(humanPlayer);
            pm.saveProfile(); 
            System.out.println("Vittoria registrata nel profilo!");
        }
        // Usa i risultati finali per riempire la tabella punteggi
        scoreBoardView.fillScoreBoard(this.game);
        
        // Mostra tabella punteggi
        frame.showView(MainFrame.SCOREBOARD_VIEW);
    }

    // GETTERS
	public MenuView getView() {return menuView;}

	public List<Player> getPlayers() {return players;}

	public GameView getGameView() {return gameView;}

	public Game getGame() {return game;}
    
}

