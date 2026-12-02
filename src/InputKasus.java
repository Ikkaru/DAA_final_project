package src;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

public class InputKasus {

    // baca semua data anggota dari terminal
    public static Kontrak.Kasus baca(Scanner sc) {
        // diulang terus sampai total keluar dan total bagian sama
        while (true) {
            int jumlah = bacaJumlah(sc);
            List<Kontrak.Anggota> anggota = new ArrayList<>();
            Set<String> namaTerpakai = new HashSet<>();
            long totalKeluar = 0;
            long totalBagian = 0;

            for (int i = 1; i <= jumlah; i++) {
                System.out.println("\nAnggota " + i);
                String nama = bacaNama(sc, namaTerpakai);
                int platform = bacaPlatform(sc);
                long keluar = bacaAngka(sc, "Sudah keluar (Rp)  : ");
                long bagian = bacaAngka(sc, "Bagiannya (Rp)     : ");

                // saldo minus harus bayar, saldo plus harus terima uang
                anggota.add(new Kontrak.Anggota(nama, platform, keluar - bagian));
                totalKeluar += keluar;
                totalBagian += bagian;
            }

            if (totalKeluar == totalBagian) {
                return new Kontrak.Kasus(anggota, Kontrak.tarif());
            }

            System.out.println("\nTotal keluar (" + totalKeluar + ") tidak sama dengan total bagian ("
                    + totalBagian + "). Ulangi dari awal.\n");
        }
    }

    private static int bacaJumlah(Scanner sc) {
        while (true) {
            long jumlah = bacaAngka(sc, "Jumlah anggota     : ");
            if (jumlah >= 2 && jumlah <= 100) {
                return (int) jumlah;
            }
            System.out.println("Jumlah anggota harus 2 sampai 100.");
        }
    }

    private static String bacaNama(Scanner sc, Set<String> namaTerpakai) {
        while (true) {
            System.out.print("Nama               : ");
            // buang spasi berlebih
            String nama = sc.nextLine().trim().replaceAll("\\s+", " ");

            if (nama.isEmpty()) {
                System.out.println("Nama tidak boleh kosong.");
            } else if (!namaTerpakai.add(nama.toLowerCase(Locale.ROOT))) {
                // "Andi" dan "andi" dianggap sama
                System.out.println("Nama sudah dipakai.");
            } else {
                return nama;
            }
        }
    }

    private static int bacaPlatform(Scanner sc) {
        while (true) {
            System.out.print("Platform (1.BCA 2.Mandiri 3.BRI 4.GoPay): ");
            int platform = cariPlatform(sc.nextLine());
            if (platform != -1) {
                return platform;
            }
            System.out.println("Platform tidak dikenal.");
        }
    }

    // ubah ketikan user jadi nomor platform, -1 kalau tidak dikenal
    private static int cariPlatform(String input) {
        // "Go Pay" atau "GO-PAY" jadi "gopay"
        String kunci = input.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");

        return switch (kunci) {
            case "1", "bca" -> 0;
            case "2", "mandiri", "livin" -> 1;
            case "3", "bri", "brimo" -> 2;
            case "4", "gopay" -> 3;
            default -> -1;
        };
    }

    // hanya menerima angka bulat yang tidak negatif
    private static long bacaAngka(Scanner sc, String pesan) {
        while (true) {
            System.out.print(pesan);
            try {
                long angka = Long.parseLong(sc.nextLine().trim());
                if (angka >= 0) {
                    return angka;
                }
            } catch (NumberFormatException e) {
                // bukan angka, lanjut ke pesan di bawah
            }
            System.out.println("Ketik angka saja tanpa titik, contoh: 20000");
        }
    }
}
