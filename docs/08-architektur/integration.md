# Übungsblatt 8: Integration von HTML-Prototyp und Java-Backend (Fundbüro-App)

---

## 1. Ausgewählter Ablauf aus Release R1

**Ablauf:** Eigentumsnachweis per Kontrollfrage (`PB-07`, Schritt 4 im R1-Szenario *„Lena findet ihren verlorenen Rucksack wieder“*)

**Was passiert im Browser und im Backend?**
1. Lena öffnet im Browser (`prototype/index.html`) Schritt 4 (*Eigentumsnachweis*) zu ihrer Rückgabeanfrage (`A-101`) für den gefundenen Rucksack (`F-10`).
2. Sie gibt ihre Antwort auf die Kontrollfrage ein (z. B. `Lenovo`) und klickt auf **„Antwort prüfen“**.
3. Der Browser sendet die Eingabe per HTTP-Anfrage an den lokalen Java-Server (`ServerMain`).
4. Der Java-Server ruft über das fachliche Interface `IRueckgabeAPI` die Methode zur Eigentumsprüfung auf.
5. Die Fachlogik prüft die Antwort (Groß-/Kleinschreibung wird ignoriert), zählt Fehlversuche und setzt den Status von `RueckgabeAnfrage` und `Fundmeldung`:
   - **Korrekte Antwort:** Anfrage wird `BESTAETIGT`, Fundmeldung wird `ABHOLBEREIT`.
   - **1. falsche Antwort:** Meldung über verbleibenden Versuch (`1 Versuch übrig`), Status bleibt `ANGEFRAGT`.
   - **2. falsche Antwort:** Zugriff wird gesperrt, Anfrage wird `ABGELEHNT`, Fundmeldung wieder `GEMELDET`.
6. Der Server schickt das Ergebnis als JSON zurück und der Browser zeigt Status, Rückmeldung und ggf. die Sperre direkt in der Oberfläche an.

### Zugehörige Backlog-Items, Stories & Akzeptanzkriterien

| Referenz | Inhalt |
|---|---|
| **Backlog-Item** | `PB-07`: Eigentum nachweisen (Kontrollfrage, Sperre nach 2 Fehlversuchen) |
| **User Story** | `US5`: *Als Verlierer muss ich mein Eigentum über Kontrollfragen oder Merkmale nachweisen, damit Gegenstände nicht an Unbefugte herausgegeben werden.* |
| **Anforderungen** | `F-060` (Eigentum nachweisen), `UC-02` Schritt 10–11 & Ausnahme `E3` (Sperre nach 2 Fehlversuchen), `prototyp-reflexion.md` (B3: Groß-/Kleinschreibung ignorieren) |
| **Akzeptanzkriterien** | 1. Bei korrekter Antwort (unabhängig von Groß-/Kleinschreibung) wird der Nachweis bestätigt (`BESTAETIGT` / `ABHOLBEREIT`).<br>2. Bei 1. falscher Antwort bleibt noch 1 Versuch offen.<br>3. Nach 2 Fehlversuchen wird der Vorgang gesperrt und abgelehnt (`ABGELEHNT`).<br>4. Eine leere Eingabe wird als Fehler abgewiesen und zählt nicht als gültiger Nachweis. |

---

## 2. Beteiligte Komponenten & Architekturprinzip

Die zugehörige Skizze liegt unter `docs/08-architektur/architekturskizze.png`.

| Komponente | Schicht / Prozess | Zuständigkeit | Zugeordnete Dateien / Klassen |
|---|---|---|---|
| **Browser-Oberfläche (`MobileApp` / Prototyp)** | Browser (Client) | Darstellung des Formulars, Entgegennahme der Antwort, Senden der HTTP-Anfrage, Anzeige der Serverantwort. | `prototype/index.html` |
| **HTTP-Schnittstelle (`ServerMain`)** | Java-Prozess (Server) | Nimmt HTTP-Anfragen auf `127.0.0.1:8080` entgegen, liest JSON, ruft `IRueckgabeAPI` auf und sendet JSON-Antworten zurück. | `src/SWE1LocalHttpServer.java`, `src/ServerMain.java` |
| **RueckgabeVerwaltung** | Java-Prozess (Fachlogik) | Implementiert `IRueckgabeAPI`; steuert den Ablauf der Eigentumsprüfung, zählt Fehlversuche (Sperre nach 2 Fehlversuchen) und aktualisiert den Anfragestatus. | `src/IRueckgabeAPI.java`, `src/RueckgabeVerwaltung.java`, `src/RueckgabeAnfrage.java`, `src/PruefErgebnis.java` |
| **Meldungsverwaltung / Domänenmodell** | Java-Prozess (Fachlogik) | Hält Nutzer- und Funddaten im Speicher und prüft das nicht öffentliche Sicherheitsmerkmal (`pruefeSicherheitsmerkmal`). | `src/Fundmeldung.java`, `src/Nutzer.java` |

### Begründung der Aufteilung (Architekturprinzip)

Wir trennen **Oberfläche**, **HTTP-Kommunikation** und **Fachlogik** nach dem Prinzip **Separation of Concerns (Trennung der Zuständigkeiten)** in Verbindung mit **loser Kopplung über Schnittstellen**:
- Die Browser-Oberfläche kennt keine internen Java-Klassen und enthält keine Sicherheits- oder Sperrregeln – Änderungen am Design betreffen nur `prototype/index.html`.
- `ServerMain` spricht `RueckgabeVerwaltung` ausschließlich über das Interface `IRueckgabeAPI` an. Fachliche Regeln (z. B. Anzahl erlaubter Fehlversuche oder Statusübergänge) lassen sich so in Java ändern und über `Main.java` testen, ohne den HTTP-Server oder das HTML umschreiben zu müssen.

---

## 3. Schnittstellenvertrag

### 3.1 HTTP-API (Browser $\leftrightarrow$ Java-Server)

- **Methode & Pfad:** `POST /api/eigentumsnachweis`
- **Content-Type:** `application/json`

**Anfrage (Request-Body vom Browser):**
```json
{
  "anfrageId": "A-101",
  "antwort": "Lenovo"
}
```

**Antwort bei fachlichem Prüfergebnis (HTTP `200 OK`):**
```json
{
  "erfolgreich": true,
  "gesperrt": false,
  "verbleibendeVersuche": 2,
  "anfrageStatus": "BESTAETIGT",
  "fundStatus": "ABHOLBEREIT",
  "meldung": "Eigentumsnachweis erfolgreich. Ihre Anfrage wurde bestaetigt."
}
```
*(Bei 1. Fehlversuch: `"erfolgreich": false, "gesperrt": false, "verbleibendeVersuche": 1, "anfrageStatus": "ANGEFRAGT"`. Bei 2. Fehlversuch: `"erfolgreich": false, "gesperrt": true, "verbleibendeVersuche": 0, "anfrageStatus": "ABGELEHNT"`.)*

**Antwort bei ungültiger Anfrage (HTTP `400 Bad Request` oder `404 Not Found`):**
```json
{
  "fehler": "Bitte geben Sie eine Antwort auf die Kontrollfrage ein."
}
```

### 3.2 Fachliches Java-Interface (`IRueckgabeAPI`)

- **Interface:** `public interface IRueckgabeAPI`
- **Methode:**
  ```java
  PruefErgebnis pruefeEigentumsnachweis(String anfrageId, String antwort);
  ```
- **Eingabewerte:**
  - `anfrageId` (`String`): ID der zu prüfenden Rückgabeanfrage (z. B. `"A-101"`).
  - `antwort` (`String`): Eingabe der verlierenden Person auf die Kontrollfrage.
- **Rückgabewert:** `PruefErgebnis` (einfaches Ergebnisobjekt mit `erfolgreich`, `gesperrt`, `verbleibendeVersuche`, `anfrageStatus`, `fundStatus`, `meldung`).
- **Fehlerbehandlung:**
  - Ist `antwort` `null`/leer oder die `anfrageId` unbekannt, wirft die Methode eine `IllegalArgumentException` mit sprechender Fehlermeldung. Der HTTP-Server fängt diese ab und antwortet mit HTTP `400` bzw. `404` und dem JSON-Feld `"fehler"`.
  - Ist eine Anfrage bereits gesperrt oder abgeschlossen, wird dies ohne Ausnahme über `PruefErgebnis` (`erfolgreich = false`, `gesperrt = true`) gemeldet.

---

## 4. Start der Anwendung & Abgrenzung (nach Aufgabe 3 ausfüllen)

### Anwendung starten
1. Projekt in IntelliJ öffnen (Arbeitsverzeichnis = oberster Ordner des Team-Repositorys).
2. `src/ServerMain.java` ausführen (startet den lokalen Server auf `http://127.0.0.1:8080/`).
3. Im Browser `http://127.0.0.1:8080/` öffnen, zu Schritt 4 (*Eigentumsnachweis*) navigieren und die Kontrollfrage testen.
4. Zum Beenden den Server in IntelliJ über den roten Stop-Button anhalten.

### Bereits über Java-Backend integriert vs. weiterhin im Prototyp simuliert
- **Über Java-Backend integriert:** Eigentumsprüfung (`PB-07`), Zählen der Fehlversuche, Sperre nach 2 Fehlversuchen, Statusänderung von `RueckgabeAnfrage` und `Fundmeldung` (Daten im Arbeitsspeicher).
- **Weiterhin nur im Browser simuliert:** Anmeldung (`PB-05`), Verlust- und Fundmeldung anlegen (`PB-01`, `PB-02`), Punkte-Abgleich (`PB-03`, `PB-04`), Treffer-Benachrichtigung (`PB-06`), QR-Code-Erzeugung (`PB-08`) sowie Lagerverwaltung und Herausgabeprotokoll (`PB-09`, `PB-10`).

---

## 5. Abschluss – Zwei begründete Erkenntnisse

1. **Klare Trennung zwischen Oberfläche und Fachlogik (`IRueckgabeAPI`):** Im Test im Browser war direkt sichtbar, dass die Sperre nach zwei falschen Eingaben nicht mehr im HTML/JavaScript simuliert wird, sondern über `POST /api/eigentumsnachweis` an `ServerMain` geht und dort über das Interface `IRueckgabeAPI` von `RueckgabeVerwaltung` geprüft wird. Wenn wir später z. B. die Anzahl erlaubter Fehlversuche ändern wollen, passen wir nur die Java-Fachlogik an; wenn wir Text oder Layout ändern wollen, nur `prototype/index.html`.
2. **Zustand im Java-Prozess (In-Memory) vs. Browser:** Da `ServerMain`, `RueckgabeVerwaltung` und `Fundmeldung` im selben Java-Prozess laufen und die Daten nur im Arbeitsspeicher halten, bleibt die Sperre nach zwei Fehlversuchen auch beim Neuladen der Browserseite bestehen – erst ein Neustart von `ServerMain` setzt die Versuche wieder zurück. Für einen produktiven Betrieb bräuchte es daher im nächsten Schritt eine echte Persistenz (Datenbank) sowie die Anbindung der noch offenen R1-Schritte (v. a. `PB-01` bis `PB-04` für Meldungen/Abgleich und `PB-08` bis `PB-10` für QR-Code und Herausgabe).

### Stand der vereinbarten Funktionen
- **Bereits umgesetzt und über den Browser nutzbar:** Kontrollfrage prüfen (`F-060` / `PB-07`), Fehlversuche zählen, Sperre nach 2 Fehlversuchen (`UC-02 E3`), Statusübergänge von `RueckgabeAnfrage` (`ANGEFRAGT` $\rightarrow$ `BESTAETIGT` bzw. `ABGELEHNT`) und `Fundmeldung` (`ABHOLBEREIT` bzw. `GEMELDET`) sowie Fehlermeldung bei leerer Eingabe.
- **Noch offen (bisher nur simuliert oder noch nicht angebunden):** Anmeldung/Passwortsicherheit (`PB-05`, `PB-11`), Erfassen von Verlust- und Fundmeldungen über die API (`PB-01`, `PB-02`), Punkte-Abgleich & Benachrichtigung (`PB-03`, `PB-04`, `PB-06`), QR-Code-Erzeugung (`PB-08`) sowie Fundverwaltung und Herausgabeprotokoll (`PB-09`, `PB-10`).