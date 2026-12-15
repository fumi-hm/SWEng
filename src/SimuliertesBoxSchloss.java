public final class SimuliertesBoxSchloss implements BoxSchloss {
    private int anzahlOeffnungen;

    @Override
    public boolean entriegeln() {
        anzahlOeffnungen++;
        return true;
    }

    public int getAnzahlOeffnungen() {
        return anzahlOeffnungen;
    }
}
