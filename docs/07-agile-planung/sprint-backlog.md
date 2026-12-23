# Sprint Backlog – Sprint 1

## Sprint-Ziel

> Lena kann einen Verlust und Tom einen Fund erfassen. Das System berechnet für das Szenario „schwarzer Rucksack, S3“ **100 Punkte** und ordnet einen **Treffer** zu (Kategorie Pflicht, ab 70 Punkten). Bei abweichender Kategorie entsteht kein Treffer.

Zeitraum: Woche ab Montag, 14.12.2026 (Annahme, an Semesterkalender anpassen).

## Annahmen

| Nr. | Annahme |
|---|---|
| 1 | Wir sind zu zweit (Person A, Person B). Wir rechnen mit **ca. 10 Stunden Teamzeit pro Woche** für das Projekt. Daraus ergibt sich ein vorläufiger Richtwert von **10 Story Points pro Sprint**. Wir planen 9 SP, 1 SP bleibt als Puffer. Nach Sprint 1 prüfen wir den Richtwert. |
| 2 | **KI-Budget:** höchstens **3 Copilot-Sitzungen pro Sprint** (eine für Klassen aus dem Diagramm, eine für den Programmablauf, eine als Reserve). Tests und Reviews schreiben bzw. prüfen wir selbst. |
| 3 | Anmeldung ist in Sprint 1 nicht umgesetzt. Es gibt nur den `Nutzer` mit Namen aus Blatt 4/5 (siehe PB-05 in Sprint 2). Das weicht von „Nach Anmeldung“ in F-020/F-030 ab und wird im Release-Plan nachgeholt. |
| 4 | Der Standort bei der Fundmeldung (GPS, F-030) wird in Sprint 1 als Text eingegeben, nicht automatisch erfasst. |
| 5 | Sprint 1 baut auf dem Java-Code aus Übungsblatt 6 auf. Die Klassen entstehen nach dem Klassendiagramm aus Blatt 5 (`Meldung` abstrakt, `Verlustmeldung`, `Fundmeldung`, `Treffer`). Eine Klasse für die Ablaufsteuerung (z. B. `Meldungsverwaltung`) ist neu. Das Klassendiagramm wird dazu aktualisiert (siehe Definition of Done). |

## Ausgewählte Items

| ID | Titel | SP | Verantwortlich |
|---|---|---|---|
| PB-01 | Verlustmeldung erfassen und speichern | 2 | Person A |
| PB-02 | Fundmeldung erfassen und speichern | 2 | Person B |
| PB-03 | Punktzahl berechnen | 3 | Person A |
| PB-04 | Treffer ab 70 Punkten zuordnen und anzeigen | 2 | Person B |
| | **Summe** | **9** | |

## Akzeptanzkriterien für Sprint 1

„neu“ = von uns ergänzt, weil in Blatt 2 nicht vorhanden.

**PB-01 (F-020)**
1. Die Meldung „Rucksack, schwarz, S-Bahn S3, 17:30 bis 18:15 Uhr“ wird gespeichert, erhält eine Meldenummer und hat den Status „Offen“.
2. Fehlt ein Pflichtfeld (Kategorie, Beschreibung oder Ort), wird nicht gespeichert und das fehlende Feld wird genannt.

**PB-02 (F-030, neu)**
1. Ein Fund mit Kategorie, Beschreibung, Standort und Uhrzeit (z. B. „schwarzer Rucksack, Endhaltestelle S-Bahn, 20:10“) wird gespeichert und mit einer Fundnummer bestätigt.
2. Fehlt Kategorie, Beschreibung oder Standort, wird nicht gespeichert und das fehlende Feld wird genannt.

**PB-03 (F-040, AK 1 und 2 aus Blatt 2, Randfälle neu)**
1. Szenario Lena/Tom (gleiche Kategorie, Ort, Zeit, Farbe und Marke): **100 Punkte**.
2. Andere Kategorie (Fund „Schlüssel“, Verlust „Rucksack“): **0 Punkte**, unabhängig von den übrigen Angaben.
3. (neu) Fund 2 Tage nach dem Zeitfenster, sonst alles gleich: **70 Punkte** (Zeitregel: Fund bis 24 Stunden nach Ende des Zeitfensters zählt, sonst keine Zeitpunkte).
4. (neu) Gleiche Kategorie, nur Ort und Zeit passen: **60 Punkte**.

**PB-04 (F-040, AK 1, ergänzt neu)**
1. Bei mindestens 70 Punkten wird ein Treffer erzeugt, der genau einer Verlustmeldung und genau einer Fundmeldung zugeordnet ist. Die Verlustmeldung hat danach den Status „Treffer zugeordnet“.
2. Bei 60 Punkten entsteht kein Treffer und der Status bleibt „Offen“.
3. Der Verlierer sieht den Treffer mit Fundbeschreibung und Punktzahl (Ausgabe in der Konsole).

## Aufgabenplan (Implementierung, Integration, Tests)

| Tag | Schritt | Wer | Item |
|---|---|---|---|
| Mo | Sprint-Planung, vorhandenen Code aus Blatt 6 prüfen (`Meldung`, `Verlustmeldung`, `Fundmeldung`, `Treffer` laut `klassendiagramm-v2.png`), fehlende Teile ergänzen (bei Bedarf 1. KI-Sitzung) und mit dem Diagramm vergleichen | A + B | alle |
| Di | **Implementierung:** Pflichtfeldprüfung, Meldenummer (V-1001, …), Status „Offen“ | A | PB-01 |
| Di | **Implementierung:** Fundmeldung mit Fundnummer (F-2001, …) und Pflichtfeldprüfung | B | PB-02 |
| Mi | **Implementierung:** `Treffer.berechnePunktzahl()` mit Kategorie-Regel, Zeitregel (24 Stunden), Punkten | A | PB-03 |
| Mi | **Implementierung:** Schwelle 70, Treffer erzeugen, Status der Verlustmeldung setzen, Ausgabe | B | PB-04 |
| Do | **Integration:** Klasse `Meldungsverwaltung` verbindet Speichern und Abgleich (2. KI-Sitzung nur bei Bedarf), `Main` spielt das Szenario Lena/Tom durch | A + B | alle |
| Do | **Tests:** Klasse `Tests.java` mit einfachen Prüfungen (`java -ea Tests`) für alle Akzeptanzkriterien oben | A + B | alle |
| Fr | Branch `sprint1`, Pull Request, gegenseitiges Code-Review, Merge nach `main`, Klassendiagramm aktualisieren (falls Abweichungen), Sprint-Review und Retrospektive, Ist-SP und Zeit notieren | A + B | alle |

## Definition of Done (für alle Inkremente)

Ein Item gilt nur als fertig, wenn alle Punkte erfüllt sind:

1. **Lauffähig integriert:** Das Programm übersetzt (`javac src/*.java`) und läuft (`java -cp src Main`) im `main`-Branch ohne Fehler, zusammen mit allen bisherigen Items.
2. **Akzeptanzkriterien nachweislich erfüllt:** Zu jedem Kriterium gibt es einen Testfall (`java -ea Tests`) oder eine dokumentierte Ausgabe, die das Ergebnis zeigt.
3. **Im Team-Repository gesichert:** Änderung über Branch und Pull Request, von der anderen Person geprüft und nach `main` gemerged.
4. **Verstanden:** Beide Teammitglieder können den Code ohne KI erklären (auch bei Code, den Copilot erzeugt hat).
5. **Modell passt zum Code:** Weicht der Code vom Klassendiagramm ab, wird das Diagramm im selben Pull Request angepasst.
6. **Nur Standardbibliothek:** Kein Framework, keine externen Bibliotheken.
7. **Dokumentiert:** Backlog-Eintrag ist aktualisiert (Status, Ist-Aufwand).

## Sprint-Review und Retrospektive (nach dem Sprint ausfüllen)

| Frage | Antwort |
|---|---|
| Geplante / erreichte Story Points | _…_ |
| Tatsächliche Stunden | _…_ |
| Neuer Richtwert für Sprint 2 | _…_ |
| Was lief gut / was ändern wir? | _…_ |
