package view;


import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import model.Game;
import model.Player;
import utils.ImageManager;

/**
 * Classe che rappresenta la tabella punteggi
 * @author Giulia Donato
 * @version 1.0
**/
public class ScoreBoardView extends JPanel {
    private static final long serialVersionUID = 1L;
    private Image scoresBackground;
    private JButton restart;
    private JPanel entriesContainer;
	
    /**
     * Costruttore della classe
     */
    public ScoreBoardView() {
        setLayout(new GridBagLayout());
        // Immagine sfondo: astronave
        scoresBackground = ImageManager.scoreBackground().getImage();

        // Pannello semi-trasparente punteggi
        JPanel clearPanel = new JPanel();
        clearPanel.setLayout(new BoxLayout(clearPanel, BoxLayout.Y_AXIS));
        clearPanel.setBackground(new Color(20, 20, 40, 150)); 
        clearPanel.setOpaque(true); 
        clearPanel.setBorder(BorderFactory.createEmptyBorder(50, 70, 50, 70));

        // Titolo tabella
        JLabel title = new JLabel("RISULTATI FINALI");
        title.setFont(new Font("Impact", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);
        clearPanel.add(title);
        clearPanel.add(Box.createVerticalStrut(25));

        // Crea tabella dentro il pannello semi-trasparente
        this.entriesContainer = new JPanel(new GridBagLayout());
        this.entriesContainer.setOpaque(false); 
        clearPanel.add(this.entriesContainer);

        clearPanel.add(Box.createVerticalStrut(30));
        restart = new JButton("Nuova Partita");
        restart.setFont(new Font("Impact", Font.BOLD, 28));
        restart.setForeground(new Color(70, 130, 180));
        restart.setAlignmentX(CENTER_ALIGNMENT);
        clearPanel.add(restart);

        add(clearPanel); 
    }

    /**
    * Riempe la tabella punteggi prendendo i dati dalla partita corrente
    * @param game partita corrente
    */
    public void fillScoreBoard(Game game) {
        entriesContainer.removeAll();
        
        List<Player> allPlayers = game.getPlayers();
        Map<Player, Integer> playerToTeamMap = game.getTeam(); 
        Map<Integer, Integer> totalScores = game.getTotalScores(); 
        Map<Player, ImageIcon> avatars = ImageManager.getAvatars(allPlayers);
        
        // punteggio vincente
        int winningScore = totalScores.values().stream().max(Integer::compare).orElse(0);

        // inizia dalla riga 0 della tabella
        int row = 0;
        for (Player p : allPlayers) {
            
        	// Per ogni giocatore: team id, punteggio, avatar
            int teamId = playerToTeamMap.getOrDefault(p, 0);
            int score = totalScores.getOrDefault(teamId, 0);
            
            ImageIcon icon = avatars.get(p);
            Image img = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            JLabel avatarLabel = new JLabel(new ImageIcon(img));
            
            // Testo punteggi
            JLabel scoreLabel = new JLabel(p.getName() + ": " + score + " PT");
            scoreLabel.setFont(new Font("Impact", Font.ITALIC, 22));
            
            // Evidenzia in oro il punteggio dei vincitori
            if (score == winningScore && score > 0) {
                scoreLabel.setForeground(new Color(255, 215, 0));
            } else {
                scoreLabel.setForeground(Color.WHITE);
            }

            // Proprietà tabella
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 20, 10, 20);
            gbc.gridy = row;
            
            // Colonna giocatore/avatar
            gbc.gridx = 0;
            entriesContainer.add(avatarLabel, gbc);
            
            // Colonna punteggio
            gbc.gridx = 1;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.ipadx = 100; 
            entriesContainer.add(scoreLabel, gbc);
            
            row++;
        }
        
        entriesContainer.revalidate();
        entriesContainer.repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(scoresBackground, 0, 0, getWidth(), getHeight(), this);
    }
    
    //Listener pulsante inizia nuova partita
    public void addStartListener(ActionListener al) {
        restart.addActionListener(al);
    }

	
	// GETTERS
	public Image getScoresBackground() {return scoresBackground;}
	
	// TEST
	public static void main(String[] args) {
	    JFrame frame = new JFrame("Game Over Test");
	    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	    frame.setSize(500, 700);
	   
	   
	    ScoreBoardView view = new ScoreBoardView();
	    frame.add(view);
	    frame.setVisible(true);
	}


}
