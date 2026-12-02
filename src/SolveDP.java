package src;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import src.Kontrak.Anggota;
import src.Kontrak.Kasus;
import src.Kontrak.Solver;
import src.Kontrak.Transfer;

public class SolveDP implements Solver {

    private static final int BATAS_DP = 16;

    @Override
    public List<Transfer> solve(Kasus kasus) {
        // Validasi input, lalu abaikan anggota yang saldonya sudah nol.
        Validator.periksaKasus(kasus);

        List<Anggota> daftarAnggota = kasus.anggota();
        long[][] biayaTarif = kasus.biaya();

        int[] temp = new int[daftarAnggota.size()];
        int k = 0;
        for (int i = 0; i < daftarAnggota.size(); i++) {
            if (daftarAnggota.get(i).saldo() != 0) {
                temp[k++] = i;
            }
        }

        if (k == 0) {
            return List.of();
        }

        int[] anggotaAktif = Arrays.copyOf(temp, k);
        List<Transfer> hasil = new ArrayList<>();

        // Untuk kasus besar, hindari DP eksponensial dan selesaikan dengan greedy.
        if (k > BATAS_DP) {
            selesaikanKelompok(anggotaAktif, daftarAnggota, biayaTarif, hasil);
            return hasil;
        }

        int maxMask = 1 << k;
        long[] jumlah = new long[maxMask];
        // Hitung total saldo setiap subset menggunakan subset sebelumnya.
        for (int mask = 1; mask < maxMask; mask++) {
            int lsb = mask & -mask;
            int bit = Integer.numberOfTrailingZeros(lsb);
            jumlah[mask] = jumlah[mask ^ lsb]
                    + daftarAnggota.get(anggotaAktif[bit]).saldo();
        }

        int[] dp = new int[maxMask];
        int[] kelompokTerpilih = new int[maxMask];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;

        // Partisi subset bersaldo nol agar jumlah transfer total minimum.
        for (int mask = 1; mask < maxMask; mask++) {
            if (jumlah[mask] != 0) {
                continue;
            }

            int bitPertama = mask & -mask;
            for (int kelompok = mask; kelompok > 0; kelompok = (kelompok - 1) & mask) {
                if ((kelompok & bitPertama) == 0 || jumlah[kelompok] != 0) {
                    continue;
                }

                int sisa = mask ^ kelompok;
                if (dp[sisa] == Integer.MAX_VALUE) {
                    continue;
                }

                int jumlahTransfer = dp[sisa] + Integer.bitCount(kelompok) - 1;
                if (jumlahTransfer < dp[mask]) {
                    dp[mask] = jumlahTransfer;
                    kelompokTerpilih[mask] = kelompok;
                }
            }
        }

        // Rekonstruksi kelompok terpilih, lalu buat transfer untuk tiap kelompok.
        int mask = maxMask - 1;
        while (mask != 0) {
            int kelompok = kelompokTerpilih[mask];
            if (kelompok == 0) {
                throw new IllegalStateException("DP tidak menemukan partisi saldo yang valid");
            }

            int[] anggotaKelompok = new int[Integer.bitCount(kelompok)];
            int posisi = 0;
            for (int i = 0; i < k; i++) {
                if ((kelompok & (1 << i)) != 0) {
                    anggotaKelompok[posisi++] = anggotaAktif[i];
                }
            }
            selesaikanKelompok(anggotaKelompok, daftarAnggota, biayaTarif, hasil);
            mask ^= kelompok;
        }

        return hasil;
    }

    private static void selesaikanKelompok(
            int[] anggotaKelompok,
            List<Anggota> daftarAnggota,
            long[][] biayaTarif,
            List<Transfer> hasil) {
        // Pasangkan pengutang dengan penerima berbiaya terendah sampai saldo lunas.
        long[] sisaSaldo = new long[anggotaKelompok.length];
        for (int i = 0; i < anggotaKelompok.length; i++) {
            sisaSaldo[i] = daftarAnggota.get(anggotaKelompok[i]).saldo();
        }

        while (true) {
            int pengirim = -1;
            int penerima = -1;
            long biayaTerendah = Long.MAX_VALUE;

            for (int i = 0; i < anggotaKelompok.length; i++) {
                if (sisaSaldo[i] >= 0) {
                    continue;
                }
                int platformPengirim = daftarAnggota.get(anggotaKelompok[i]).platform();

                for (int j = 0; j < anggotaKelompok.length; j++) {
                    if (sisaSaldo[j] <= 0) {
                        continue;
                    }
                    int platformPenerima = daftarAnggota.get(anggotaKelompok[j]).platform();
                    long biaya = biayaTarif[platformPengirim][platformPenerima];
                    if (biaya < biayaTerendah) {
                        biayaTerendah = biaya;
                        pengirim = i;
                        penerima = j;
                    }
                }
            }

            if (pengirim == -1) {
                return;
            }

            long nominal = Math.min(-sisaSaldo[pengirim], sisaSaldo[penerima]);
            hasil.add(new Transfer(
                    anggotaKelompok[pengirim],
                    anggotaKelompok[penerima],
                    nominal));
            sisaSaldo[pengirim] += nominal;
            sisaSaldo[penerima] -= nominal;
        }
    }
}