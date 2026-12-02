# Übungsblatt 5: Verfeinertes Klassendiagramm & Komponentendiagramm – Fundbüro-App

---

## Aufgabe 1 - Verfeinern Sie Ihr Klassendiagramm

Aufbauend auf dem Klassendiagramm aus Übungsblatt 4 (`Nutzer`, `Fundmeldung`, `RueckgabeAnfrage`) und den Domänenobjekten aus Übungsblatt 3 wird das Design schrittweise um spezielle Assoziationen, Generalisierung und Schnittstellen erweitert.

### 1. Überarbeitung der Assoziationen

| Beziehung | Art | Begründung |
|---|---|---|
| `Fundmeldung` – `RueckgabeAnfrage` | **Komposition** (`1` zu `0..*`) | Eine `RueckgabeAnfrage` ist existenziell an genau eine `Fundmeldung` gebunden. Ohne die zugehörige Fundmeldung kann eine Rückgabeanfrage fachlich nicht existieren. |
| `Nutzer` – `Meldung` | **Aggregation** (`1` zu `0..*`, gerichtet) | Ein Nutzer erstellt Meldungen, diese bleiben jedoch nach einer Kontolöschung anonymisiert im System erhalten (`N-030`, `N-080`). Die Lebensdauer der Meldung ist also nicht zwingend an den Nutzer gekoppelt. |
| `Nutzer` – `RueckgabeAnfrage` | **Gerichtete Assoziation** (`1` zu `0..*`) | Der Nutzer (in der Rolle Suchende/Verlierer) stellt Rückgabeanfragen; von einer Anfrage aus muss die suchende Person eindeutig referenziert werden können. |
| `Verlustmeldung` – `Fundmeldung` über `Treffer` | **Verknüpfung / Assoziationsklasse** | Beim automatischen Abgleich (`F-040`) entsteht ein `Treffer` mit eigener `punktzahl` (0–100) und eigenem Status, der genau eine `Verlustmeldung` mit einer `Fundmeldung` verknüpft. |

### 2. & 3. Generalisierung und Entscheidung für eine abstrakte Superklasse

- **Generalisierung (`Meldung` $\leftarrow$ `Fundmeldung`, `Verlustmeldung`):** Sowohl `Fundmeldung` (Übung 4) als auch `Verlustmeldung` (Übung 3) teilen gemeinsame Attribute (`meldungId`, `titel`, `kategorie`, `ort`, `datum`, `farbe`, `marke`, `status`, `ersteller`) und Verhalten (`archivieren()`, `setStatus()`). Diese Gemeinsamkeiten werden in die Superklasse **`Meldung`** ausgelagert.
- **Abstrakte Superklasse (`<<abstract>> Meldung`):** Wir modellieren `Meldung` bewusst als **abstrakte Klasse**, da im Fundbüro fachlich niemals eine „allgemeine Meldung“ ohne Typ existiert – jedes Objekt ist entweder eine konkrete `Fundmeldung` oder eine konkrete `Verlustmeldung`.
- **Bewusste Entscheidung gegen Vererbung bei `Nutzer`:** `Finder`, `Verlierer` und `Sachbearbeiter` werden **nicht** als Unterklassen von `Nutzer` modelliert, da dieselbe Person (z. B. Lena oder Tom) einmal Finder und ein anderes Mal Verlierer sein kann. Rollen bleiben daher Assoziationsrollen.

### 4. Schnittstellen (`<<interface>>`), Realisierung und Nutzung

1. **`<<interface>> EigentumsPruefbar`**
   - **Methode:** `+pruefeSicherheitsmerkmal(angabe: String): boolean`
   - **Realisierung:** `Fundmeldung` implementiert diese Schnittstelle (`F-060`).
   - **Nutzung:** `RueckgabeAnfrage` nutzt `EigentumsPruefbar`, um den Eigentumsnachweis zu prüfen, ohne von internen Details der Fundmeldung abzuhängen.
2. **`<<interface>> BenachrichtigungsDienst`**
   - **Methoden:** `+sendePush(nutzer: Nutzer, nachricht: String): boolean`, `+sendeEmail(email: String, betreff: String, text: String): boolean`
   - **Realisierung:** `PushEmailAdapter` (kapselt den externen Push-/E-Mail-Dienst aus `F-041` / `F-110`).
   - **Nutzung:** `Treffer` und `RueckgabeAnfrage` nutzen diese Schnittstelle, um Verlierer bei Treffern und Finder bei erfolgreicher Rückgabe zu benachrichtigen.

### Verfeinertes UML-Klassendiagramm

```mermaid
classDiagram
    class Meldung {
        <<abstract>>
        #String meldungId
        #String titel
        #String kategorie
        #String ort
        #String datum
        #String farbe
        #String marke
        #String status
        -Nutzer ersteller
        +String getMeldungId()
        +String getTitel()
        +String getKategorie()
        +String getStatus()
        +Nutzer getErsteller()
        +void setStatus(String status)
        +boolean archivieren()
    }

    class Fundmeldung {
        -String sicherheitsmerkmal
        -String lagerort
        +Fundmeldung(String meldungId, String titel, String kategorie, String ort, String datum, String sicherheitsmerkmal, Nutzer finder)
        +boolean pruefeSicherheitsmerkmal(String angabe)
        +String getLagerort()
        +void setLagerort(String lagerort)
    }

    class Verlustmeldung {
        -String zeitraum
        -String beschreibung
        +Verlustmeldung(String meldungId, String titel, String kategorie, String ort, String zeitraum, Nutzer verlierer)
        +String getZeitraum()
        +String getBeschreibung()
    }

    class Nutzer {
        -String nutzerId
        -String name
        -String email
        +Nutzer(String nutzerId, String name, String email)
        +String getNutzerId()
        +String getName()
        +String getEmail()
    }

    class RueckgabeAnfrage {
        -String anfrageId
        -String eigentumsnachweis
        -String status
        +RueckgabeAnfrage(String anfrageId, String eigentumsnachweis, Nutzer suchende, Fundmeldung fundmeldung)
        +boolean einreichen()
        +boolean bestaetigen()
        +boolean ablehnen()
        +boolean stornieren()
        +boolean rueckgabeBestaetigen()
    }

    class Treffer {
        -String trefferId
        -int punktzahl
        -String status
        +int berechnePunktzahl(boolean zeitPasst)
        +boolean istTreffer()
        +boolean bestaetigen()
        +boolean verwerfen()
    }

    class EigentumsPruefbar {
        <<interface>>
        +pruefeSicherheitsmerkmal(String angabe) boolean
    }

    class BenachrichtigungsDienst {
        <<interface>>
        +sendePush(Nutzer nutzer, String nachricht) boolean
        +sendeEmail(String email, String betreff, String text) boolean
    }

    class PushEmailAdapter {
        +sendePush(Nutzer nutzer, String nachricht) boolean
        +sendeEmail(String email, String betreff, String text) boolean
    }

    Meldung <|-- Fundmeldung
    Meldung <|-- Verlustmeldung

    Nutzer "1" o-- "0..*" Meldung : erstellt
    Nutzer "1" --> "0..*" RueckgabeAnfrage : stellt
    Fundmeldung "1" *-- "0..*" RueckgabeAnfrage : betrifft

    Verlustmeldung "1" <-- "0..*" Treffer : prueft
    Fundmeldung "1" <-- "0..*" Treffer : prueft

    Fundmeldung ..|> EigentumsPruefbar
    RueckgabeAnfrage ..> EigentumsPruefbar : nutzt

    PushEmailAdapter ..|> BenachrichtigungsDienst
    Treffer ..> BenachrichtigungsDienst : nutzt
    RueckgabeAnfrage ..> BenachrichtigungsDienst : nutzt
```

![Verfeinertes Klassendiagramm der Fundbüro-App](klassendiagramm-v2.png)

---

## Aufgabe 2 - Erstellen Sie ein Komponentendiagramm

### 1. & 3. Komponentenbildung und Zuordnung der Klassen

| Komponente | Stereotyp | Zugeordnete Klassen (aus Klassendiagramm) | Verantwortlichkeit |
|---|---|---|---|
| **Benutzerverwaltung** | `<<component>>` | `Nutzer` | Registrierung, Authentifizierung, Kontolöschung (`F-010`, `N-030`, `N-040`). |
| **Meldungsverwaltung** | `<<component>>` | `Meldung`, `Fundmeldung`, `Verlustmeldung`, `EigentumsPruefbar` | Erfassen, Suchen, Archivieren von Verlust- und Fundmeldungen sowie Lagerortverwaltung (`F-020`, `F-030`, `F-050`, `F-080`). |
| **AbgleichService** | `<<service>>` | `Treffer` | Automatischer Punkte-Abgleich zwischen Verlust- und Fundmeldungen (`F-040`, `N-060`). |
| **RueckgabeVerwaltung** | `<<component>>` | `RueckgabeAnfrage` | Eigentumsprüfung, Statusverwaltung, Abholtermine, Vollmachten und Herausgabeprotokoll (`F-060`, `F-070`, `F-071`, `F-090`, `N-080`). |
| **BenachrichtigungsAdapter** | `<<component>>` | `BenachrichtigungsDienst`, `PushEmailAdapter` | Anbindung an Push- und E-Mail-Versand inkl. E-Mail-Rückfall (`F-041`, `F-110`). |

### 2. & 4. Zusätzliche Komponenten für ein funktionsfähiges System

| Komponente | Stereotyp | Verantwortlichkeit |
|---|---|---|
| **MobileApp** | `<<UI>>` | Smartphone-Frontend für Verlierer (Lena) und Finder (Tom), inkl. Kamera- und GPS-Anbindung. |
| **VerwaltungsWebUI** | `<<UI>>` | Web-Oberfläche für Sachbearbeiter (Klaus) inkl. QR-Code-Scan und Protokollansicht (`N-050`). |
| **FundbueroDatenbank** | `<<database>>` | Persistente Speicherung aller Meldungen, Nutzer, Treffer und unveränderlichen Herausgabeprotokolle (`N-080`). |
| **ExternerPushEmailDienst** | `<<external>>` | Externer Dienstleister (z. B. Firebase Cloud Messaging / SMTP-Server) für Push- und E-Mail-Zustellung. |
| **KartenGeoDienst** | `<<external>>` | Externer Kartendienst zur Auflösung von GPS-Koordinaten in Fundorte (`F-030`). |

---

## Aufgabe 3 - Definieren Sie die Schnittstellen der Komponenten

### Übersicht der benötigten und bereitgestellten Schnittstellen

| Schnittstelle | Bereitgestellt von (Ball / Provided) | Benötigt von (Socket / Required) | Zweck |
|---|---|---|---|
| `IBenutzerAuth` | `Benutzerverwaltung` | `MobileApp`, `VerwaltungsWebUI` | Registrierung, Login und Rollenprüfung (`F-010`, `N-030`). |
| `IMeldungsAPI` | `Meldungsverwaltung` | `MobileApp`, `VerwaltungsWebUI`, `AbgleichService` | Anlegen, Abrufen und Filtern von Verlust- und Fundmeldungen. |
| `IAbgleichAPI` | `AbgleichService` | `Meldungsverwaltung` | Auslösen des Punkte-Abgleichs nach dem Speichern einer Meldung (`F-040`). |
| `IRueckgabeAPI` | `RueckgabeVerwaltung` | `MobileApp`, `VerwaltungsWebUI` | Eigentumsnachweis einreichen, Termin buchen, QR-Code prüfen & Herausgabe protokollieren. |
| `EigentumsPruefbar` | `Meldungsverwaltung` | `RueckgabeVerwaltung` | Prüfung des nicht öffentlichen Sicherheitsmerkmals (`F-060`). |
| `BenachrichtigungsDienst` | `BenachrichtigungsAdapter` | `AbgleichService`, `RueckgabeVerwaltung` | Versand von Treffer- und Rückgabebenachrichtigungen (`F-041`, `F-110`). |
| `IPersistenz` | `FundbueroDatenbank` | `Benutzerverwaltung`, `Meldungsverwaltung`, `AbgleichService`, `RueckgabeVerwaltung` | Speichern und Lesen von Fachobjekten und Protokollen. |
| `IPushProviderAPI` | `ExternerPushEmailDienst` | `BenachrichtigungsAdapter` | Technische Zustellung von Push-Nachrichten und E-Mails. |
| `IGeoCodingAPI` | `KartenGeoDienst` | `Meldungsverwaltung` | Umwandlung von GPS-Koordinaten in lesbare Ortsangaben. |

### Delegationskonnektoren

Das Gesamtsystem **`FundbueroBackend`** fasst die internen Fachkomponenten zusammen. An seiner Systemgrenze stellt es über **Delegationskonnektoren** die Schnittstellen `IBenutzerAuth`, `IMeldungsAPI` und `IRueckgabeAPI` für die beiden Frontends (`MobileApp` und `VerwaltungsWebUI`) bereit und delegiert Aufrufe an die jeweilige interne Komponente weiter.

![Komponentendiagramm mit Ball-and-Socket-Schnittstellen](komponentendiagramm.png)

*(Hinweis: Die Quelldatei mit den exakten UML-Ball-and-Socket-Symbolen liegt unter `docs/05-verfeinerung-komponenten/komponentendiagramm.puml`.)*
