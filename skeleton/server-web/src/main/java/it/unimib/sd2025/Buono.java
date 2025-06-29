package it.unimib.sd2025;

import java.time.LocalDate;

public class Buono{
    static final String[] tipi = {"cinema", "musica", "concerti", "eventi culturali", "libri", "musei", "strumenti musicali", "teatro", "danza"};

    private int id;
    private double importo;
    private String tipo;
    private boolean isConsumato = false;
    private LocalDate dataCreazione;
    private LocalDate dataConsumo = null;
    private String CFProprietario;

    public Buono(){}
    
    public int getId(){
        return id;
    }

    public boolean setId(int id){
        if(id >= 0){
            this.id = id;
            return true;
        }
        return false;
    }

    public double getImporto(){
        return importo;
    }

    public boolean setImporto(double importo){
        if(importo > 0){
            this.importo = importo;
            return true;
        }
        return false;
    }

     public String getTipo(){
        return tipo;
    }

    public Boolean setTipo(String tipo){
        // assegno il tipo se è compreso in quelli possibili
        for(String t : tipi){
            if(t.equals(tipo)){
                this.tipo = tipo;
                return true;
            }
        }
        return false;
    }

    public boolean getIsConsumato(){
        return isConsumato;
    }

    public void setIsConsumato(Boolean isConsumato){
        this.isConsumato = isConsumato;
    }

    public LocalDate getDataCreazione(){
        return dataCreazione;
    }

    public void setDataCreazione(LocalDate data){
        dataCreazione = data;
    }

    public LocalDate getDataConsumo(){
        return dataConsumo;
    }

    public void setDataConsumo(LocalDate data){
        dataConsumo = data;
    }

    public String getCFProprietario(){
        return CFProprietario;
    }

    public void setCFProprietario(String CF){
        CFProprietario = CF;
    }
}