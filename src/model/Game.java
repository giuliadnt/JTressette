package model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Random;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import strategies.HumanStrategy;
import utils.AudioManager;


/**
 * Classe che rappresenta una partita a tressette 
 * @author Giulia Donato
 * @version 1.0
**/

public class Game extends Observable{
	
	private final GameType type;
	private GameState gameState;
	
	// punteggio minimo per vincere 
	private final int targetScore;
	
	private Deck deck;
	private Player firstPlayer;
	private final List<Player> players;
	
	// map giocatore: id squadra 
	private final Map<Player, Integer> team = new HashMap<>();
	
	// map id squadra: punti
	private final Map<Integer, Integer> totalScores = new HashMap<>();
	private boolean humanWon;
	
	/**
	 * Classe enum che rappresenta il tipo di gioco in base al numero di giocatori
	**/
	public enum GameType {
        SIMPLE("Semplice"), // due giocatori
        TEAMS("Squadre"); // quattro giocatori in due squadre

		GameType(String string) {
		} 
    }
	
	/**
	 * Classe enum che rappresenta lo stato del gioco
	**/
	public enum GameState {
        START, 
        PLAYING,
        OVER,
    }
	
	/**
	 * Costruttore della classe
	 * @param targetScore punteggio per vincere (21 o 31)
	 * @param players lista giocatori
	 * @param type tipo di gioco (semplice/squadre)
	 */
	public Game(int targetScore, List<Player> players, GameType type) {
		this.targetScore = targetScore;
		this.players = players;	
		this.type = type;
		
		// assegna una squadra ai giocatori per calcolare il punteggio finale
		for (int i = 0; i < players.size(); i++) {
	        team.put(players.get(i), i % 2);
	    }
		this.gameState = GameState.START;
		
		totalScores.put(0, 0);
        totalScores.put(1, 0);
				
	}
	
	/**
	 * Gioca una partita completa
	 */
	public void playTressette() {
	    this.gameState = GameState.PLAYING;
	    
	    while (this.gameState != GameState.OVER) {
	        this.deck = new Deck();
	        deal();
	        
	        AudioManager.getInstance().play("src/assets/sounds/card_dealt.wav");
	        
	        if (firstPlayer == null) {
	            firstPlayer = setFirstPlayer();
	        }

	        // gioca una mano intera (10 turni)
	        playHand();  
	        
	        // aggiorna punteggi
	        updateGameState();  
	        
	        // controllo stato del gioco
	        if (this.gameState == GameState.OVER) {
	        	// verifica se il giocatore umano ha vinto
	            setHumanWon(); 
	            setChanged();
	            
	         // aggiorna GameView per mostrare schermata di vittoria/sconfitta
	            notifyObservers("GAME_OVER"); 
	        } else {
	            setChanged();
	            
	         // aggiorna "ScoreBoardView"
	            notifyObservers(totalScores); 
	        }
	    }
	    
	    System.out.println("PARTITA FINITA! Punteggi finali: " + totalScores);
	}
	
	/**
	 * Gioca una mano completa
	 */
	public void playHand() {
		Player trickWinner = null;
	    while (!players.get(0).getPlayerCards().isEmpty()) {
	    	 System.out.println("Gioca per primo: " + firstPlayer.getName());
	    	 trickWinner = playTrick();
	    	 System.out.println("Vince il turno: " + trickWinner.getName());
	    	 this.firstPlayer = trickWinner;
	    	 if (type == GameType.SIMPLE && !deck.isEmpty()) {
	    		 drawOneCard(trickWinner);
	         }
    	}
	    updateScores(this.firstPlayer);
	}
	
	/**
	 * Gioca un turno completo
	 * @return giocatore vincitore del turno
	 */
	public Player playTrick() {
		List<Player> orderedPlayers = determinePlayersOrder(this.firstPlayer);
	    Suit palo = null;
	    Card winningCard = null;
	    Player trickWinner = null; 
	    List<Card> table = new ArrayList<>();

	    for (Player p : orderedPlayers) {
	        // dati del contesto-turno da usare nelle strategie 
	        TrickContext context = new TrickContext(palo, winningCard, table, this.firstPlayer);
	        
	        Card playedCard = p.getStrategy().playCard(p, context);
	        AudioManager.getInstance().play("src/assets/sounds/card_played.wav");
	       
	        p.getPlayerCards().remove(playedCard);
	        table.add(playedCard);

	        if (palo == null) {
	            palo = playedCard.getSuit();
	            winningCard = playedCard;
	            trickWinner = p;
	        } else if (playedCard.getSuit().equals(palo)) {
	        	if (playedCard.compareTo(winningCard) > 0) {
	                winningCard = playedCard;
	                trickWinner = p;
	        	}
	        }
	        
	        // 
	        setChanged();
	        notifyObservers(new Object[]{p, playedCard});
	        try { Thread.sleep(600); } catch (InterruptedException e) {}
	    }
	    
	    try { Thread.sleep(1000); } catch (InterruptedException e) {}
	    // Le carte prese vengono aggiunte alla pila per ogni giocatore
	    trickWinner.getTakenCards().addAll(table);
	   
	    // il vincitore del turno è il primo giocatore del turno seguente
	    this.firstPlayer = trickWinner; 
	    
	    setChanged();
	    notifyObservers("CLEAR_TABLE");
	    try { Thread.sleep(200); } catch (InterruptedException e) {}
	    
	    return trickWinner;
	}
	
	/**
	 * Distribuisce una carta singola per ogni carta giocata
	 * in una partita a due giocatori 
	 * @param winner: vincitore del turno precedente
	 */
	private void drawOneCard(Player winner) {
	    // Il vincitore del turno pesca per primo
	    List<Player> drawOrder = determinePlayersOrder(winner);
	    for (Player p : drawOrder) {
	        if (!deck.isEmpty()) {
	            Card drawn = deck.draw();
	            p.getPlayerCards().add(drawn);
	            System.out.println(p.getName() + " ha pescato una carta.");
	        }
	    }
	    setChanged();
	    notifyObservers("AGGIORNA_MANO");
	}
		
	 /**
	 * Determina l'ordine di gioco 
	 * @param leadingPlayer: vincitore del turno precedente
	 * @return: lista in ordine antiorario dei giocatori a partire dal leadingPlayer
	 */
	public List<Player> determinePlayersOrder(Player leadingPlayer) {
	    List<Player> ordered = new ArrayList<>(players);
	    int startIndex = ordered.indexOf(leadingPlayer);
	    Collections.rotate(ordered, -startIndex);
	    return ordered;
	}

	/**
	 * Distribuisce le carte a inizio mano
	 */
	public void deal() {
		deck.shuffle();
		for (int i = 0; i < 10; i++) {
            for (Player p : players) {
                p.getPlayerCards().add(deck.draw());
            }
        }
		setChanged();
	    notifyObservers("AGGIORNA_MANO");
    }

	/**
	 * Determina il primo giocatore della prima mano:
	 * @return primo giocatore della prima mano
	 */
	public Player setFirstPlayer() {
	    Card quattroDiDenari = new Card(Suit.DENARI, Rank.QUATTRO);
	    for (Player p : players) {
	    	// se un giocatore ha in mano il 4 di denari inizierà il gioco
	        if (p.getPlayerCards().contains(quattroDiDenari)) {
	            this.firstPlayer = p;
	            return firstPlayer;
	        }
	    }
	    
	    // se nessun giocatore ha il 4 di denari, il primo giocatore è selezionato casualmente
	    System.out.println("4 di Denari non trovato (possibile in partite a 2), selezione casuale.");
	    this.firstPlayer = players.get(new Random().nextInt(players.size()));
	    
	    // pop up se il primo giocatore è umano
	    if (firstPlayer.getStrategy() instanceof HumanStrategy) {
	        SwingUtilities.invokeLater(() -> {
	            JOptionPane.showMessageDialog(null, 
	                firstPlayer.getName() + ", tocca a te iniziare!", 
	                "Inizio Partita", 
	                JOptionPane.INFORMATION_MESSAGE);
	        });
	    }
	    
	    return firstPlayer;
	}
	
	/**
	 * Aggiorna i punteggi
	 * @param lastTrickWinner: giocatore che ha vinto il turno precedente
	 */
	public void updateScores(Player lastTrickWinner) {
	    for (int teamID = 0; teamID <= 1; teamID++) {
	        double handPoints = 0.0;

	        for (Player p : players) {
	            if (this.team.get(p) == teamID) {
	                for (Card c : p.getTakenCards()) {
	                	handPoints += c.getRank().getPoints();
	                }
	            }
	        }

	        // punto bonus per chi vince l'ultimo turno (+1.0 punto) 
	        if (this.team.get(lastTrickWinner) == teamID) {
	        	handPoints += 1.0;
	        }

	        // arrotonda il punteggio
	        int integerPoints = (int) Math.floor(handPoints);

	        // aggiorna il punteggio globale
	        int currentTotal = this.totalScores.getOrDefault(teamID, 0);
	        this.totalScores.put(teamID, currentTotal + integerPoints);

	        System.out.println("SQUADRA " + teamID + " ha segnato " + integerPoints + " punti.");
	    }

	    // svuota pila dei giocatori a fine mano
	    for (Player p : players) {
	        p.getTakenCards().clear();
	    }
	}
	
	/**
	 * Aggiorna lo stato del gioco.
	 * @return stato del gioco
	 */
	public GameState updateGameState() {
		int maxScore = Collections.max(totalScores.values());
		// Se i punti target vengono superati il gioco è finito
		if (maxScore >= targetScore) {
				this.gameState = GameState.OVER;
		}
		return this.gameState;	
	}
	
	/**
	 * Verifica se il giocatore umano è nella squadra vincente
	 * @return true o false se il team vincente è del giocatore umano o no
	 */
	public boolean didHumanWon() {
	    int winningTeamId = getWinningTeamId();
	    Player human = players.get(0);
	    int humanTeamId = team.get(human);
	    return humanTeamId == winningTeamId;	    
	}

	/**
	 * Ritorna l'id della squadra vincente
	 * @return id della squadra vincente
	 */
	public int getWinningTeamId() {
	    Integer maxScore = Collections.max(totalScores.values());
	    
	    return totalScores.entrySet().stream()
	        .filter(entry -> maxScore.equals(entry.getValue()))
	        .map(Map.Entry::getKey)
	        .findFirst() 
	        .orElse(-1); 
	}
	
	/**
	 * Aggiorna il valore di humanWon per usarlo nel controller
	 */
	public void setHumanWon() {
		// safety check se non ci sono punti
	    if (totalScores == null || totalScores.isEmpty()) {
	        this.humanWon = false;
	        return;
	    }
	    this.humanWon = didHumanWon();
	}
	
	// GETTERS
	
	public boolean getHumanWon() {return humanWon;}
	
	public int getTargetScore() {return targetScore;}

	public List<Player> getPlayers() {return players;}

	public Player getFirstPlayer() {return firstPlayer;}

	public GameType getType() {return type;}
	
	public GameState getGameState() {return gameState;}
	
	public Map<Player, Integer> getTeam() {return team;}

	public Map<Integer, Integer> getTotalScores() {return totalScores;}
	
	public int getDeckSize() {return (deck != null) ? deck.getCards().size() : 40;}
}