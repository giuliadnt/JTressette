package view;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;

/**
 * Classe che rappresenta il frame principale dell'interfaccia grafica
 * @author Giulia Donato
 * @version 1.0
**/
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
	private CardLayout cardLayout;
    private JPanel mainPanel;

    public static final String MENU_VIEW = "MENU";
    public static final String GAME_VIEW = "GAME";
    public static final String SCOREBOARD_VIEW = "SCOREBOARD";

    /**
     * Costruttore della classe
     * @throws IOException
     */
    public MainFrame() throws IOException {
        super("JTressette");

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Icona del gioco (simbolo denari)
        setIconImage(ImageIO.read(new File("src/assets/icon_den.png")));
        
        setSize(800, 600);
        setLocationRelativeTo(null); // center on screen

        add(mainPanel);
    }

    /**
     * Aggiungi vista alla finestra principale
     * @param view classe della vista
     * @param name nome della vista
     */
    public void addView(JPanel view, String name) {
        mainPanel.add(view, name);
    }

    /**
     * Mostra vista     
     * @param name nome della vista
     */
    public void showView(String name) {
    	System.out.println("Vista corrente: " + name);
        cardLayout.show(mainPanel, name);
    }
}
