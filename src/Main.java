import java.io.IOException;
import javax.swing.*;
import view.MenuView;
import view.ScoreBoardView;
import view.GameView;
import view.MainFrame;
import controller.GameController;

/**
 * Entry point del gioco
 * @author Giulia Donato
 * @version 1.0
**/
public class Main {
    public static void main(String[] args) {
        // Creazione interfaccia avviene in EDT (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            try {
                
                MainFrame frame = new MainFrame();       
                MenuView menuView = new MenuView();
                GameView gameView = new GameView();
                ScoreBoardView scoreBoardView = new ScoreBoardView();

                frame.addView(menuView, MainFrame.MENU_VIEW);
                frame.addView(gameView, MainFrame.GAME_VIEW);
                frame.addView(scoreBoardView, MainFrame.SCOREBOARD_VIEW);

                // Inizializza il Controller 
                new GameController(frame, menuView, gameView, scoreBoardView);

                // Proprietà del frame
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(1200, 850); 
                frame.setResizable(true);
                frame.setLocationRelativeTo(null); 

                // Mostra il Menu iniziale
                frame.showView(MainFrame.MENU_VIEW);
                frame.setVisible(true);

                System.out.println("[Main] Gioco avviato!");

            } catch (IOException e) {
                // Critical error: caricamento immagini fallace
                JOptionPane.showMessageDialog(null, 
                    "Errore critico nel caricamento degli asset: " + e.getMessage(), 
                    "Errore di Inizializzazione", 
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}