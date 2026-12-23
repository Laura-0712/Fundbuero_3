# Product Backlog – Fundbüro-App

Quellen: User Stories US1–US11 in `docs/01-anforderungen/uebung1-grundlagen.md`, Anforderungen F-/N-IDs und Akzeptanzkriterien in `docs/01-anforderungen/uebung2-anforderungen.md`, Review-Entscheidungen in `docs/02-review/uebung3-modellierung.md`.

## Vorgehen und Annahmen

- **Referenz-Item:** PB-01 „Verlustmeldung erfassen“ = **2 Story Points**. Wir kennen den Ablauf aus Übungsblatt 3 und 4 gut (Klasse mit wenigen Attributen, Pflichtfeldprüfung, Meldenummer). Alle anderen Items sind relativ dazu geschätzt (1, 2, 3, 5, 8).
- **Priorisierung:** nach Nutzen für den Kernablauf „Verlust melden, Fund melden, Treffer, Eigentum prüfen, Herausgabe“ (Roadmap aus Blatt 2) und nach Abhängigkeiten.
- **Zu große Items geteilt** (je Teil für sich nutzbar):
  - Feature „Terminvergabe“ (F-070) in **PB-08** (nur QR-Code erzeugen) und **PB-13** (freie Termine buchen),
  - F-040 in **PB-03** (Punkteberechnung), **PB-04** (Treffer ab 70 Punkten zuordnen) und **PB-12** (ähnliche Fundsachen 50 bis 69 Punkte),
  - Datenschutz N-030/N-080 in **PB-18a** (Konto löschen) und **PB-18b** (Herausgabeprotokoll anonymisieren).
- **Entscheidung zum offenen Hinweis aus Blatt 3:** Die Roadmap in Blatt 2 legt Terminvergabe in Release 2. F-090 (Herausgabe) braucht aber den QR-Code, den F-070 erzeugt. Deshalb ziehen wir nur den QR-Code (PB-08) in R1 vor. Die Terminbuchung (PB-13) bleibt R2. In R1 holt der Verlierer den Gegenstand zu den Öffnungszeiten ab.
- **Technik:** Java-Konsolenanwendung mit Standardbibliothek, Klassen nach `docs/05-verfeinerung-komponente/` (Meldung, Verlustmeldung, Fundmeldung, Treffer). Benachrichtigung wird in R1 simuliert (Ausgabe), kein echter Push-Dienst.

## Backlog (nach Rang geordnet)

| ID | Titel | Story | Anforderung | Rang | Abhängig von | SP | Release |
|---|---|---|---|---|---|---|---|
| PB-01 | Verlustmeldung erfassen und speichern (Meldenummer, Status „Offen“) | US1 | F-020 (AK 1, 2) | 1 | – | 2 | R1 |
| PB-02 | Fundmeldung erfassen und speichern | US2 | F-030 | 2 | – | 2 | R1 |
| PB-03 | Punktzahl berechnen (Kategorie Pflicht, Ort 30, Zeit 30, Farbe 20, Marke 20) | US3 | F-040 (AK 1, 2) | 3 | PB-01, PB-02 | 3 | R1 |
| PB-04 | Treffer ab 70 Punkten zuordnen und dem Verlierer anzeigen | US3 | F-040 (AK 1) | 4 | PB-03 | 2 | R1 |
| PB-05 | Registrieren und Anmelden | US11 | F-010 | 5 | – | 3 | R1 |
| PB-06 | Treffer-Benachrichtigung (Push, E-Mail-Rückfall; in R1 simuliert) | US3 | F-041, N-060 | 6 | PB-04 | 3 | R1 |
| PB-07 | Eigentum nachweisen (Kontrollfrage, Sperre nach 2 Fehlversuchen) | US5 | F-060, UC-02 E3 | 7 | PB-04 | 3 | R1 |
| PB-08 | QR-Code für den Abholvorgang erzeugen (ohne Terminbuchung) | US6 | F-070 (Teil) | 8 | PB-07 | 3 | R1 |
| PB-09 | Fundsache verwalten (Lagerort, Status) | US7 | F-080 | 9 | PB-02 | 3 | R1 |
| PB-10 | Herausgabe dokumentieren (QR-Scan, Ausweisprüfung, unveränderliches Protokoll) | US8 | F-090 (AK 1, 3), N-080 | 10 | PB-08, PB-09 | 5 | R1 |
| PB-11 | Passwortsicherheit (Hash, Sperre nach 5 Fehlversuchen) | US11 | N-040 | 11 | PB-05 | 3 | R1 |
| PB-12 | Ähnliche Fundsachen (50 bis 69 Punkte) anzeigen, Treffer nach Punkten sortieren | US3 | F-040 (AK 4) | 12 | PB-04 | 3 | R2 |
| PB-13 | Freien Abholtermin buchen | US6 | F-070 | 13 | PB-08 | 5 | R2 |
| PB-14 | Vertretung benennen, digitale Vollmacht, Herausgabe mit Vollmacht | US6, US8 | F-071, F-090 (AK 4) | 14 | PB-10, PB-13 | 3 | R2 |
| PB-15 | Fundsachen suchen und filtern | US4 | F-050 | 15 | PB-02 | 3 | R2 |
| PB-16 | Finder über erfolgreiche Rückgabe informieren | US10 | F-110 | 16 | PB-10 | 2 | später |
| PB-17 | Ablaufende Fristen anzeigen (14 Tage vorher) | US9 | F-100 | 17 | PB-09 | 3 | später |
| PB-18a | Konto löschen, Datenexport, Löschung nach 30 Tagen | US11 | N-030 (AK 3) | 18 | PB-05 | 3 | später |
| PB-18b | Herausgabeprotokoll bei Kontolöschung anonymisieren („gelöschter Nutzer“) | US8 | N-030, N-080 | 19 | PB-10, PB-18a | 2 | später |
| PB-19 | Foto optional bei Verlust- und Fundmeldung | US1, US2 | F-020 (AK 3), F-030 | 20 | PB-01, PB-02 | 3 | später |
| PB-20 | Entwurf bei fehlendem Netz speichern und später senden | US1 | F-020 (AK 4) | 21 | PB-01 | 5 (grob) | später |
| PB-21 | Qualitätsnachweise: Antwortzeit, Bedienbarkeit, Barrierefreiheit | alle | N-010, N-020, N-050 | 22 | R1 fertig | 8 (grob, vor Planung teilen) | später |

**Summen:** R1 = 32 SP (PB-01 bis PB-11), R2 = 14 SP (PB-12 bis PB-15), später = 26 SP (grob).

## Hinweise

- **Ergänzte Akzeptanzkriterien:** Für F-030, PB-03 (Randfälle) und PB-04 gab es in Blatt 2 keine oder zu wenige Kriterien. Sie stehen im Sprint Backlog (`sprint-backlog.md`) und werden dort mit „neu“ markiert.
- **Schätzung aktualisieren:** Nach Sprint 1 vergleichen wir geschätzte und tatsächliche Zeit und passen die Punkte der Folge-Items an.
- **Abgleich mit Blatt 2:** Die Roadmap hat Finder-Rückmeldung und Fristenverwaltung auf „Später“. Das bleibt so (PB-16, PB-17). Die Suche (Feature 7) liegt wie geplant in R2.
