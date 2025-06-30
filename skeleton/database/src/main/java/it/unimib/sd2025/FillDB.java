
package it.unimib.sd2025;

public class FillDB {
    public static void postData(Database db){
        db.setValue("utente-ABCDEF11A11A111A", "{\"codiceFiscale\":\"ABCDEF11A11A111A\",\"cognome\":\"Rossi\",\"email\":\"mario.rossi@gmail.com\",\"nome\":\"Mario\",\"saldoConvertitoInBuoni\":123.0,\"saldoDisponibile\":377.0,\"saldoUtilizzato\":0.0}");
        db.setValue("utente-ABCDEF11A11A111B", "{\"codiceFiscale\":\"ABCDEF11A11A111B\",\"cognome\":\"Bianchi\",\"email\":\"luca.bianchi@gmail.com\",\"nome\":\"Luca\",\"saldoConvertitoInBuoni\":67.0,\"saldoDisponibile\":433.0,\"saldoUtilizzato\":0.0}");
        db.setValue("utente-ABCDEF11A11A111C", "{\"codiceFiscale\":\"ABCDEF11A11A111C\",\"cognome\":\"Verdi\",\"email\":\"giovanni.verdi@gmail.com\",\"nome\":\"Giovanni\",\"saldoConvertitoInBuoni\":161.0,\"saldoDisponibile\":339.0,\"saldoUtilizzato\":0.0}");
        db.setValue("utente-ABCDEF11A11A111D", "{\"codiceFiscale\":\"ABCDEF11A11A111D\",\"cognome\":\"Neri\",\"email\":\"francesca.neri@gmail.com\",\"nome\":\"Francesca\",\"saldoConvertitoInBuoni\":225.0,\"saldoDisponibile\":275.0,\"saldoUtilizzato\":0.0}");

        db.setValue("buono-1", "{\"id\":1,\"importo\":12.0,\"tipo\":\"cinema\",\"isConsumato\":false,\"dataCreazione\":\"2023-10-01\",\"dataConsumo\":null,\"CFProprietario\":\"ABCDEF11A11A111A\"}");
        db.setValue("buono-2", "{\"id\":2,\"importo\":111.0,\"tipo\":\"musica\",\"isConsumato\":false,\"dataCreazione\":\"2023-10-02\",\"dataConsumo\":null,\"CFProprietario\":\"ABCDEF11A11A111A\"}");
        db.setValue("buono-3", "{\"id\":3,\"importo\":32.0,\"tipo\":\"concerti\",\"isConsumato\":false,\"dataCreazione\":\"2023-10-01\",\"dataConsumo\":null,\"CFProprietario\":\"ABCDEF11A11A111B\"}");
        db.setValue("buono-4", "{\"id\":4,\"importo\":45.0,\"tipo\":\"cinema\",\"isConsumato\":false,\"dataCreazione\":\"2023-10-02\",\"dataConsumo\":null,\"CFProprietario\":\"ABCDEF11A11A111B\"}");
        db.setValue("buono-5", "{\"id\":5,\"importo\":76.0,\"tipo\":\"libri\",\"isConsumato\":false,\"dataCreazione\":\"2023-10-01\",\"dataConsumo\":null,\"CFProprietario\":\"ABCDEF11A11A111C\"}");
        db.setValue("buono-6", "{\"id\":6,\"importo\":85.0,\"tipo\":\"musica\",\"isConsumato\":false,\"dataCreazione\":\"2023-10-02\",\"dataConsumo\":null,\"CFProprietario\":\"ABCDEF11A11A111C\"}");
        db.setValue("buono-7", "{\"id\":7,\"importo\":26.0,\"tipo\":\"cinema\",\"isConsumato\":false,\"dataCreazione\":\"2023-10-01\",\"dataConsumo\":null,\"CFProprietario\":\"ABCDEF11A11A111D\"}");
        db.setValue("buono-8", "{\"id\":8,\"importo\":199.0,\"tipo\":\"concerti\",\"isConsumato\":false,\"dataCreazione\":\"2023-10-02\",\"dataConsumo\":null,\"CFProprietario\":\"ABCDEF11A11A111D\"}");

        db.setValue("buoni-ABCDEF11A11A111A", "[1,2]");
        db.setValue("buoni-ABCDEF11A11A111B", "[3,4]");
        db.setValue("buoni-ABCDEF11A11A111C", "[5,6]");
        db.setValue("buoni-ABCDEF11A11A111D", "[7,8]");
        System.out.println("Database inizializzato con dati di esempio.");
    }
}