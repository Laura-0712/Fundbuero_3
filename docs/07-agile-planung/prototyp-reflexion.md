# Reflexion zum HTML-Klick-Prototyp (R1)

## Ausgewählter Ablauf

Szenario „Lena findet ihren verlorenen Rucksack wieder“ (`docs/01-anforderungen/uebung1-grundlagen.md`), eingegrenzt auf die R1-Items aus `product-backlog.md`:

| Schritt | Person | Ansicht im Prototyp | Items | Stories und Kriterien |
|---|---|---|---|---|
| 1 | Lena | Anmelden, Verlust melden, Bestätigung mit Meldenummer | PB-05, PB-01 | US11, US1, F-020 (AK 1, 2) |
| 2 | Tom | Fund melden, Bestätigung | PB-02 | US2, F-030 |
| 3 | Lena | Benachrichtigung, Treffer mit Punkten ansehen | PB-03, PB-04, PB-06 | US3, F-040 (AK 1, 2), F-041 |
| 4 | Lena | Kontrollfrage beantworten (Sperre nach 2 Fehlversuchen) | PB-07 | US5, F-060, UC-02 E3 |
| 5 | Lena | QR-Code anzeigen | PB-08 | US6, F-070 (Teil) |
| 6 | Klaus | Lagerort und Status erfassen, QR-Code scannen, Ausweisprüfung bestätigen, Herausgabe bestätigen oder verweigern, Protokoll ansehen | PB-09, PB-10 | US7, US8, F-080, F-090 (AK 1, 3), N-080 |

Nicht gezeigt: PB-11 (Passwortsicherheit), weil die Anmeldung simuliert ist, sowie alle Items aus R2.

## Entstehung

Wir haben den Prompt aus der Aufgabe verwendet (mit Copilot im Terminal des Team-Repositorys):

```
Erstelle einen einfachen HTML-Klick-Prototypen für R1 aus @docs/07-agile-planung/release-plan.md.
Nutze nur die R1-Items aus @docs/07-agile-planung/product-backlog.md
und unsere Stories und Akzeptanzkriterien aus @docs/01-anforderungen/uebung1-grundlagen.md (US1, US2, US3, US5, US6, US7, US8, US11)
und @docs/01-anforderungen/uebung2-anforderungen.md (F-010, F-020, F-030, F-040, F-041, F-060, F-070 nur QR-Code, F-080, F-090 AK 1 und 3).
Zeige das Szenario „Lena findet ihren verlorenen Rucksack wieder“ mit klickbarer Navigation und
simulierten Interaktionen mit Beispieldaten. Ergänze keine fachlichen Regeln oder Funktionen.
Schreibe nur in prototype/. prototype/index.html muss direkt im Browser laufen. Nutze HTML, CSS und bei Bedarf
einfaches JavaScript, ohne Frameworks, npm, Build-Werkzeuge, externe Dienste, Datenbank oder Java-Backend.
Fehlen fachliche Angaben, frage kurz nach.
```

Den Prototyp hat GitHub Copilot mit diesem Prompt erzeugt (eine einzelne HTML-Datei ohne externe Abhängigkeiten). Wir haben das Ergebnis anschließend gegen unsere Akzeptanzkriterien und Blatt 3 geprüft und mit Unterstützung von Claude überarbeitet. Dabei haben wir fünf inhaltliche Punkte korrigiert (siehe Erkenntnisse) und das Layout vereinfacht: Ablaufleiste, „Weiter“-Knöpfe und einheitliche „Sie“-Anrede. Die Fachlogik (Treffer-Punkte, Kontrollfrage mit Sperre nach zwei Fehlversuchen, Herausgabe mit Ausweisprüfung) stammt aus Copilots Entwurf und unseren Anforderungen.

## Durchspielen im Browser

`prototype/index.html` per Doppelklick öffnen. Oben zeigt die Ablaufleiste die sechs Schritte, mit „Weiter“ und „Zurück“ geht man durch das Szenario. Ein Chip zeigt, wer gerade handelt (Lena, Tom oder Klaus). Der Durchlauf (Verlust, Fund, Treffer, Eigentumsnachweis, QR-Code, Herausgabe) und die Sonderfälle (Pflichtfeld fehlt, Fund ohne Foto, zwei falsche Antworten, Herausgabe verweigern) funktionieren ohne Fehlermeldung in der Browser-Konsole.

## Erkenntnisse und Verbesserungsideen

Copilot hat sich an unsere Vorgaben gehalten, aber an mehreren Stellen eigene Regeln ergänzt, die in keinem Akzeptanzkriterium stehen. Wir haben diese Punkte korrigiert. Daraus folgt für uns: Ein KI-generierter Prototyp muss immer gegen die Akzeptanzkriterien geprüft werden, weil er plausibel aussieht und trotzdem Anforderungen verletzen kann.

### A. Abweichungen im Copilot-Entwurf (korrigiert)

| Nr. | Abweichung | Korrektur |
|---|---|---|
| A1 | Das Foto war bei der Fundmeldung Pflicht. Laut Backlog (PB-19) ist es optional. | Foto ist optional, die Meldung geht auch ohne. |
| A2 | Das Herausgabeprotokoll zeigte den Namen des Sachbearbeiters. N-080 verlangt eine Bearbeiter-ID und keine Namen. | Protokoll zeigt Bearbeiter-ID und interne Nutzer-ID. |
| A3 | Die Demo-Antwort auf „Welche Marke hat Lenas Laptop?“ war „ThinkPad“. | Antwort ist „Lenovo“. |
| A4 | Status „Eingegangen“ und „Reserviert“ von Anfang an. Blatt 3 kennt „Eingelagert“ und „Reserviert“ erst nach dem Eigentumsnachweis. | Status: Eingelagert, nach dem Nachweis Reserviert, nach der Herausgabe Herausgegeben. |
| A5 | Gemischte Anrede („Deine“ und „Ihre“). | Einheitlich „Sie“. |

### B. Lücken in unseren Anforderungen (offen)

| Nr. | Erkenntnis | Konsequenz |
|---|---|---|
| B1 | **Woher kommt die Kontrollfrage?** Die Fundmeldung (F-030) hat kein Feld für das nicht öffentliche Merkmal, nach dem F-060 fragt. Im Prototyp ist die Frage fest vorgegeben. In Blatt 4 gab es dafür das Attribut `sicherheitsmerkmal`. | F-030 und das Klassendiagramm um ein nicht öffentliches Merkmal ergänzen oder festlegen, dass der Sachbearbeiter die Frage stellt. PB-07 um die Quelle der Frage ergänzen. |
| B2 | **Status „Reserviert“ ohne Termin.** Im Zustandsdiagramm (Blatt 3) führt „Eigentum nachgewiesen **und Termin gebucht**“ zu „Reserviert“. In R1 gibt es keine Terminbuchung (PB-13 kommt in R2). Der Prototyp setzt „Reserviert“ nach dem Eigentumsnachweis. | Zustandsdiagramm für R1 anpassen („Eigentum nachgewiesen und QR-Code erzeugt“), in R2 wieder um den Termin ergänzen. |
| B3 | **Groß- und Kleinschreibung der Antwort.** Es ist nicht festgelegt, ob sie zählt. Der Prototyp ignoriert sie. Das ist eine Annahme von uns, keine Anforderung. | Akzeptanzkriterium zu F-060 ergänzen. |
| B4 | **Eingang der Fundsache.** Tom meldet den Fund, gibt den Gegenstand aber erst später ab. Wann er wirklich im Fundbüro ist, ist nicht abgebildet. | Klären, ob ein Status „Abgegeben“ nötig ist (PB-09). |

**Gewählte Verbesserungsidee für die nächsten Sprints:** B1, weil ohne Quelle für die Kontrollfrage PB-07 nicht umsetzbar ist.

## Rückfluss in die Planung

- B1 und B3 ändern die Akzeptanzkriterien von PB-07, ggf. +1 SP.
- B2 betrifft das Zustandsdiagramm aus Blatt 3 und PB-13.
- Die Änderungen werden in `product-backlog.md` und `release-plan.md` nachgezogen.
