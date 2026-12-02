package src;
import java.util.List;

public class Validator {

    public record Hasil(long totalBiaya, int jumlahTransfer) {}

    // Dipanggil di baris pertama tiap algoritma
    public static void periksaKasus(Kontrak.Kasus kasus) {
        if (kasus == null || kasus.anggota() == null || kasus.biaya() == null) {
            throw new IllegalArgumentException("Data kasus kosong");
        }

        long[][] biaya = kasus.biaya();
        for (long[] baris : biaya) {
            if (baris == null || baris.length != biaya.length) {
                throw new IllegalArgumentException("Tabel biaya harus persegi");
            }
            for (long nilai : baris) {
                if (nilai < 0) {
                    throw new IllegalArgumentException("Biaya tidak boleh negatif");
                }
            }
        }

        long totalSaldo = 0;
        for (Kontrak.Anggota a : kasus.anggota()) {
            if (a == null || a.nama() == null) {
                throw new IllegalArgumentException("Ada data anggota yang kosong");
            }
            if (a.platform() < 0 || a.platform() >= biaya.length) {
                throw new IllegalArgumentException("Platform " + a.nama() + " tidak tersedia");
            }
            totalSaldo += a.saldo();
        }

        if (totalSaldo != 0) {
            throw new IllegalArgumentException("Total saldo harus 0, sekarang " + totalSaldo);
        }
    }

    // Dipanggil setelah algoritma mengeluarkan daftar transfer
    public static Hasil periksa(Kontrak.Kasus kasus, List<Kontrak.Transfer> daftar) {
        if (daftar == null) {
            throw new IllegalStateException("Daftar transfer null");
        }

        int n = kasus.anggota().size();
        long[] sisa = new long[n];
        for (int i = 0; i < n; i++) {
            sisa[i] = kasus.anggota().get(i).saldo();
        }

        boolean[] sudahKirim = new boolean[n];
        long totalBiaya = 0;

        for (Kontrak.Transfer t : daftar) {
            if (t == null) {
                throw new IllegalStateException("Ada transfer yang null");
            }
            if (t.dari() < 0 || t.dari() >= n || t.ke() < 0 || t.ke() >= n) {
                throw new IllegalStateException("Indeks anggota tidak valid: " + t);
            }
            if (t.dari() == t.ke()) {
                throw new IllegalStateException("Tidak bisa transfer ke diri sendiri: " + t);
            }
            if (t.nominal() <= 0) {
                throw new IllegalStateException("Nominal harus lebih dari 0: " + t);
            }
            // penerima tidak boleh sudah mengirim sebelumnya
            if (sudahKirim[t.ke()]) {
                throw new IllegalStateException("Urutan salah, uang masuk setelah mengirim: " + t);
            }

            sudahKirim[t.dari()] = true;
            sisa[t.dari()] += t.nominal();
            sisa[t.ke()] -= t.nominal();

            int asal = kasus.anggota().get(t.dari()).platform();
            int tujuan = kasus.anggota().get(t.ke()).platform();
            totalBiaya += kasus.biaya()[asal][tujuan];
        }

        for (int i = 0; i < n; i++) {
            if (sisa[i] != 0) {
                String nama = kasus.anggota().get(i).nama();
                throw new IllegalStateException("Saldo " + nama + " belum lunas: " + sisa[i]);
            }
        }

        return new Hasil(totalBiaya, daftar.size());
    }
}