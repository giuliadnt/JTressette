package strategies;

import model.Card;
import model.Player;
import model.TrickContext;

/**
 * Classe che implementa la strategia di gioco di un giocatore umano
 * @author Giulia Donato
 * @version 1.0
**/
public class HumanStrategy implements PlayStrategy {

    private Card selectedCard;
    
    // Stato della carta usato in GameView per rimuoverla visivamente dalla mano del giocatore
    //private boolean cardConsumed = false;

    @Override
    public synchronized Card playCard(Player player, TrickContext context) {
        selectedCard = null;
        //cardConsumed = false;

        while (selectedCard == null) {
            try {
                wait();
                // Controlla se la carta selezionata è valida
                if (selectedCard != null && !isValid(player, selectedCard, context)) {
                    System.out.println("Mossa non valida! Devi rispondere a " + context.getPalo());
                    
                    // pop up di errore se la carta non è valida
                    javax.swing.JOptionPane.showMessageDialog(null, 
                            "Mossa non valida! Devi rispondere a " + context.getPalo(), 
                            "Errore", 
                            javax.swing.JOptionPane.WARNING_MESSAGE);
                    
                    selectedCard = null; 
                }
            } catch (InterruptedException ignored) {}
        }

        //cardConsumed = true;
        return selectedCard; 
    }

    /**
     * Determina se la carta giocata è valida
     * @param p giocatore
     * @param choice carta scelta
     * @param context contesto
     * @return true o false se la carta selezionata è valida in base al contesto
     */
    private boolean isValid(Player p, Card choice, TrickContext context) {
        // Prima carta giocata, il seme scelto diventa palo
    	if (context.getPalo() == null) return true; 
    	// Il seme della carta giocata è lo stesso del palo
        if (choice.getSuit().equals(context.getPalo())) return true; 
        
        // Controlla se la carta scelta è valida quando il seme scelto non combacia col palo
        boolean hasPalo = p.getPlayerCards().stream()
        				   .anyMatch(c -> c.getSuit().equals(context.getPalo()));
        
        // Il giocatore non ha carte dello stesso seme del palo, accetta seme diverso
        return !hasPalo; 
    }
    
    public synchronized void setCardChosen(Card card) {
        this.selectedCard = card;
        this.notifyAll(); 
    }

	//public boolean isCardConsumed() {
	//	return cardConsumed;
	//}
}
