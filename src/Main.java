package src;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=============== Pelunasan Patungan ===============");
        System.out.println("1. Input data sendiri");
        System.out.println("2. Pakai contoh bawaan (6 orang)");
        System.out.println("==================================================");

        int pilihan = 0;
        while (pilihan != 1 && pilihan != 2) {
            System.out.print("Pilih (1/2): ");
            String baris = sc.nextLine().trim();
            if (baris.equals("1")) {
                pilihan = 1;
            } else if (baris.equals("2")) {
                pilihan = 2;
            } else {
                System.out.println("Ketik 1 atau 2 saja.");
            }
        }

        Kontrak.Kasus kasus;
        if (pilihan == 1) {
            kasus = InputKasus.baca(sc);
        } else {
            kasus = contohBawaan();
        }

        tampilkanSaldo(kasus);

        // algoritma yang dibandingkan, urutannya sama dengan nama di bawahnya
        Kontrak.Solver[] solver = {new GreedyBiasa(), new GreedySadarBiaya(), new SolveDP()};
        String[] namaSolver = {"Greedy biasa", "Greedy sadar biaya", "DP (optimal)"};

        long[] totalBiaya = new long[solver.length];
        int[] jumlahTransfer = new int[solver.length];
        boolean[] berhasil = new boolean[solver.length];

        for (int i = 0; i < solver.length; i++) {
            System.out.println();
            System.out.println("====================================================================================");
            System.out.println("  ALGORITMA: " + namaSolver[i].toUpperCase());
            try {
                List<Kontrak.Transfer> hasil = solver[i].solve(kasus);
                Validator.Hasil cek = Validator.periksa(kasus, hasil);

                tampilkanTransfer(kasus, hasil);
                System.out.println("Subtotal admin : " + rupiah(cek.totalBiaya()));
                System.out.println("Jumlah transfer: " + cek.jumlahTransfer());

                totalBiaya[i] = cek.totalBiaya();
                jumlahTransfer[i] = cek.jumlahTransfer();
                berhasil[i] = true;
            } catch (IllegalArgumentException e) {
                // contohnya DP yang menolak kelompok terlalu besar
                System.out.println("Tidak bisa dijalankan: " + e.getMessage());
            } catch (IllegalStateException e) {
                // hasil algoritma tidak lunas atau urutannya salah
                System.out.println("HASIL TIDAK VALID: " + e.getMessage());
            }
        }

        tampilkanRingkasan(namaSolver, totalBiaya, jumlahTransfer, berhasil);
    }

    // contoh 6 orang, saldo sudah dihitung
    private static Kontrak.Kasus contohBawaan() {
        List<Kontrak.Anggota> anggota = new ArrayList<>();
        anggota.add(new Kontrak.Anggota("Andi", 0, -80000));
        anggota.add(new Kontrak.Anggota("Budi", 1, 40000));
        anggota.add(new Kontrak.Anggota("Citra", 1, -20000));
        anggota.add(new Kontrak.Anggota("Dedi", 0, -55000));
        anggota.add(new Kontrak.Anggota("Eka", 2, 40000));
        anggota.add(new Kontrak.Anggota("Fajar", 3, 75000));
        return new Kontrak.Kasus(anggota, Kontrak.tarif());
    }

   private static void tampilkanSaldo(Kontrak.Kasus kasus) {
    System.out.println();
    System.out.println("Saldo Tiap Orang (minus = bayar, plus = terima)");
    System.out.println("-----------------------------------------------------------");
    System.out.printf("  %-12s %-10s %16s   %-12s%n", "NAMA", "PLATFORM", "SALDO", "STATUS");
    System.out.println("-----------------------------------------------------------");

    for (Kontrak.Anggota a : kasus.anggota()) {
        String status = a.saldo() < 0 ? "Bayar" : (a.saldo() > 0 ? "Terima" : "Impas");
        System.out.printf("  %-12s %-10s %16s   %-12s%n",
                a.nama(),
                Kontrak.PLATFORM[a.platform()],
                rupiah(a.saldo()),
                status);
    }
    System.out.println("-----------------------------------------------------------");
}


    private static void tampilkanTransfer(Kontrak.Kasus kasus, List<Kontrak.Transfer> daftar) {
    if (daftar.isEmpty()) {
        System.out.println("Tidak ada transfer, semua sudah lunas.");
        return;
    }

    String garis = "------------------------------------------------------------------------------------";
    System.out.println(garis);
    System.out.printf("  %-3s %-20s -> %-20s %16s %14s%n",
            "NO", "PENGIRIM", "PENERIM2A", "NOMINAL", "ADMIN");
    System.out.println(garis);

    int nomor = 1;
    long totalAdmin = 0;

    for (Kontrak.Transfer t : daftar) {
        Kontrak.Anggota dari = kasus.anggota().get(t.dari());
        Kontrak.Anggota ke = kasus.anggota().get(t.ke());
        long admin = kasus.biaya()[dari.platform()][ke.platform()];

        String infoDari = dari.nama() + " (" + Kontrak.PLATFORM[dari.platform()] + ")";
        String infoKe = ke.nama() + " (" + Kontrak.PLATFORM[ke.platform()] + ")";

        System.out.printf("  %-3d %-20s -> %-20s %16s %14s%n",
                nomor++, infoDari, infoKe, rupiah(t.nominal()), rupiah(admin));
        totalAdmin += admin;
    }

    System.out.println(garis);
    System.out.printf("  Total Transaksi: %-29d Total Admin: %14s%n",
            daftar.size(), rupiah(totalAdmin));
    System.out.println(garis);
}


    private static void tampilkanRingkasan(String[] nama, long[] biaya, int[] transfer, boolean[] berhasil) {
        System.out.println();
        System.out.println("================== Perbandingan ==================");
        System.out.printf("%-20s %-14s %s%n", "Algoritma", "Total admin", "Transfer");
        for (int i = 0; i < nama.length; i++) {
            if (berhasil[i]) {
                System.out.printf("%-20s %-14s %d%n", nama[i], rupiah(biaya[i]), transfer[i]);
            } else {
                System.out.printf("%-20s %-14s %s%n", nama[i], "-", "-");
            }
        }
        System.out.println("=================================================");

        // hemat = greedy biasa dikurangi DP, hanya kalau keduanya berhasil
        int terakhir = nama.length - 1;
        if (berhasil[0] && berhasil[terakhir]) {
            long hemat = biaya[0] - biaya[terakhir];
            System.out.println();
            System.out.println("DP lebih hemat " + rupiah(hemat) + " dibanding greedy biasa.");
        }
    }

    // 12500 menjadi "Rp12.500", minus tetap ditampilkan
    private static String rupiah(long angka) {
        String teks = String.format("%,d", Math.abs(angka)).replace(',', '.');
        if (angka < 0) {
            return "-Rp" + teks;
        }
        return "Rp" + teks;
    }
}