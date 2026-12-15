import java.time.Instant;
import java.util.Objects;

final class Abholcode {
    private final String wert;
    private final Instant gueltigBis;

    Abholcode(String wert, Instant gueltigBis) {
        this.wert = Objects.requireNonNull(wert);
        this.gueltigBis = Objects.requireNonNull(gueltigBis);
    }

    boolean istGueltig(String eingabe, Instant jetzt) {
        return wert.equals(eingabe) && jetzt.isBefore(gueltigBis);
    }

    boolean istAbgelaufen(Instant jetzt) {
        return !jetzt.isBefore(gueltigBis);
    }

    String getWert() {
        return wert;
    }
}
