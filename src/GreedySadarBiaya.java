package src;

import java.util.ArrayList;
import java.util.List;

public class GreedySadarBiaya implements Kontrak.Solver {

    @Override
    public List<Kontrak.Transfer> selesaikan(Kontrak.Kasus kasus) {
        Validator.periksaKasus(kasus);

        int n = kasus.anggota().size();
        long[] sisa = new long[n];
        int[] platform = new int[n];

        for (int i = 0; i < n; i++) {
            Kontrak.Anggota a = kasus.anggota().get(i);
            sisa[i] = a.saldo();
            platform[i] = a.platform();
        }

        long[][] biaya = kasus.biaya();
        List<Kontrak.Transfer> hasil = new ArrayList<>();

        while (true) {
            int terbaikI = -1;
            int terbaikJ = -1;

            for (int i = 0; i < n; i++) {
                if (sisa[i] >= 0) {
                    continue;
                }
                for (int j = 0; j < n; j++) {
                    if (sisa[j] <= 0) {
                        continue;
                    }

                    if (terbaikI == -1 || lebihBaik(i, j, terbaikI, terbaikJ, sisa, platform, biaya)) {
                        terbaikI = i;
                        terbaikJ = j;
                    }
                }
            }

            // Tidak ada pasangan tersisa
            if (terbaikI == -1) {
                break;
            }

            long nominal = Math.min(-sisa[terbaikI], sisa[terbaikJ]);
            hasil.add(new Kontrak.Transfer(terbaikI, terbaikJ, nominal));

            sisa[terbaikI] += nominal;
            sisa[terbaikJ] -= nominal;
        }

        return hasil;
    }

    private boolean lebihBaik(
            int i, int j,
            int bestI, int bestJ,
            long[] sisa, int[] platform, long[][] biaya) {

        long biayaBaru = biaya[platform[i]][platform[j]];
        long biayaLama = biaya[platform[bestI]][platform[bestJ]];
        if (biayaBaru != biayaLama) {
            return biayaBaru < biayaLama;
        }

        if (sisa[i] != sisa[bestI]) {
            return sisa[i] < sisa[bestI];
        }

        if (sisa[j] != sisa[bestJ]) {
            return sisa[j] > sisa[bestJ];
        }

        if (i != bestI) {
            return i < bestI;
        }

        return j < bestJ;
    }
}