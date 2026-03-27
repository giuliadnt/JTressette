package model;

import java.util.List;

/**
 * Classe utilizzata per esporre i dati di un turno 
 * @author Giulia Donato
 * @version 1.0
**/
public class TrickContext {
    private final Suit palo;
    private final Card winningCard;
    private final List<Card> table;
    private final Player leadingPlayer;

    /**
     * Costruttore della classe
     * @param palo seme che gli altri giocatori dovranno rilanciare durante un turno
     * @param winningCard carta più forte del turno
     * @param table carte sul tavolo durante il turno
     * @param leadingPlayer primo giocatore del turno (influenza l'ordine della giocata)
     */
    public TrickContext(Suit palo, Card winningCard, List<Card> table, Player leadingPlayer) {
        this.palo = palo;
        this.winningCard = winningCard;
        this.table = table;
		this.leadingPlayer = leadingPlayer;
    }
    
    // GETTERS
    public Suit getPalo() {return palo;}
    public Card getWinningCard() {return winningCard;}
    public List<Card> getTable() {return table;}
    public Player getLeadingPlayer() {return leadingPlayer;}
}