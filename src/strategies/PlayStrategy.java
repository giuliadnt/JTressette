package strategies;

import model.Card;
import model.Player;
import model.TrickContext;

/**
 * Definisce il contratto per un giocatore generico
 * Le classi che implementano l'interfaccia devono definire
 * la logica con cui un giocatore (bot o umano) seleziona la carta 
 * @author Giulia Donato
 * @version 1.0
 */
public interface PlayStrategy {
	
	/**
	 * Gioca la carta selezionata
	 * @param player giocatore umano o bot
	 * @param context contesto del turno (carte sul tavolo, palo, ...)
	 * @return carta giocata
	 */
    Card playCard(Player player, TrickContext context);
}
