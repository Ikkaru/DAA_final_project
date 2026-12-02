package src;

import java.util.ArrayList;
import java.util.List;

public class BruteForce implements Kontrak.Solver {

    private static final int MAKS_ANGGOTA = 7;

    private List<Kontrak.Transfer> solusiTerbaik;
    private long biayaTerbaik;

    @Override
    public List<Kontrak.Transfer> selesaikan(Kontrak.Kasus kasus) {
        Validator.periksaKasus(kasus);

        // Ambil anggota dengan saldo tidak nol
        List<Integer> aktif = new ArrayList<>();
        for (int i = 0; i < kasus.anggota().size(); i++) {
            if (kasus.anggota().get(i).saldo() != 0) {
                aktif.add(i);
            }
        }

        int k = aktif.size();
        if (k == 0) {
            return new ArrayList<>();
        }
        if (k > MAKS_ANGGOTA) {
            throw new IllegalArgumentException(
                    "BruteForce hanya mendukung maksimal " + MAKS_ANGGOTA + " anggota bersaldo tidak nol (sekarang: " + k + ")");
        }

        // Bangun semua kemungkinan k*(k-1)/2 garis antaranggota aktif
        List<int[]> semuaGaris = new ArrayList<>();
        for (int u = 0; u < k; u++) {
            for (int v = u + 1; v < k; v++) {
                semuaGaris.add(new int[]{u, v});
            }
        }

        solusiTerbaik = null;
        biayaTerbaik = Long.MAX_VALUE;

        int[] parentAwal = new int[k];
        for (int i = 0; i < k; i++) {
            parentAwal[i] = i;
        }

        int[][] garisTerpilih = new int[k - 1][2];
        cariPohon(0, 0, k, semuaGaris, parentAwal, garisTerpilih, aktif, kasus);

        return urutkanTransfer(solusiTerbaik);
    }

    // Rekursi memilih kombinasi k-1 garis yang membentuk pohon (bebas siklus)
    private void cariPohon(
            int indeksGaris,
            int jumlahTerpilih,
            int k,
            List<int[]> semuaGaris,
            int[] parent,
            int[][] garisTerpilih,
            List<Integer> aktif,
            Kontrak.Kasus kasus) {

        if (jumlahTerpilih == k - 1) {
            evaluasiPohon(k, garisTerpilih, aktif, kasus);
            return;
        }

        int sisaGaris = semuaGaris.size() - indeksGaris;
        int butuhGaris = (k - 1) - jumlahTerpilih;
        if (sisaGaris < butuhGaris) {
            return;
        }

        // Pilihan 1: masukkan garis ke-indeksGaris jika tidak membentuk lingkaran
        int[] g = semuaGaris.get(indeksGaris);
        int akarU = find(parent, g[0]);
        int akarV = find(parent, g[1]);

        if (akarU != akarV) {
            int[] parentBaru = parent.clone();
            parentBaru[akarU] = akarV;
            garisTerpilih[jumlahTerpilih][0] = g[0];
            garisTerpilih[jumlahTerpilih][1] = g[1];

            cariPohon(indeksGaris + 1, jumlahTerpilih + 1, k, semuaGaris, parentBaru, garisTerpilih, aktif, kasus);
        }

        // Pilihan 2: lewati garis ke-indeksGaris
        cariPohon(indeksGaris + 1, jumlahTerpilih, k, semuaGaris, parent, garisTerpilih, aktif, kasus);
    }

    private int find(int[] parent, int x) {
        while (parent[x] != x) {
            x = parent[x];
        }
        return x;
    }

    // Hitung nominal setiap garis mulai dari titik daun pohon
    private void evaluasiPohon(
            int k,
            int[][] garisTerpilih,
            List<Integer> aktif,
            Kontrak.Kasus kasus) {

        boolean[][] adj = new boolean[k][k];
        int[] derajat = new int[k];
        long[] sisa = new long[k];

        for (int i = 0; i < k; i++) {
            sisa[i] = kasus.anggota().get(aktif.get(i)).saldo();
        }

        for (int[] g : garisTerpilih) {
            int u = g[0];
            int v = g[1];
            adj[u][v] = true;
            adj[v][u] = true;
            derajat[u]++;
            derajat[v]++;
        }

        List<Kontrak.Transfer> kandidat = new ArrayList<>();
        long totalBiaya = 0;
        long[][] tabelBiaya = kasus.biaya();

        // Kupas titik daun sebanyak k - 1 kali
        for (int langkah = 0; langkah < k - 1; langkah++) {
            int daun = -1;
            for (int v = 0; v < k; v++) {
                if (derajat[v] == 1) {
                    daun = v;
                    break;
                }
            }

            int tetangga = -1;
            for (int p = 0; p < k; p++) {
                if (adj[daun][p]) {
                    tetangga = p;
                    break;
                }
            }

            // Hapus garis daun - tetangga
            adj[daun][tetangga] = false;
            adj[tetangga][daun] = false;
            derajat[daun]--;
            derajat[tetangga]--;

            long saldoDaun = sisa[daun];
            if (saldoDaun < 0) {
                long nominal = -saldoDaun;
                int dariAsli = aktif.get(daun);
                int keAsli = aktif.get(tetangga);
                kandidat.add(new Kontrak.Transfer(dariAsli, keAsli, nominal));

                int platDari = kasus.anggota().get(dariAsli).platform();
                int platKe = kasus.anggota().get(keAsli).platform();
                totalBiaya += tabelBiaya[platDari][platKe];
            } else if (saldoDaun > 0) {
                long nominal = saldoDaun;
                int dariAsli = aktif.get(tetangga);
                int keAsli = aktif.get(daun);
                kandidat.add(new Kontrak.Transfer(dariAsli, keAsli, nominal));

                int platDari = kasus.anggota().get(dariAsli).platform();
                int platKe = kasus.anggota().get(keAsli).platform();
                totalBiaya += tabelBiaya[platDari][platKe];
            }

            sisa[tetangga] += saldoDaun;
            sisa[daun] = 0;
        }

        // Simpan biaya terkecil, lalu jumlah transfer paling sedikit
        if (solusiTerbaik == null
                || totalBiaya < biayaTerbaik
                || (totalBiaya == biayaTerbaik && kandidat.size() < solusiTerbaik.size())) {
            biayaTerbaik = totalBiaya;
            solusiTerbaik = kandidat;
        }
    }

    // Pastikan semua transfer masuk ke seseorang ditulis sebelum transfer keluarnya
    private List<Kontrak.Transfer> urutkanTransfer(List<Kontrak.Transfer> daftar) {
        if (daftar == null || daftar.isEmpty()) {
            return new ArrayList<>();
        }

        List<Kontrak.Transfer> tersisa = new ArrayList<>(daftar);
        List<Kontrak.Transfer> terurut = new ArrayList<>(daftar.size());

        while (!tersisa.isEmpty()) {
            int indeksAmbil = -1;

            for (int i = 0; i < tersisa.size(); i++) {
                int pengirim = tersisa.get(i).dari();
                boolean punyaTransferMasuk = false;

                for (Kontrak.Transfer lain : tersisa) {
                    if (lain.ke() == pengirim) {
                        punyaTransferMasuk = true;
                        break;
                    }
                }

                if (!punyaTransferMasuk) {
                    indeksAmbil = i;
                    break;
                }
            }

            terurut.add(tersisa.remove(indeksAmbil));
        }

        return terurut;
    }
}