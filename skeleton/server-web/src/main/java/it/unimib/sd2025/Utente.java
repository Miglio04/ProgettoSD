package it.unimib.sd2025;

public class Utente{
    private String codiceFiscale;
    private String nome;
    private String cognome;
    private String email;
    private double saldoDisponibile;
    private double saldoUtilizzato;
    private double saldoConvertitoInBuoni;
    /*
    public Utente(String CF, String nome, String cognome, String email, double saldoDisponibile, double saldoUtilizzato, double saldoConvertitoInBuoni){
        this.codiceFiscale = CF;
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.saldoDisponibile = saldoDisponibile;
        this.saldoUtilizzato = saldoUtilizzato;
        this.saldoConvertitoInBuoni = saldoConvertitoInBuoni;
    }*/ 

    public Utente(){}

    public String getCodiceFiscale(){
        return codiceFiscale;
    }

    public void setCodiceFiscale(String CodiceFiscale){
        this.codiceFiscale = CodiceFiscale;
    }

    public String getNome(){
        return nome;
    }

    public void setNome(String nome){
        this.nome = nome;
    }

    public String getCognome(){
        return cognome;
    }

    public void setCognome(String cognome){
        this.cognome = cognome;
    }

    public String getEmail(){
        return email;
    }

    public void setEmail(String email){
        this.email = email;
    }

    public double getSaldoDisponibile(){
        return saldoDisponibile;
    }

    public void setSaldoDisponibile(double saldo){
        saldoDisponibile = saldo;
    }

    public double getSaldoUtilizzato(){
        return saldoUtilizzato;
    }

    public void setSaldoUtilizzato(double saldo){
        saldoUtilizzato = saldo;
    }

    public double getSaldoConvertitoInBuoni(){
        return saldoConvertitoInBuoni;
    }

    public void setSaldoConvertitoInBuoni(double saldo){
        saldoConvertitoInBuoni = saldo;
    }

    @Override
    public String toString()
    {
        return "Utente{" +
                "codiceFiscale='" + codiceFiscale + '\'' +
                ", nome='" + nome + '\'' +
                ", cognome='" + cognome + '\'' +
                ", email='" + email + '\'' +
                ", saldoDisponibile=" + saldoDisponibile +
                ", saldoUtilizzato=" + saldoUtilizzato +
                ", saldoConvertitoInBuoni=" + saldoConvertitoInBuoni +
                '}';
    }
    
}