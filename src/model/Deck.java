package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe che rappresenta un mazzo di carte
 * @author Giulia Donato
 * @version 1.0
**/

public class Deck{
	
	protected final List<Card> cards = new ArrayList<>();
	
	/**
     * Costruttore della classe
     * inizializza il mazzo riempiendo la lista di carte
     */
    public Deck() {
        for (Suit s : Suit.values())
            for (Rank r : Rank.values())
                cards.add(new Card(s, r));
    }
    
    /**
     * Metodo per mischiare il mazzo di carte
     */
    public void shuffle() {
        Collections.shuffle(cards);
    }

    /**
     * Metodo per estrarre una carta dal mazzo
     * @return carta estratta
     */
    public Card draw() {
        return cards.remove(0);
    }
    
    /**
     * Verifica se il mazzo è vuoto
     * @return true (mazzo vuoto) o false (mazzo non vuoto)
     */
    public boolean isEmpty() { 
    	return cards.isEmpty(); 
    	}
    
    // GETTERS
    public List<Card> getCards(){return cards;}
    
    
}
