package utils;

import java.io.*;
import model.Player;

/**
 * Classe per la gestione del profilo giocatore umano
 * @author Giulia Donato
 * @version 1.0
**/
public class ProfileManager {
    
    private String profilePath;
    private Player humanPlayer;
    private final String DIR_NAME = "data";

    /**
     * Costruttore della classe
     * @param humanPlayer giocatore umano
     */
    public ProfileManager(Player humanPlayer) {
        this.humanPlayer = humanPlayer;
        this.profilePath = DIR_NAME + "/" + humanPlayer.getName() + "_" + humanPlayer.getId() + ".profile";        
        
        File directory = new File(DIR_NAME);
        // se non esiste la directory viene create
        if (!directory.exists()) {
            directory.mkdirs(); 
        }
    }

    /**
     * Salva i dati sul profilo del giocatore
     */
    public void saveProfile() {
        
    	try (DataOutputStream profileOut = new DataOutputStream(new FileOutputStream(profilePath))) {
            profileOut.writeInt(humanPlayer.getWins());
            System.out.println("Salvataggio riuscito in: " + profilePath);
        } catch (IOException e) {
            System.err.println("Impossibile salvare il file: " + e.getMessage());
        }
    }

    /**
     * Carica il profilo del giocatore umano (se esistente)
     */
    public void loadProfile() {
        File file = new File(profilePath);
        
        // Se il file non esiste, il metodo termina
        // il computo vittorie resta 0 (inizializzato nel campo wins in Player)
        if (!file.exists()) {
            System.out.println("Nessun profilo trovato per " + humanPlayer.getName() + ". Inizio da zero.");
            return;
        }

        // Se il profilo esiste viene aggiornato
        try (DataInputStream profileIn = new DataInputStream(new FileInputStream(file))) {
            
            int wins = profileIn.readInt();
            humanPlayer.setWins(wins);
            
            System.out.println("Profilo caricato: " + humanPlayer.getName() + " con " + wins + " vittorie.");
        } catch (IOException e) {
            System.err.println("Errore nel caricamento del profilo: " + e.getMessage());
        }
    }
}