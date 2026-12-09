# UML-Modell-Review

Geprüfte Diagramme:
- `docs/05-komponentenmodell/klassendiagramm.png`
- `docs/05-komponentenmodell/komponentendiagramm.png`

Ausgangscommit: `ab558fd2040574b5d25a56f1dccfa3b44ba5379e`

Der Blob beider Diagramme im Ausgangscommit stimmt mit `HEAD` und den Arbeitsdateien überein; vorgemerkte Änderungen an den Diagrammen wurden nicht festgestellt. Die Prüfung belegt den Dateistand, nicht die Eigenständigkeit. Es wurden keine fachlichen Quellen herangezogen.

| ID | Modellstelle | Befund und Kategorie | Reviewfrage | Antwort des Teams | Entscheidung und Begründung | Änderung |
|---|---|---|---|---|---|---|
| 1 | Klassendiagramm: `Abgabebox`–`Fundmeldung` („lag in“) | **offene Entscheidung** – Aggregation und die sichtbaren Multiplizitäten `0..1` sind erkennbar; ihre fachliche Bedeutung ist aus dem Diagramm allein nicht eindeutig. | Was bedeutet die Beziehung „lag in“ für euch, und was bedeuten die Multiplizitäten an beiden Enden? | offen | offen | offen |
| 2 | Klassendiagramm: Assoziation `Fundmeldung`–`Verlustmeldung` mit Assoziationsklasse `Treffer` | **offene Entscheidung** – `Treffer` ist als Assoziationsklasse mit Attributen und Operationen dargestellt; die fachliche Bedeutung eines einzelnen Treffers ist nicht aus der Notation ableitbar. | Was repräsentiert ein `Treffer` zwischen einer Fund- und einer Verlustmeldung, und wofür stehen `übereinstimmung` und `erkanntAm`? | offen | offen | offen |
| 3 | Beide Diagramme: Komponentenverantwortlichkeiten und Klassenmodell | **offene Entscheidung** – Komponenten wie `Benachrichtigung`, `Benutzerverwaltung` und `Nachrichten (In-App-Chat)` haben keine direkt gleichnamigen Klassen im Klassendiagramm; daraus allein folgt kein Modellierungsfehler. | Wie ordnet ihr diese Komponentenverantwortlichkeiten dem Klassendiagramm zu, beziehungsweise welche davon liegen außerhalb seines gewählten Ausschnitts? | offen | offen | offen |
