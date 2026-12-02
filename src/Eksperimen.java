package src;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Eksperimen {

    // Menyimpan hasil pengujian satu algoritma
    private record Pengukuran(String algoritma, long biaya, int jumlahTransfer, long waktuNs) {}

    public static void main(String[] args) {

        // Membuat objek algoritma
        Kontrak.Solver greedyBiasa = new GreedyBiasa();
        Kontrak.Solver greedySadarBiaya = new GreedySadarBiaya();
        Kontrak.Solver dp = new SolveDP();
        Kontrak.Solver bruteForce = new BruteForce();

        // Nama file CSV hasil eksperimen
        Path fileCSV = Path.of("hasil_eksperimen.csv");

        int totalKasus = 0;
        int jumlahKasusBermasalah = 0;

        try (BufferedWriter writer = Files.newBufferedWriter(fileCSV)) {

            // Menulis judul kolom CSV
            writer.write("n,p,seed,algoritma,biaya,jumlah_transfer,waktu_ns");
            writer.newLine();

            // Menguji jumlah anggota dari 4 sampai 15
            for (int n = 4; n <= 15; n++) {

                // Menguji jumlah platform dari 2 sampai 4
                for (int p = 2; p <= 4; p++) {

                    // Menguji 100 kasus untuk setiap kombinasi
                    for (int k = 0; k < 100; k++) {

                        // Membuat seed sesuai panduan
                        long seed = n * 10000L + p * 1000L + k;

                        // Membuat kasus menggunakan Generator
                        Kontrak.Kasus kasus = Generator.buat(n, p, seed);

                        List<Pengukuran> hasilPengujian = new ArrayList<>();

                        // Menguji Greedy Biasa
                        hasilPengujian.add(ukur("GreedyBiasa", greedyBiasa, kasus));

                        // Menguji Greedy Sadar Biaya
                        hasilPengujian.add(ukur("GreedySadarBiaya", greedySadarBiaya, kasus));

                        // Menguji Dynamic Programming
                        hasilPengujian.add(ukur("DP", dp, kasus));

                        // Brute Force hanya untuk maksimal 7 anggota
                        if (n <= 7) {
                            hasilPengujian.add(ukur("BruteForce", bruteForce, kasus));
                        }

                        // Menulis semua hasil ke CSV
                        for (Pengukuran h : hasilPengujian) {
                            writer.write(n + "," + p + "," + seed + ","  + h.algoritma() + "," + h.biaya() + ","  + h.jumlahTransfer() + "," + h.waktuNs());
                            writer.newLine();
                        }

                        writer.flush();
                        totalKasus++;

                        // Penanda jika ditemukan masalah pada kasus ini
                        boolean adaMasalah = false;

                        // Mengambil hasil DP dan kedua Greedy
                        Pengukuran hasilDP = hasilPengujian.get(2);
                        Pengukuran hasilGreedyBiasa = hasilPengujian.get(0);
                        Pengukuran hasilGreedyBiaya = hasilPengujian.get(1);

                        // Memeriksa apakah biaya DP lebih mahal dari Greedy
                        if (hasilDP.biaya() > hasilGreedyBiasa.biaya()
                                || hasilDP.biaya() > hasilGreedyBiaya.biaya()) {

                            System.out.println("PERINGATAN: Biaya DP lebih mahal dari Greedy!");
                            System.out.println("n=" + n + ", p=" + p + ", seed=" + seed);

                            adaMasalah = true;
                        }

                        // Membandingkan DP dengan Brute Force
                        if (n <= 7) {

                            Pengukuran hasilBruteForce = hasilPengujian.get(3);

                            if (hasilDP.biaya() != hasilBruteForce.biaya() || hasilDP.jumlahTransfer() != hasilBruteForce.jumlahTransfer()) {

                                System.out.println("PERINGATAN: Hasil DP berbeda dari Brute Force!");
                                System.out.println("n=" + n + ", p=" + p + ", seed=" + seed);

                                adaMasalah = true;
                            }
                        }

                        // Menghitung jumlah kasus yang memiliki masalah
                        if (adaMasalah) {
                            jumlahKasusBermasalah++;
                        }

                        // Menampilkan perkembangan pengujian
                        if (totalKasus % 100 == 0) {
                            System.out.println("Kasus selesai: " + totalKasus);
                        }
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Gagal membuat file CSV: " + e.getMessage());
            return;

        } catch (RuntimeException e) {
            System.out.println("Pengujian gagal: " + e.getMessage());
            return;
        }

        System.out.println("\nEksperimen selesai.");
        System.out.println("Total kasus diuji: " + totalKasus);
        System.out.println("Jumlah kasus bermasalah: " + jumlahKasusBermasalah);
        System.out.println("File hasil: " + fileCSV.toAbsolutePath());

        if (jumlahKasusBermasalah > 0) {
            System.out.println("Ada hasil yang tidak sesuai. Periksa kembali algoritma.");
        } else {
            System.out.println("Tidak ditemukan perbedaan pada pemeriksaan hasil.");
        }
    }

    // Mengukur waktu eksekusi satu algoritma
    private static Pengukuran ukur(String nama, Kontrak.Solver solver, Kontrak.Kasus kasus) {

        // Warm-up: menjalankan algoritma sebelum pengukuran
        solver.solve(kasus);

        // Mengukur waktu hanya saat algoritma dijalankan
        long mulai = System.nanoTime();

        List<Kontrak.Transfer> hasil = solver.solve(kasus);

        long selesai = System.nanoTime();

        long waktu = selesai - mulai;

        // Memeriksa validitas hasil di luar waktu pengukuran
        Validator.Hasil validasi = Validator.periksa(kasus, hasil);

        return new Pengukuran(nama, validasi.totalBiaya(), validasi.jumlahTransfer(), waktu);
    }
}