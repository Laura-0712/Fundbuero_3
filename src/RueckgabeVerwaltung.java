import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RueckgabeVerwaltung implements IRueckgabeAPI {
    private static final int MAX_FEHLVERSUCHE = 2;

    private final Map<String, RueckgabeAnfrage> anfragen = new HashMap<>();
    private final Map<String, Integer> fehlversuche = new HashMap<>();

    public RueckgabeVerwaltung(List<RueckgabeAnfrage> anfragen) {
        if (anfragen == null) {
            throw new IllegalArgumentException("Anfragen duerfen nicht null sein.");
        }
        for (RueckgabeAnfrage anfrage : anfragen) {
            if (anfrage == null || anfrage.getAnfrageId() == null
                    || anfrage.getAnfrageId().trim().isEmpty()) {
                throw new IllegalArgumentException("Jede Anfrage benoetigt eine ID.");
            }
            if (this.anfragen.put(anfrage.getAnfrageId(), anfrage) != null) {
                throw new IllegalArgumentException("Anfrage-ID ist nicht eindeutig: "
                        + anfrage.getAnfrageId());
            }
            fehlversuche.put(anfrage.getAnfrageId(), 0);
        }
    }

    @Override
    public PruefErgebnis pruefeEigentumsnachweis(String anfrageId, String antwort) {
        if (antwort == null || antwort.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Bitte geben Sie eine Antwort auf die Kontrollfrage ein.");
        }
        if (anfrageId == null || !anfragen.containsKey(anfrageId)) {
            throw new IllegalArgumentException("Rueckgabeanfrage nicht gefunden: " + anfrageId);
        }

        RueckgabeAnfrage anfrage = anfragen.get(anfrageId);
        int anzahlFehlversuche = fehlversuche.get(anfrageId);
        if (!"ANGEFRAGT".equals(anfrage.getStatus())) {
            return ergebnis(false, true, 0, anfrage,
                    "Diese Anfrage ist bereits gesperrt oder abgeschlossen.");
        }

        if (anfrage.getFundmeldung().pruefeSicherheitsmerkmal(antwort)) {
            anfrage.bestaetigen();
            return ergebnis(true, false, MAX_FEHLVERSUCHE, anfrage,
                    "Eigentumsnachweis erfolgreich. Ihre Anfrage wurde bestaetigt.");
        }

        anzahlFehlversuche++;
        fehlversuche.put(anfrageId, anzahlFehlversuche);
        if (anzahlFehlversuche >= MAX_FEHLVERSUCHE) {
            anfrage.ablehnen();
            return ergebnis(false, true, 0, anfrage,
                    "Der Vorgang wurde nach zwei Fehlversuchen gesperrt.");
        }
        return ergebnis(false, false, MAX_FEHLVERSUCHE - anzahlFehlversuche, anfrage,
                "Die Antwort ist nicht korrekt. 1 Versuch uebrig.");
    }

    private PruefErgebnis ergebnis(boolean erfolgreich, boolean gesperrt,
                                   int verbleibendeVersuche, RueckgabeAnfrage anfrage,
                                   String meldung) {
        return new PruefErgebnis(erfolgreich, gesperrt, verbleibendeVersuche,
                anfrage.getStatus(), anfrage.getFundmeldung().getStatus(), meldung);
    }
}
