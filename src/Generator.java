package src;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Generator {

    public static Kontrak.Kasus buat(int n, int p, long seed) {

        // Validasi jumlah anggota dan platform
        if (n < 4 || n > 15) {
            throw new IllegalArgumentException("Jumlah anggota harus 4 sampai 15.");
        }

        if (p < 2 || p > 4) {
            throw new IllegalArgumentException("Jumlah platform harus 2, 3, atau 4.");
        }

        // Membuat random berdasarkan seed
        Random r = new Random(seed);

        long[] saldo = new long[n];
        long jumlah;

        // Membuat saldo sampai saldo terakhir memenuhi ketentuan
        do {
            jumlah = 0;

            // Membuat saldo untuk n-1 anggota pertama
            for (int i = 0; i < n - 1; i++) {
                long x = 5000L * (1 + r.nextInt(20));

                saldo[i] = r.nextBoolean() ? x : -x;
                jumlah += saldo[i];
            }

            // Saldo anggota terakhir menyeimbangkan total saldo
            saldo[n - 1] = -jumlah;

        } while (saldo[n - 1] == 0 || Math.abs(saldo[n - 1]) > 100000);

        // Membuat daftar anggota
        List<Kontrak.Anggota> anggota = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            String nama = "A" + (i + 1);
            int platform = r.nextInt(p);

            anggota.add(new Kontrak.Anggota(nama, platform, saldo[i]));
        }

        // Mengembalikan kasus dengan tabel biaya dari Kontrak
        return new Kontrak.Kasus(anggota, Kontrak.tarif());
    }

    // Main sementara untuk menguji Generator
    public static void main(String[] args) {

        Kontrak.Kasus kasus = buat(4, 2, 42000);

        System.out.println("HASIL GENERATOR");
        System.out.println("-------------------------");

        long totalSaldo = 0;

        for (Kontrak.Anggota a : kasus.anggota()) {
            System.out.println(a.nama() + " | Platform: " + Kontrak.PLATFORM[a.platform()] + " | Saldo: " + a.saldo());

            totalSaldo += a.saldo();
        }

        System.out.println("-------------------------");
        System.out.println("Total saldo: " + totalSaldo);
    }
}