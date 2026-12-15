import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

public final class AbgabeboxVerwaltung {
    private static final Duration CODE_GUELTIGKEIT = Duration.ofHours(24);
    private static final SecureRandom ZUFALL = new SecureRandom();

    private final Abgabebox abgabebox;
    private final BoxSchloss boxSchloss;
    private final Benachrichtigung benachrichtigung;
    private final Clock clock;

    public AbgabeboxVerwaltung(
            Abgabebox abgabebox,
            BoxSchloss boxSchloss,
            Benachrichtigung benachrichtigung,
            Clock clock) {
        this.abgabebox = Objects.requireNonNull(abgabebox);
        this.boxSchloss = Objects.requireNonNull(boxSchloss);
        this.benachrichtigung = Objects.requireNonNull(benachrichtigung);
        this.clock = Objects.requireNonNull(clock);
    }

    public String ablageBestaetigen(Fundmeldung fundmeldung) {
        Instant jetzt = clock.instant();
        String code = neuenCodeErzeugen(null);
        abgabebox.fundAblegen(
                fundmeldung,
                new Abholcode(code, jetzt.plus(CODE_GUELTIGKEIT)),
                jetzt);
        benachrichtigung.suchendeMitAbholcodeBenachrichtigen(code);
        return code;
    }

    public boolean mitAbholcodeOeffnen(String code) {
        Instant jetzt = clock.instant();
        if (!abgabebox.codeIstGueltig(code, jetzt) || !boxSchloss.entriegeln()) {
            return false;
        }

        Fundmeldung abgeholteFundmeldung = abgabebox.fundNachOeffnungEntnehmen(jetzt);
        benachrichtigung.finderUeberAbholungInformieren(abgeholteFundmeldung);
        return true;
    }

    public String ersatzcodeAnfordern() {
        Instant jetzt = clock.instant();
        if (!abgabebox.codeIstAbgelaufen(jetzt)) {
            throw new IllegalStateException("Ein Ersatzcode kann erst nach Ablauf angefordert werden.");
        }

        String code = neuenCodeErzeugen(abgabebox.getAktuellerCodeWert());
        abgabebox.codeErsetzen(new Abholcode(code, jetzt.plus(CODE_GUELTIGKEIT)));
        benachrichtigung.suchendeMitAbholcodeBenachrichtigen(code);
        return code;
    }

    private String neuenCodeErzeugen(String bisherigerCode) {
        String code;
        do {
            code = String.format(Locale.ROOT, "%06d", ZUFALL.nextInt(1_000_000));
        } while (code.equals(bisherigerCode));
        return code;
    }
}
