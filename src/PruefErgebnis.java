public class PruefErgebnis {
    private final boolean erfolgreich;
    private final boolean gesperrt;
    private final int verbleibendeVersuche;
    private final String anfrageStatus;
    private final String fundStatus;
    private final String meldung;

    public PruefErgebnis(boolean erfolgreich, boolean gesperrt, int verbleibendeVersuche,
                         String anfrageStatus, String fundStatus, String meldung) {
        this.erfolgreich = erfolgreich;
        this.gesperrt = gesperrt;
        this.verbleibendeVersuche = verbleibendeVersuche;
        this.anfrageStatus = anfrageStatus;
        this.fundStatus = fundStatus;
        this.meldung = meldung;
    }

    public boolean isErfolgreich() {
        return erfolgreich;
    }

    public boolean isGesperrt() {
        return gesperrt;
    }

    public int getVerbleibendeVersuche() {
        return verbleibendeVersuche;
    }

    public String getAnfrageStatus() {
        return anfrageStatus;
    }

    public String getFundStatus() {
        return fundStatus;
    }

    public String getMeldung() {
        return meldung;
    }
}
