package src;

import java.util.ArrayList;
import java.util.List;

public class GreedyBiasa implements Kontrak.Solver {

    @Override
    public List<Kontrak.Transfer> selesaikan(Kontrak.Kasus kasus) {
        Validator.periksaKasus(kasus);

        int n = kasus.anggota().size();
        long[] sisa = new long[n];
        for (int i = 0; i < n; i++) {
            sisa[i] = kasus.anggota().get(i).saldo();
        }

        List<Kontrak.Transfer> hasil = new ArrayList<>();

        while (true) {
            int pengirim = -1;
            int penerima = -1;

            // Cari pengirim paling minus (seri: indeks terkecil)
            for (int i = 0; i < n; i++) {
                if (sisa[i] < 0) {
                    if (pengirim == -1 || sisa[i] < sisa[pengirim]) {
                        pengirim = i;
                    }
                }
            }

            // Jika tidak ada lagi yang bersaldo minus, semua sudah lunas
            if (pengirim == -1) {
                break;
            }

            // Cari penerima paling plus (seri: indeks terkecil)
            for (int j = 0; j < n; j++) {
                if (sisa[j] > 0) {
                    if (penerima == -1 || sisa[j] > sisa[penerima]) {
                        penerima = j;
                    }
                }
            }

            long nominal = Math.min(-sisa[pengirim], sisa[penerima]);
            hasil.add(new Kontrak.Transfer(pengirim, penerima, nominal));

            sisa[pengirim] += nominal;
            sisa[penerima] -= nominal;
        }

        return hasil;
    }
}