package model;

/**
 * Classe che enumera il seme di ogni carta
 * @author Giulia Donato
 * @version 1.0
**/
public enum Suit {
    COPPE("Coppe"), 
    DENARI("Denari"), 
    BASTONI("Bastoni"), 
    SPADE("Spade");
    
    private final String name;
    
    Suit(String name) {
        this.name = name;
    }
    
    @Override
    public String toString() {
        return name;
    }
    
    
}