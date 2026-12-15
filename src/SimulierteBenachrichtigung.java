import java.util.ArrayList;
import java.util.List;

public final class SimulierteBenachrichtigung implements Benachrichtigung {
    private final List<String> nachrichten = new ArrayList<>();

    @Override
    public void suchendeMitAbholcodeBenachrichtigen(String abholcode) {
        nachrichten.add("Abholcode an Suchende: " + abholcode);
    }

    @Override
    public void finderUeberAbholungInformieren(Fundmeldung fundmeldung) {
        nachrichten.add("Finder über Abholung informiert: " + fundmeldung.getBeschreibung());
    }

    public List<String> getNachrichten() {
        return List.copyOf(nachrichten);
    }
}
