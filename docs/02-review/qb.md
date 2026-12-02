# UML-Modell-Review: Übungsblatt 5

**Geprüfte Diagramme**

- `docs\05-verfeinerung-komponente\Verfeinertes Klassendiagramm der Fundbüro-App.png`
- `docs\05-verfeinerung-komponente\komponentendiagramm.png`

**Grundlage für die Konsistenzprüfung:** UC-02 und Anforderungen aus `docs\01-anforderungen\uebung2-anforderungen.md`, außerdem die Modellierungsentscheidungen aus `docs\02-review\uebung3-modellierung.md`.

## Befunde

| Priorität | Fundstelle | Befund |
|---|---|---|
| Hoch | Klassendiagramm, Klasse `Meldung` | Die abstrakte Klasse ist im PNG mit `<<>>` nicht eindeutig als abstrakt gekennzeichnet. Die Generalisierungspfeile von `Fundmeldung` und `Verlustmeldung` zeigen korrekt auf `Meldung`; die Abstraktheit sollte aber mit einer UML-konformen, erkennbaren Kennzeichnung dargestellt werden, etwa kursivem Klassennamen oder `{abstract}`. |
| Hoch | Klassendiagramm, `RueckgabeAnfrage`, `Fundmeldung`; Komponentendiagramm, `RueckgabeVerwaltung` | Der Anwendungsfall umfasst Terminbuchung und QR-Code, Vertretung/Vollmacht sowie die dokumentierte Herausgabe. Diese Konzepte sind im Klassendiagramm nicht als Modellbestandteile erkennbar, obwohl die Komponentenbeschreibung sie der `RueckgabeVerwaltung` zuordnet. Insbesondere F-070, F-071 und F-090/N-080 sind damit nicht durchgängig im Modell abgebildet. |
| Mittel | Klassendiagramm, `Fundmeldung` und `Verlustmeldung` | Beschreibung und Foto aus F-020/F-030 sind nicht als Attribute beider Meldungsarten erkennbar. Sie sind für den beschriebenen Ablauf und die Gegenüberstellung der Meldungen im Abgleich relevant. |
| Mittel | Klassendiagramm, Beziehung `Nutzer`–`Meldung` | `Meldung.ersteller` bildet die Nutzerbeziehung zusätzlich als Attribut ab. Außerdem ist die im Text beschriebene gerichtete Aggregation im Diagramm nicht eindeutig navigierbar markiert. Beziehung und Attribut sollten konsistent aufeinander abgestimmt werden. |
| Mittel | Komponentendiagramm, Systemgrenze `FundbueroBackend` und Ball-and-Socket-Schnittstellen | Die bereitgestellten und benötigten Schnittstellen sowie die Delegation über die Systemgrenze sind wegen der Verbindungen und Kreuzungen nicht überall eindeutig nachvollziehbar. Aus der Übungstabelle geht die beabsichtigte Zuordnung hervor, aber im Diagramm sollte die Verbindung jeweils klar erkennbar sein. |
| Hinweis | Komponentendiagramm, Stereotype `«UI»`, `«service»`, `«database»`, `«external»` | Diese Bezeichnungen sind nicht selbsterklärend als UML-Standardnotation. Falls sie benutzerdefinierte Stereotype sind, sollte ein Profil oder eine Legende ihre Bedeutung erläutern. `AbgleichService` sollte außerdem eindeutig als Komponente erkennbar sein. |

## Stimmige Aspekte

- Die Vererbung von `Fundmeldung` und `Verlustmeldung` zu `Meldung` ist in der richtigen Richtung dargestellt.
- `Fundmeldung` realisiert `EigentumsPruefbar`; die Rückgabeanfrage nutzt diese Schnittstelle. Der `PushEmailAdapter` realisiert `BenachrichtigungsDienst`, den `Treffer` und `RueckgabeAnfrage` nutzen.
- Die Rollen Finder und Verlierer werden nicht als Unterklassen von `Nutzer` modelliert. Das entspricht der dokumentierten Entscheidung, dass eine Person beide Rollen einnehmen kann.
- Die Komponenten und Schnittstellen entsprechen im Wesentlichen der beschriebenen Aufteilung in Benutzer-, Meldungs-, Abgleich-, Rückgabe- und Benachrichtigungsverwaltung.

## Offene Fragen

1. Soll das Klassendiagramm den vollständigen Ablauf einschließlich Termin, Vollmacht und Herausgabeprotokoll abdecken oder bewusst nur einen Teilausschnitt?
2. Ist die Datenbank absichtlich außerhalb der Systemgrenze eingezeichnet, und soll sie als externe oder interne Komponente gelten?
3. Sind `«UI»`, `«service»`, `«database»` und `«external»` definierte eigene Stereotype, oder sollen sie durch Standard-UML-Komponentennotation mit Legende erläutert werden?
