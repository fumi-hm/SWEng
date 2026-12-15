public interface Benachrichtigung {
    void suchendeMitAbholcodeBenachrichtigen(String abholcode);

    void finderUeberAbholungInformieren(Fundmeldung fundmeldung);
}
