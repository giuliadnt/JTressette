package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import model.Game;
import utils.ImageManager;

/**
 * Classe che rappresenta il menu del gioco
 * @author Giulia Donato
 * @version 1.0
**/
public class MenuView extends JPanel {

    private static final long serialVersionUID = 1L;
    private JTextField nameField;
    private JComboBox<String> modeCombo;
    private JComboBox<Integer> pointsCombo;
    private JButton startButton;
    private Image menuBackground;

    /**
     * Costruttore della classe
     */
    public MenuView() {
        setLayout(new GridBagLayout());
        // Sfondo astronave
        menuBackground = ImageManager.scoreBackground().getImage();

        // Area centrale semi-trasparente
        JPanel glassTable = new JPanel();
        glassTable.setLayout(new BoxLayout(glassTable, BoxLayout.Y_AXIS));
        // Colore(20, 20, 40) blu scuro, opacità: 180 
        glassTable.setBackground(new Color(20, 20, 40, 180)); 
        glassTable.setOpaque(true); 
        glassTable.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        // Titolo Gioco
        JLabel titleLabel = new JLabel("JTRESSETTE");
        titleLabel.setFont(new Font("Impact", Font.BOLD, 52)); 
        titleLabel.setForeground(new Color(248, 241, 238));
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);
        glassTable.add(titleLabel);
        glassTable.add(Box.createVerticalStrut(30));

        // Input nome
        JLabel namePrompt = new JLabel("Inserisci il tuo nome:");
        namePrompt.setForeground(Color.WHITE);
        namePrompt.setAlignmentX(CENTER_ALIGNMENT);
        glassTable.add(namePrompt);
        
        nameField = new JTextField(15);
        nameField.setMaximumSize(new Dimension(200, 30)); // Prevents stretching
        glassTable.add(Box.createVerticalStrut(5));
        glassTable.add(nameField);
        glassTable.add(Box.createVerticalStrut(20));

        // Menu a tendina selezione modalità gioco
        JLabel modeLabel = new JLabel("Modalità:");
        modeLabel.setForeground(Color.WHITE);
        modeLabel.setAlignmentX(CENTER_ALIGNMENT);
        glassTable.add(modeLabel);
        
        modeCombo = new JComboBox<>(new String[]{"Semplice", "Squadre"});
        modeCombo.setMaximumSize(new Dimension(200, 30));
        glassTable.add(Box.createVerticalStrut(5));
        glassTable.add(modeCombo);
        glassTable.add(Box.createVerticalStrut(20));

        // Menu a tendina selezione punteggio finale
        JLabel pointsLabel = new JLabel("Punti:");
        pointsLabel.setForeground(Color.WHITE);
        pointsLabel.setAlignmentX(CENTER_ALIGNMENT);
        glassTable.add(pointsLabel);
        
        pointsCombo = new JComboBox<>(new Integer[]{21, 31});
        pointsCombo.setMaximumSize(new Dimension(200, 30));
        glassTable.add(Box.createVerticalStrut(5));
        glassTable.add(pointsCombo);
        glassTable.add(Box.createVerticalStrut(30));

        // Pulsante inizio gioco
        startButton = new JButton("Gioca");
        startButton.setFont(new Font("Impact", Font.BOLD, 28));
        startButton.setForeground(new Color(70, 130, 180));
        startButton.setAlignmentX(CENTER_ALIGNMENT);
        glassTable.add(startButton);

        add(glassTable);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (menuBackground != null) {
            g.drawImage(menuBackground, 0, 0, getWidth(), getHeight(), this);
        }
    }

    // Listener pulsante inizio gioco
    public void addStartListener(ActionListener al) {
        startButton.addActionListener(al);
    }

    // GETTERS
    public String getHumanPlayerName() {return nameField.getText().trim();}

    public int getSelectedPoints() {return (Integer) pointsCombo.getSelectedItem();}

    public Game.GameType getSelectedMode() {
        String selected = (String) modeCombo.getSelectedItem();
        return "Semplice".equals(selected) ? Game.GameType.SIMPLE : Game.GameType.TEAMS;
    }

    // TEST
    public static void main(String[] args) {
        JFrame frame = new JFrame("Menu JTressette");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.add(new MenuView());
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}