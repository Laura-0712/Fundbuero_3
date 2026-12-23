# Release Plan – Fundbüro-App

Grundlage: `product-backlog.md` und `sprint-backlog.md`. Es gelten dieselben Annahmen wie in Sprint 1: ca. 10 Stunden Teamzeit pro Woche, höchstens 3 Copilot-Sitzungen pro Sprint, Richtwert 10 SP pro Sprint. Die Sprintwochen sind Annahmen (Semesterende ca. Ende Januar 2027, an den Semesterkalender anpassen). In der Weihnachtswoche rechnen wir mit nur 6 SP.

## Sprintplan

| Sprint | Woche ab | Kapazität (SP) | Items | Geplante SP | Ergebnis |
|---|---|---|---|---|---|
| 1 | 14.12.2026 | 10 | PB-01, PB-02, PB-03, PB-04 | 9 | Erfassen und Abgleich (Konsole) |
| 2 | 21.12.2026 | 6 (Weihnachten) | PB-05, PB-06 | 6 | Anmeldung, simulierte Treffer-Benachrichtigung |
| 3 | 04.01.2027 | 10 | PB-07, PB-08, PB-09 | 9 | Eigentumsnachweis, QR-Code, Fundverwaltung |
| 4 | 11.01.2027 | 10 | PB-10, PB-11 | 8 | Herausgabe mit Protokoll, Passwortsicherheit → **Release R1** |
| 5 | 18.01.2027 | 10 | PB-13, PB-14 | 8 | Terminbuchung, Vertretung/Vollmacht |
| 6 | 25.01.2027 | 10 | PB-12, PB-15 | 6 (+4 Puffer) | Ähnliche Fundsachen, Suche → **Release R2** |
| später | nach Semesterende | – | PB-16 bis PB-21 | – | Backlog |

Sprint 1 ist unverändert aus `sprint-backlog.md` übernommen. Die Story Points von Sprint 1 (9 SP) sind ein vorläufiger Richtwert. Wir überprüfen ihn nach Sprint 1 und passen Sprint 2 bis 6 an.

## Release R1: „Rucksack wiederfinden und herausgeben“

| Aspekt | Inhalt |
|---|---|
| **Bereitstellung** | Ende Sprint 4, **17.01.2027** |
| **Durchgängiges Szenario** | Lena verliert ihren Rucksack in der S-Bahn und meldet den Verlust. Tom findet ihn und meldet den Fund. Das System erkennt den Treffer (100 Punkte) und benachrichtigt Lena. Lena beantwortet die Kontrollfrage, erhält den QR-Code und holt den Rucksack zu den Öffnungszeiten im Fundbüro ab. Klaus scannt den QR-Code, prüft den Ausweis und gibt den Rucksack heraus. Die Herausgabe wird protokolliert. |
| **Nutzen für Anwender** | Lena bekommt ihren Gegenstand ohne Telefonate zurück. Klaus gibt rechtssicher heraus und hat ein Protokoll. Tom muss nur den Fund melden. |
| **Neue Items in R1** | PB-01 bis PB-11 (32 SP) |
| **Bereits nutzbar vor R1** | nach Sprint 1: Verlust und Fund erfassen, Treffer berechnen (PB-01 bis PB-04). Nach Sprint 2: Anmeldung, Benachrichtigung (PB-05, PB-06). Nach Sprint 3: Eigentumsnachweis, QR-Code, Fundverwaltung (PB-07 bis PB-09). Diese Inkremente sind einzeln nutzbar, R1 bündelt sie. |
| **Bewusst nicht enthalten** | Terminbuchung (PB-13), vorab Terminvergabe: die Abholung erfolgt zu den Öffnungszeiten. Vertretung (PB-14), Suche (PB-15), Foto (PB-19). |

## Release R2: „Termin, Vertretung und Suche“

| Aspekt | Inhalt |
|---|---|
| **Bereitstellung** | Ende Sprint 6, **31.01.2027** (grobe Planung) |
| **Nutzen für Anwender** | Lena bucht einen festen Abholtermin und muss nicht warten. Eine Vertretung kann mit Vollmacht abholen. Nutzer finden Fundsachen selbst und sehen auch ähnliche Treffer. |
| **Neue Items in R2** | PB-12, PB-13, PB-14, PB-15 (14 SP) |
| **Bereits nutzbare Funktionen aus R1** | Verlust und Fund melden, Abgleich, Benachrichtigung, Eigentumsnachweis, QR-Code, Fundverwaltung, Herausgabe (PB-01 bis PB-11). R2 baut auf PB-08 (QR-Code) und PB-10 (Herausgabe) auf. |
| **Risiko** | Wenn Sprint 1 bis 4 mehr Zeit brauchen als geplant, rutscht zuerst PB-15 (Suche) aus R2. Das Release behält seinen Kernnutzen (Termin, Vertretung). |

## Spätere Items (nach Semesterende)

PB-16 Finder informieren, PB-17 Fristen, PB-18a/b Datenschutz, PB-19 Foto, PB-20 Entwurf bei fehlendem Netz, PB-21 Qualitätsnachweise. Sie folgen der Roadmap aus Blatt 2 („Später“).

## Planung anpassen

Nach jedem Sprint tragen wir geplante und erreichte Story Points ein. Weichen sie mehr als 20 % ab, schieben wir Items zwischen den Releases. Rückmeldungen aus dem Klick-Prototyp (`prototyp-reflexion.md`) fließen in die Priorisierung ein.
