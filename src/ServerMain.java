import java.io.IOException;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;

public class ServerMain {
    public static void main(String[] args) throws IOException, InterruptedException {
        Nutzer tom = new Nutzer("N-01", "Tom Weber", "tom.weber@beispiel.de");
        Nutzer lena = new Nutzer("N-02", "Lena Hoffmann", "lena.hoffmann@hm.edu");
        Fundmeldung rucksack = new Fundmeldung(
                "F-10",
                "Schwarzer Rucksack (Eastpak)",
                "Tasche/Rucksack",
                "Endhaltestelle S-Bahn S3",
                "2026-11-23 20:10",
                "Lenovo",
                tom
        );
        RueckgabeAnfrage anfrage = new RueckgabeAnfrage(
                "A-101",
                "Lenovo",
                lena,
                rucksack
        );
        if (!anfrage.einreichen()) {
            throw new IllegalStateException("Die Demo-Rueckgabeanfrage konnte nicht eingereicht werden.");
        }

        SWE1LocalHttpServer server = new SWE1LocalHttpServer(
                new RueckgabeVerwaltung(Collections.singletonList(anfrage)));
        server.start();
        System.out.println("Server gestartet: http://127.0.0.1:8080/");
        new CountDownLatch(1).await();
    }
}
