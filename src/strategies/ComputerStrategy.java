package strategies;


import java.util.ArrayList;
import java.util.List;

import model.Card;
import model.Player;
import model.Rank;
import model.Suit;
import model.TrickContext;

/**
 * Classe che implementa la strategia di gioco di un giocatore bot
 * @author Giulia Donato
 * @version 1.0
**/
public class ComputerStrategy implements PlayStrategy {

	
	/**
	 * Elenca le carte dello stesso seme nella mano del giocatore
	 * @param playerCards mano di carte
	 * @param suit seme
	 * @return lista di carte dello stesso seme contenute nella mano del giocatore
	 */
	public List<Card> getCardsOfSuit(List<Card> playerCards, Suit suit) {
		List<Card> sameSuitCards = new ArrayList<>();
		for (Card c : playerCards) {
			if (c.getSuit().equals(suit)) {
				sameSuitCards.add(c);
			}
		}
		return sameSuitCards;
	}
		
	/**
	 * Trova la carta più bassa vincente
	 * @param playerCards mano di carte del giocatore
	 * @param currentWinningCard carta più forte sul tavolo
	 * @return carta più debole in mano che sia più forte della carta vincente
	 */
	public Card getWinningCard(List<Card> playerCards, Card currentWinningCard) {
		return playerCards.stream()
				.filter(card -> card.getSuit().equals(currentWinningCard.getSuit()))
				.filter(card -> card.compareTo(currentWinningCard) > 0)
	            .min(Card::compareTo) 
                .orElse(null);
	}
	
	/**
	 * Identifica la carta più debole in una collezione di carte
	 * @param cardCollection collezione di carte
	 * @return carta più debole
	 */
	public Card getWeakestCard(List<Card> cardCollection) {
	    return cardCollection.stream()
	               .min(Card::compareTo)
	               .orElse(null);
	}
	

	/**
	 * Identifica il seme più forte nella mano di carte
	 * @param playerCards carte in mano al giocatore
	 * @return seme più forte
	 */
	public Suit getStrongestSuit(List<Card> playerCards) {
		Suit strongestSuit = null;
		int bestScore = -1;
		 for (Suit suit : Suit.values()) {
			 List<Card> sameSuitCards = getCardsOfSuit(playerCards, suit);
			 if (sameSuitCards.size() < 2) {
				 continue;
			 }
			 int score = sameSuitCards.size();
			 
			 for (Card c : sameSuitCards) {
		            if (c.getRank().equals(Rank.ASSO)) {
		                score += 2;
		            } else if (c.getRank().equals(Rank.TRE)) {
		                score += 2;
		            }
		        }

		        if (score > bestScore) {
		            bestScore = score;
		            strongestSuit = suit;
		        }	 
		 }
		 return strongestSuit;
	}
	
	/**
	 * Determina se le carte in mano hanno almeno una carta dello stesso seme del palo
	 * @param playerCards carte in mano al giocatore
	 * @param palo seme da seguire nel turno
	 * @return true o false se le carte in mano hanno almeno un seme uguale al palo
	 */
	public boolean hasPalo(List<Card> playerCards, Suit palo) {
		boolean found = playerCards.stream()
        .anyMatch(obj -> obj.getSuit().equals(palo));
		return found; 
    }
	
	/**
	 * Strategia se il bot gioca per primo
	 * @param playerCards carte in mano al giocatore
	 * @return carta da giocare
	 */
	public Card lead(List<Card> playerCards) {
	    Suit strongestSuit = getStrongestSuit(playerCards);

	    // Gioca la carta più bassa del seme più forte
	    if (strongestSuit != null) {
	        List<Card> sameSuitCards = getCardsOfSuit(playerCards, strongestSuit);
	        return getWeakestCard(sameSuitCards);
	    }

	    // Se non ha semi forti: gioca la carta più bassa in mano
	    return getWeakestCard(playerCards);
	}
	
	/**
	 * Strategia se il bot non gioca per primo
	 * @param playerCards carte in mano al giocatore
	 * @return carta da giocare
	 */
	public Card follow(List<Card> playerCards, TrickContext context) {

		// Se ha carte dello stesso seme del palo
	    if (hasPalo(playerCards, context.getPalo())) {
	        List<Card> sameSuitCards = getCardsOfSuit(playerCards, context.getPalo());

	        // Gioca la carta più debole superiore alla carta vincente
	        Card winningCard = getWinningCard(sameSuitCards, context.getWinningCard());
	        if (winningCard != null) {
	            return winningCard; 
	        }

	        // Non ha carte più forti: gioca la carta più debole di quel seme
	        return getWeakestCard(sameSuitCards);
	    }

	    // Non ha carte dello stesso seme: gioca carta più debole
	    return getWeakestCard(playerCards);
	  
	}


	@Override
	public Card playCard(Player player, TrickContext context) {
		Card chosenCard = null;
	    List<Card> playerHand = player.getPlayerCards();

	    // Determina la strategia in base a chi è il primo giocatore nel turno
	    if (context.getLeadingPlayer().getName().equals(player.getName())) {
	    	chosenCard = lead(playerHand);
	    } else {
	    	chosenCard = follow(playerHand, context);
	    }
	    System.out.println(player.getName() + " ha giocato: " + chosenCard);
	    player.getPlayerCards().remove(chosenCard);
	    return chosenCard;
	}

	


   

}
