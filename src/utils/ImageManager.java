package utils;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import javax.swing.ImageIcon;

import model.Card;
import model.Player;
import strategies.HumanStrategy;


/**
 * Classe per la gestione delle immagini
 * @author Giulia Donato
 * @version 1.0
**/
public class ImageManager {

    private static final Map<String, ImageIcon> cache = new HashMap<>();
    private static final Map<String, ImageIcon> CACHE = new HashMap<>();

	private static HashMap<Player, ImageIcon> playerMap;

	/**
	 * Ritorna un'immagine generica
	 * @param path percorso file
	 * @param w larghezza
	 * @param h altezza
	 * @return immagine nel file scalata
	 */
    public static ImageIcon get(String path, int w, int h) {
        String key = path + "_" + w + "x" + h;

        if (!cache.containsKey(key)) {
            Image img = new ImageIcon(
                ImageManager.class.getClassLoader().getResource(path)
            ).getImage();

            Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            
            // immagine scalata salvata nella cache per evitare di ripetere 
            // l'operazione da zero ogni volta
            cache.put(key, new ImageIcon(scaled));
        }
        return cache.get(key);
    }


    /**
     * Ritorna l'immagine del fronte della carta
     * @return immagine fronte carta
     */
    public static ImageIcon cardFront(Card card) {
        return CACHE.computeIfAbsent(card.getImageName(), k ->
            get("assets/cards_front/" + k, 80, 120)
        );
    }

    /**
     * Ritorna l'immagine del retro della carta
     * @return immagine retro carta
     */
    public static ImageIcon cardBack() {
        return get("assets/carte-napoletane-retro.jpg", 80, 120);
    }

    /**
     * Ritorna l'avatar per ogni giocatore
     * @param players lista giocatori
     * @return mappa giocatore, avatar
     */
    public static Map<Player, ImageIcon> getAvatars(List<Player> players) {
    	String avatarsPath = "assets/avatars/";
    	playerMap = new HashMap<>();
    	
    	for (Player p: players) {
    		if (p.getStrategy() instanceof HumanStrategy) {
    			// Carica l'avatar per il giocatore umano
    			playerMap.put(p, ImageManager.get(avatarsPath + "human.png", 32, 32));
    			
    		}
    		else {
    			// Usa il nome del giocatore bot per trovare il path dell'avatar da associare
    			playerMap.put(p, ImageManager.get(avatarsPath + p.getName() + ".png", 32, 32));
    		}
    	}
    	
    	return playerMap;
    	
    }

    /**
     * Ritorna l'immagine del tavolo da gioco
     * @return immagine sfondo area gioco
     */
    public static ImageIcon tableBackground() {
        return new ImageIcon(
            ImageManager.class
                .getClassLoader()
                .getResource("assets/tavolo_da_gioco.png")
        );
    }
    
    /**
     * Ritorna l'immagine dell'astronaveo
     * @return immagine sfondo menu e tabella punti
     */
    public static ImageIcon scoreBackground() {
        return new ImageIcon(
            ImageManager.class
                .getClassLoader()
                .getResource("assets/sky.jpg")
        );
    }
    
    /**
     * Ritorna la carta ruotata per le mani dei giocatori posizionati a est/ovest
     * @return immagine retro carta ruotata
     */
    public static ImageIcon rotateIcon(ImageIcon icon, double angleDegrees) {
        int w = icon.getIconWidth();
        int h = icon.getIconHeight();

        // Immagine sorgente 
        BufferedImage src = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = src.createGraphics();
        icon.paintIcon(null, g2, 0, 0);
        g2.dispose();

        double radians = Math.toRadians(angleDegrees);
        int newW = h;
        int newH = w;

        // Immagine destinazione
        BufferedImage dst = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);
        g2 = dst.createGraphics();
        g2.translate(newW / 2, newH / 2);
        g2.rotate(radians);
        g2.translate(-w / 2, -h / 2);
        g2.drawImage(src, 0, 0, null);
        g2.dispose();

        return new ImageIcon(dst);
    }

}
