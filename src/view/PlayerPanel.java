package view;


import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;

import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;

import model.Card;
import model.Player;
import strategies.HumanStrategy;
import utils.ImageManager;

/**
 * Classe che gestisce l'area giocatore dentro la GameView
 * @author Giulia Donato
 * @version 1.0
**/
public class PlayerPanel extends JPanel{
	
	private static final long serialVersionUID = 1L;
	private String position;
	private JLabel avatarLabel;
	private JPanel handPanel;
	
	/**
	 * Costruttore della classe
	 * @param position orientamento giocatore entro il layout 
	 */
	public PlayerPanel(String position) {
	    this.position = position;
	   
	    setLayout(new BorderLayout());
	    setOpaque(false); 

	    // Inizializza il pannello giocatore in base all'orientamento
	    if (position.equals("NORTH") || position.equals("SOUTH")) {
	        
	    	// Mano carte disposta orizzontalmente con overlap carte
	        this.handPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, -40, 5));
	        
	        // Ridimensiona per includere carte e avatar
	        this.setPreferredSize(new Dimension(800, 180));
	        this.handPanel.setPreferredSize(new Dimension(800, 160)); 
	    } else {
	    	
	        // Mano carte disposta verticalmente
	        this.handPanel = new JPanel();
	        this.handPanel.setLayout(new BoxLayout(handPanel, BoxLayout.Y_AXIS));
	        
	        // Ridimensiona per evitare di tagliare le carte
	        this.setPreferredSize(new Dimension(160, 500));
	        this.handPanel.setPreferredSize(new Dimension(150, 450));
	    }
	    this.handPanel.setOpaque(false);
	    
	    // Proprietà avatar
	    this.avatarLabel = new JLabel();
	    this.avatarLabel.setHorizontalAlignment(JLabel.CENTER);
	    this.avatarLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
	    
	    createPanel();
	}
	
	/**
	 * Genera il pannello per ogni posizione
	 */
	private void createPanel() {
	    this.setLayout(new BorderLayout());
	    this.setOpaque(false);

	    switch (position) {
	        case "SOUTH":
	            add(avatarLabel, BorderLayout.SOUTH); // Avatar vicino al bordo inferiore
	            add(handPanel, BorderLayout.CENTER);  // Carte sopra l'avatar
	            break;
	        case "NORTH":
	            add(avatarLabel, BorderLayout.NORTH); // Avatar vicino al bordo superiore
	            add(handPanel, BorderLayout.CENTER);  // Carte sotto l'avatar
	            break;
	        case "WEST":
	            add(avatarLabel, BorderLayout.WEST);  // Avatar vicino al bordo di sinistra
	            add(handPanel, BorderLayout.CENTER);  // Carte a destra dell'avatar
	            break;
	        case "EAST":
	            add(avatarLabel, BorderLayout.EAST);  // Avatar vicino al bordo di destra
	            add(handPanel, BorderLayout.CENTER);  // Carte a sinistra dell'avatar
	            break;
	    }
	}
	
	/**
	 * Aggiorna la mano di carte
	 * @param p giocatore
	 * @param playerCards carte in mano al giocatore
	 * @param isHuman è umano o no
	 * @param avatarIcon avatar del giocatore
	 */
	public void updateHand(Player p, List<Card> playerCards, boolean isHuman, ImageIcon avatarIcon) {
	    this.avatarLabel.setIcon(avatarIcon);
	    handPanel.removeAll();

	    boolean isVertical = position.equals("EAST") || position.equals("WEST");

	    if (isVertical) {
	        handPanel.add(Box.createVerticalGlue());
	    }

	    // Posiziona le carte a seconda del giocatore (umano: face up, bot: face down)
	    for (Card c : playerCards) {
	        JLabel cardLabel = new JLabel();
	        ImageIcon icon = isHuman ? ImageManager.cardFront(c) : ImageManager.cardBack();

	        // Le carte delle mano verticali sono ruotate
	        if (!isHuman) {
	            if (position.equals("WEST")) icon = ImageManager.rotateIcon(icon, 90);
	            else if (position.equals("EAST")) icon = ImageManager.rotateIcon(icon, -90);
	        }

	        cardLabel.setIcon(icon);
	        cardLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
	        
	        // Le carte sono selezionabili per il giocatore umano
	        if (isHuman) {
	            cardLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
	            cardLabel.addMouseListener(new java.awt.event.MouseAdapter() {
	                @Override
	                public void mouseClicked(java.awt.event.MouseEvent e) {
	                	((HumanStrategy) p.getStrategy()).setCardChosen(c);
	                }
	            });
	        }
	        
	        handPanel.add(cardLabel);

	        // Overlap delle carte verticali
	        if (isVertical) {
	            handPanel.add(Box.createVerticalStrut(-60)); 
	        }
	    }

	    if (isVertical) {
	        handPanel.add(Box.createVerticalGlue());
	    }

	    handPanel.revalidate();
	    handPanel.repaint();
	    this.revalidate();
	}
	
	// GETTERS
	public String getPosition() {return position;}

	public JLabel getAvatarLabel() {return avatarLabel;}

	public JPanel getHandPanel() {return handPanel;}

}
