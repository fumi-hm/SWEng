import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

public class Main {
    private static final Instant TESTZEITPUNKT = Instant.parse("2026-01-01T12:00:00Z");

    public static void main(String[] args) {
        testMatchingBleibtErhalten();
        testAbholungMitGueltigemCode();
        testAbgelaufenerCodeUndErsatzcode();
        System.out.println("Alle Tests erfolgreich.");
    }

    private static void testMatchingBleibtErhalten() {
        Fundmeldung fund = neueFundmeldung("schwarzer Lederbeutel");
        Verlustmeldung verlust = new Verlustmeldung(
                "schwarzer Geldbeutel aus Leder", "München: Neuperlach");
        fund.absenden();
        Treffer treffer = new Treffer(92, fund, verlust);
        boolean trefferErkannt = treffer.pruefen(90);
        pruefe(trefferErkannt, "Ein Treffer über dem Schwellenwert wird erkannt.");
        fund.alsGematchtMarkieren();
        pruefe("gematcht".equals(fund.getStatus()), "Die Fundmeldung wird als gematcht markiert.");

        Fundmeldung weitererFund = neueFundmeldung("blauer Rucksack");
        weitererFund.absenden();
        Treffer schwacherTreffer = new Treffer(85, weitererFund, verlust);
        boolean schwacherTrefferErkannt = schwacherTreffer.pruefen(90);
        pruefe(!schwacherTrefferErkannt, "Ein Treffer unter dem Schwellenwert wird abgelehnt.");
        pruefe("erfasst".equals(weitererFund.getStatus()), "Die Fundmeldung bleibt erfasst.");

        testAusgeben(
                "Matching ueber und unter dem Schwellenwert",
                "92 % erkannt, 85 % abgelehnt; Status gematcht/erfasst",
                "92 % erkannt=" + jaNein(trefferErkannt)
                        + ", 85 % erkannt=" + jaNein(schwacherTrefferErkannt)
                        + ", Status=" + fund.getStatus() + "/" + weitererFund.getStatus());
    }

    private static void testAbholungMitGueltigemCode() {
        Fundmeldung fund = freigegebeneFundmeldung();
        Abgabebox box = new Abgabebox("München: Neuperlach");
        SimuliertesBoxSchloss schloss = new SimuliertesBoxSchloss();
        SimulierteBenachrichtigung benachrichtigung = new SimulierteBenachrichtigung();
        AbgabeboxVerwaltung verwaltung = new AbgabeboxVerwaltung(
                box, schloss, benachrichtigung, Clock.fixed(TESTZEITPUNKT, ZoneOffset.UTC));

        String code = verwaltung.ablageBestaetigen(fund);
        pruefe("abgelegt".equals(fund.getStatus()), "Nach der Ablage ist der Status abgelegt.");
        pruefe(box.istBelegt(), "Die Abgabebox enthält den Fund.");
        pruefe(benachrichtigung.getNachrichten().get(0).contains(code),
                "Die Suchende erhält den Abholcode.");
        Fundmeldung zweiterFund = freigegebeneFundmeldung();
        erwarteIllegalState(
                () -> verwaltung.ablageBestaetigen(zweiterFund),
                "Eine belegte Box darf keinen zweiten Fund aufnehmen.");
        pruefe("freigegeben".equals(zweiterFund.getStatus()),
                "Der abgewiesene zweite Fund bleibt freigegeben.");
        boolean boxGeoeffnet = verwaltung.mitAbholcodeOeffnen(code);
        pruefe(boxGeoeffnet, "Der gültige Code öffnet die Box.");
        pruefe("abgeholt".equals(fund.getStatus()), "Nach der Öffnung ist der Fund abgeholt.");
        pruefe(!box.istBelegt(), "Die Box ist nach der Abholung wieder frei.");
        pruefe(schloss.getAnzahlOeffnungen() == 1, "Das simulierte Schloss wurde einmal geöffnet.");
        pruefe(benachrichtigung.getNachrichten().size() == 2,
                "Nach der Abholung wird zusätzlich der Finder benachrichtigt.");

        List<String> nachrichten = benachrichtigung.getNachrichten();
        testAusgeben(
                "Abholung mit gueltigem Code",
                "Status=abgeholt, Box geoeffnet=ja, Code an Suchende=ja, Finder benachrichtigt=ja",
                "Status=" + fund.getStatus()
                        + ", Box geoeffnet=" + jaNein(boxGeoeffnet)
                        + ", Code an Suchende="
                        + jaNein(nachrichten.get(0).contains(code))
                        + ", Finder benachrichtigt="
                        + jaNein(nachrichten.get(1).startsWith("Finder"))
                        + ", zweiter Fund abgewiesen="
                        + jaNein("freigegeben".equals(zweiterFund.getStatus())));
    }

    private static void testAbgelaufenerCodeUndErsatzcode() {
        Fundmeldung fund = freigegebeneFundmeldung();
        Abgabebox box = new Abgabebox("München: Neuperlach");
        SimuliertesBoxSchloss schloss = new SimuliertesBoxSchloss();
        SimulierteBenachrichtigung benachrichtigung = new SimulierteBenachrichtigung();
        AbgabeboxVerwaltung verwaltungZumAblegen = new AbgabeboxVerwaltung(
                box,
                schloss,
                benachrichtigung,
                Clock.fixed(TESTZEITPUNKT, ZoneOffset.UTC));
        String alterCode = verwaltungZumAblegen.ablageBestaetigen(fund);

        Clock zeitNachAblauf = Clock.offset(
                Clock.fixed(TESTZEITPUNKT, ZoneOffset.UTC), Duration.ofHours(24));
        AbgabeboxVerwaltung verwaltungNachAblauf = new AbgabeboxVerwaltung(
                box, schloss, benachrichtigung, zeitNachAblauf);
        boolean abgelaufenerCodeOeffnet = verwaltungNachAblauf.mitAbholcodeOeffnen(alterCode);
        pruefe(!abgelaufenerCodeOeffnet,
                "Ein abgelaufener Code öffnet die Box nicht.");
        String statusNachFehlversuch = fund.getStatus();
        pruefe("abgelegt".equals(statusNachFehlversuch), "Der Fund bleibt nach dem Fehlversuch abgelegt.");
        pruefe(schloss.getAnzahlOeffnungen() == 0, "Das Schloss bleibt beim Fehlversuch geschlossen.");

        String ersatzcode = verwaltungNachAblauf.ersatzcodeAnfordern();
        boolean alterCodeNachErsatzcodeOeffnet =
                verwaltungNachAblauf.mitAbholcodeOeffnen(alterCode);
        pruefe(!alterCodeNachErsatzcodeOeffnet,
                "Auch nach Ausstellung eines Ersatzcodes bleibt der alte Code ungültig.");
        boolean ersatzcodeOeffnet = verwaltungNachAblauf.mitAbholcodeOeffnen(ersatzcode);
        pruefe(ersatzcodeOeffnet,
                "Der Ersatzcode öffnet die Box.");
        pruefe("abgeholt".equals(fund.getStatus()), "Der Fund ist nach Öffnung abgeholt.");
        List<String> nachrichten = benachrichtigung.getNachrichten();
        pruefe(nachrichten.size() == 3,
                "Die Suchende erhält den Ersatzcode und der Finder die Abholbenachrichtigung.");

        testAusgeben(
                "Abgelaufener Code und Ersatzcode",
                "Alter Code oeffnet nicht, Status bleibt abgelegt; Ersatzcode oeffnet, Status=abgeholt; Code, Ersatzcode und Finder werden benachrichtigt",
                "Alter Code oeffnet=" + jaNein(abgelaufenerCodeOeffnet)
                        + ", Status nach Fehlversuch=" + statusNachFehlversuch
                        + ", alter Code nach Ersatzcode oeffnet=" + jaNein(alterCodeNachErsatzcodeOeffnet)
                        + ", Ersatzcode oeffnet=" + jaNein(ersatzcodeOeffnet)
                        + ", Status=" + fund.getStatus()
                        + ", Code an Suchende="
                        + jaNein(nachrichten.get(0).contains(alterCode))
                        + ", Ersatzcode an Suchende="
                        + jaNein(nachrichten.get(1).contains(ersatzcode))
                        + ", Finder benachrichtigt="
                        + jaNein(nachrichten.get(2).startsWith("Finder")));
    }

    private static Fundmeldung freigegebeneFundmeldung() {
        Fundmeldung fund = neueFundmeldung("schwarzer Lederbeutel");
        fund.absenden();
        fund.alsGematchtMarkieren();
        fund.freigeben();
        return fund;
    }

    private static Fundmeldung neueFundmeldung(String beschreibung) {
        return new Fundmeldung(beschreibung, "München: Neuperlach", "fund.jpg", "Abgabebox");
    }

    private static void pruefe(boolean bedingung, String fehlermeldung) {
        if (!bedingung) {
            throw new AssertionError(fehlermeldung);
        }
    }

    private static void testAusgeben(String name, String erwartet, String tatsaechlich) {
        System.out.println("Test: " + name);
        System.out.println("  Erwartet: " + erwartet);
        System.out.println("  Tatsaechlich: " + tatsaechlich);
    }

    private static String jaNein(boolean wert) {
        return wert ? "ja" : "nein";
    }

    private static void erwarteIllegalState(Runnable aktion, String fehlermeldung) {
        try {
            aktion.run();
        } catch (IllegalStateException erwarteterFehler) {
            return;
        }
        throw new AssertionError(fehlermeldung);
    }
}