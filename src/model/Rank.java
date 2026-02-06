package model;

/**
 * Classe che enumera il rango di ogni carta
 * @author Giulia Donato
 * @version 1.0
**/
public enum Rank {
    TRE(10, "Tre", 0.33),    
    DUE(9, "Due", 0.33),    
    ASSO(8, "Asso", 1.0),    
    RE(7, "Dieci", 0.33),    
    CAVALLO(6, "Nove", 0.33), 
    FANTE(5, "Otto", 0.33),  
    SETTE(4, "Sette", 0.0),   
    SEI(3, "Sei", 0.0), 
    CINQUE(2, "Cinque", 0.0), 
    QUATTRO(1, "Quattro", 0.0);
    
    private final int rank;
    private final String symbol; 
    private final double points; 
    
    /**
     * Costruttore della classe enum
     * @param rank grado della carta durante la "presa"
     * @param symbol valore letterale della carta
     * @param points punti garantiti dalla carta
     */
    Rank(int rank, String symbol, double points) {
    	this.rank = rank;
        this.symbol = symbol;
        this.points = points;
    }
    
    @Override
    public String toString() {
        return symbol;
    }
    
    // GETTERS
    public int getRankValue() {return rank;}
    
    public String getSymbol() {return symbol;}
    
    public double getPoints() {return points;}
}