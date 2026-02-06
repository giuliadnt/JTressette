package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import strategies.PlayStrategy;

/**
 * Classe che rappresenta un mazzo di carte
 * @author Giulia Donato
 * @version 1.0
**/
public class Player implements PlayStrategy{
	
    private final PlayStrategy strategy;
    protected final String name;
    protected final int id;
    // counter per le vittorie (per salvataggio profilo)
    private int wins = 0;
    // carte in mano al giocatore
    protected List<Card> playerCards = new ArrayList<>();
    // carte prese ad ogni turno (cumulative)
    protected List<Card> takenCards = new ArrayList<>();

    /** Costruttore della classe
     * @param name nome giocatore
     * @param id codice identificativo per salvataggio profilo
     * @param strategy interfaccia strategia giocatore (muta se bot o giocatore umano)
     */
    public Player(String name, int id, PlayStrategy strategy) {
        this.name = name;
        this.id = id;
        this.strategy = strategy;
        
    }

    @Override
    public Card playCard(Player player,TrickContext context) {
        return strategy.playCard(player, context);
    }
    
  
    @Override
	public int hashCode() {
		return Objects.hash(name, id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Player other = (Player) obj;
		return id == other.id && Objects.equals(name , other.name);
	}
	
	public void incrementWins() {
        this.wins++;
    }
	
	public void setWins(int wins) {
	    this.wins = wins;
	}
	
	// GETTERS
	public String getName() {return name;}
	
	public int getId() {return id;}
	
	public int getWins() {return wins;}
	
	public PlayStrategy getStrategy() {return strategy;}

    public List<Card> getPlayerCards() {return playerCards;}
    
    public List<Card> getTakenCards() {return takenCards;}
	
}



