import java.time.Instant;
import java.util.Objects;

public final class Abgabebox {
    private final String standort;
    private Fundmeldung fundmeldung;
    private Abholcode abholcode;
    private Instant abgelegtAm;
    private Instant geoeffnetAm;

    public Abgabebox(String standort) {
        if (standort == null || standort.isBlank()) {
            throw new IllegalArgumentException("Der Standort der Abgabebox darf nicht leer sein.");
        }
        this.standort = standort;
    }

    void fundAblegen(Fundmeldung fundmeldung, Abholcode abholcode, Instant zeitpunkt) {
        Objects.requireNonNull(fundmeldung);
        Objects.requireNonNull(abholcode);
        Objects.requireNonNull(zeitpunkt);
        if (this.fundmeldung != null) {
            throw new IllegalStateException("In der Abgabebox liegt bereits ein Fund.");
        }
        if (!"freigegeben".equals(fundmeldung.getStatus())) {
            throw new IllegalStateException("Der Fund muss vor der Ablage freigegeben sein.");
        }

        fundmeldung.alsAbgelegtMarkieren();
        this.fundmeldung = fundmeldung;
        this.abholcode = abholcode;
        this.abgelegtAm = zeitpunkt;
        this.geoeffnetAm = null;
    }

    boolean codeIstGueltig(String eingabe, Instant jetzt) {
        return fundmeldung != null && abholcode != null && abholcode.istGueltig(eingabe, jetzt);
    }

    boolean codeIstAbgelaufen(Instant jetzt) {
        return fundmeldung != null && abholcode != null && abholcode.istAbgelaufen(jetzt);
    }

    String getAktuellerCodeWert() {
        return abholcode == null ? null : abholcode.getWert();
    }

    void codeErsetzen(Abholcode neuerCode) {
        if (fundmeldung == null) {
            throw new IllegalStateException("Die Abgabebox enthält keinen Fund.");
        }
        abholcode = Objects.requireNonNull(neuerCode);
    }

    Fundmeldung fundNachOeffnungEntnehmen(Instant zeitpunkt) {
        if (fundmeldung == null) {
            throw new IllegalStateException("Die Abgabebox enthält keinen Fund.");
        }

        Fundmeldung abgeholteFundmeldung = fundmeldung;
        abgeholteFundmeldung.alsAbgeholtMarkieren();
        geoeffnetAm = Objects.requireNonNull(zeitpunkt);
        fundmeldung = null;
        abholcode = null;
        return abgeholteFundmeldung;
    }

    public boolean istBelegt() {
        return fundmeldung != null;
    }

    public String getStandort() {
        return standort;
    }

    public Instant getAbgelegtAm() {
        return abgelegtAm;
    }

    public Instant getGeoeffnetAm() {
        return geoeffnetAm;
    }
}
