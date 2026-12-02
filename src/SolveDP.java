package src;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SolveDP implements Kontrak.Solver {

    private static final long INF = Long.MAX_VALUE / 4;

    @Override
    public List<Kontrak.Transfer> solve(Kontrak.Kasus kasus) {
        // 1. Validasi input sesuai aturan kontrak
        Validator.periksaKasus(kasus);

        List<Kontrak.Anggota> daftarAnggota = kasus.anggota();
        long[][] biayaTarif = kasus.biaya();

        int n = daftarAnggota.size();

        // 2. Filter anggota bersaldo tidak nol -> simpan indeks aslinya ke a[]
        int[] tempA = new int[n];
        int k = 0;
        for (int i = 0; i < n; i++) {
            if (daftarAnggota.get(i).saldo() != 0) {
                tempA[k++] = i;
            }
        }

        if (k == 0) {
            return List.of();
        }
        if (k > 15) {
            throw new IllegalArgumentException(
                "Jumlah anggota bersaldo tidak nol maksimal 15 (ditemukan: " + k + ")"
            );
        }

        int[] a = Arrays.copyOf(tempA, k);
        int maxMask = 1 << k;

        // 3. Pre-compute jumlah[mask] = total saldo anggota dalam mask
        long[] jumlah = new long[maxMask];
        for (int mask = 1; mask < maxMask; mask++) {
            int lsb = mask & -mask;
            int bit = Integer.numberOfTrailingZeros(lsb);
            long saldoAnggota = daftarAnggota.get(a[bit]).saldo();
            jumlah[mask] = jumlah[mask ^ lsb] + saldoAnggota;
        }

        // 4. Matriks bobot w[i][j] = biaya * 100 + 1 (tie-breaker jumlah transfer)
        long[][] w = new long[k][k];
        for (int i = 0; i < k; i++) {
            int platI = daftarAnggota.get(a[i]).platform();
            for (int j = 0; j < k; j++) {
                int platJ = daftarAnggota.get(a[j]).platform();
                w[i][j] = biayaTarif[platI][platJ] * 100L + 1L;
            }
        }

        // 5. Tabel DP g[r][S] dan tabel rekonstruksi
        long[][] g = new long[k][maxMask];
        int[][] pilihT = new int[k][maxMask];
        int[][] pilihV = new int[k][maxMask];

        for (int r = 0; r < k; r++) {
            Arrays.fill(g[r], INF);
            g[r][0] = 0L;
        }

        // Isi tabel dari himpunan S kecil ke besar
        for (int S = 1; S < maxMask; S++) {
            int low = S & -S;

            for (int r = 0; r < k; r++) {
                // r tidak boleh berada di dalam S
                if ((S & (1 << r)) != 0) {
                    continue;
                }

                long terbaik = INF;
                int bestT = 0;
                int bestV = -1;

                // Enumerasi semua sub-himpunan T dari S yang memuat low
                for (int T = S; T > 0; T = (T - 1) & S) {
                    if ((T & low) == 0) {
                        continue;
                    }

                    long x = jumlah[T];

                    // Coba setiap anggota v di T sebagai kepala cabang
                    for (int v = 0; v < k; v++) {
                        if ((T & (1 << v)) == 0) {
                            continue;
                        }

                        long e;
                        if (x < 0) {
                            e = w[v][r]; // Cabang T membayar ke atas (r)
                        } else if (x > 0) {
                            e = w[r][v]; // Atas (r) membayar ke cabang T
                        } else {
                            e = 0L;      // Cabang lunas sendiri, tidak ada transfer
                        }

                        long subCabang = g[v][T ^ (1 << v)];
                        long subSisa = g[r][S ^ T];
                        if (subCabang >= INF || subSisa >= INF) {
                            continue;
                        }

                        long nilai = subCabang + e + subSisa;
                        if (nilai < terbaik) {
                            terbaik = nilai;
                            bestT = T;
                            bestV = v;
                        }
                    }
                }

                g[r][S] = terbaik;
                pilihT[r][S] = bestT;
                pilihV[r][S] = bestV;
            }
        }

        // 6. Rekonstruksi daftar transfer mulai dari r = 0 dan S = semua bit kecuali bit 0
        List<Kontrak.Transfer> mentah = new ArrayList<>();
        int semuaKecualiNol = (maxMask - 1) ^ 1;
        bangun(0, semuaKecualiNol, a, jumlah, pilihT, pilihV, mentah);

        // 7. Urutkan agar semua transfer masuk ke seseorang muncul sebelum transfer keluarnya
        return urutkanTransfer(mentah, n);
    }

    private void bangun(
            int r,
            int S,
            int[] a,
            long[] jumlah,
            int[][] pilihT,
            int[][] pilihV,
            List<Kontrak.Transfer> hasil
    ) {
        if (S == 0) {
            return;
        }

        int T = pilihT[r][S];
        int v = pilihV[r][S];
        long x = jumlah[T];

        if (x < 0) {
            hasil.add(new Kontrak.Transfer(a[v], a[r], -x));
        } else if (x > 0) {
            hasil.add(new Kontrak.Transfer(a[r], a[v], x));
        }

        bangun(r, S ^ T, a, jumlah, pilihT, pilihV, hasil);
        bangun(v, T ^ (1 << v), a, jumlah, pilihT, pilihV, hasil);
    }

    private List<Kontrak.Transfer> urutkanTransfer(List<Kontrak.Transfer> daftar, int jumlahOrang) {
        List<Kontrak.Transfer> sisa = new ArrayList<>(daftar);
        List<Kontrak.Transfer> terurut = new ArrayList<>(daftar.size());

        while (!sisa.isEmpty()) {
            int[] masuk = new int[jumlahOrang];
            for (Kontrak.Transfer t : sisa) {
                masuk[t.ke()]++;
            }

            int indeksDipilih = -1;
            for (int i = 0; i < sisa.size(); i++) {
                if (masuk[sisa.get(i).dari()] == 0) {
                    indeksDipilih = i;
                    break;
                }
            }

            if (indeksDipilih == -1) {
                indeksDipilih = 0;
            }

            terurut.add(sisa.remove(indeksDipilih));
        }

        return terurut;
    }
}