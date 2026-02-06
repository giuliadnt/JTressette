package model;

import java.util.Objects;

/**
 * Classe che rappresenta una carta da gioco 
 * @author Giulia Donato
 * @version 1.0
**/

public class Card implements Comparable<Card> {
    private Suit suit;
    private Rank rank;

    /**
     * Costruttore della classe
     * @param suit seme della carta
     * @param rank rango della carta
     */
    public Card(Suit suit, Rank rank) {
        this.suit = suit;
        this.rank = rank;
    }
    
    /**
     * Genera il nome dei file individuali per ogni carta
     * @return stringa che mappa il path del file immagine per ogni carta
     * es: asso-di-bastoni.png
     */
    public String getImageName() {
        return rank.getSymbol().toLowerCase() + "-di-" + suit.name().toLowerCase() + ".jpg";
    }
    
    @Override
    public boolean equals(Object obj)
    {
       if (!(obj instanceof Card))
          return false;
       if (obj == this)
          return true;

       Card that = (Card)obj;
       return that.getRank() == getRank() && that.getSuit() == getSuit();
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(getRank(), getSuit());
    }

    /**
     * Compara due carte per stabilire il rango superiore
     * @param other carta contro la quale viene comparata una carta in particolare
     * @return intero che rappresenta la differenza di valore tra i ranghi delle due carte
     */
    @Override
    public int compareTo(Card other) {        
        return Integer.compare(this.rank.getRankValue(), other.rank.getRankValue());
    }
    
    @Override
    public String toString() {
        return rank + " di " + suit;
    }
    
    // GETTERS
    public Suit getSuit() {return suit;}

    public Rank getRank() {return rank;}
}