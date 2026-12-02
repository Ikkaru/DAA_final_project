package src;
import java.util.List;

public final class Kontrak {
    private Kontrak() {}

    //Urutan indeks platform
    public static final String[] PLATFORM = {"BCA", "Mandiri", "BRI", "GoPay"};

    // Tarif pengirim, penerima dalam rupiah
    private static final long[][] TARIF = {
        //  BCA  Mandiri   BRI  GoPay
        {     0,    2500,  2500,  1000},   // dari BCA
        {  2500,       0,  2500,  1200},   // dari Mandiri
        {  2500,    2500,     0,  1000},   // dari BRI
        {     0,       0,     0,     0}    // dari GoPay
    };

    // mengembalikan salinan baru
    public static long[][] tarif() {
        long[][] t = new long[TARIF.length][];
        for (int i = 0; i < t.length; i++) t[i] = TARIF[i].clone();
        return t;
    }

    // Menyimpan data anggota dan saldo masing-masing
    public record Anggota(String nama, int platform, long saldo) {}

    // Menyimpan informasi transaksi antaranggota
    public record Transfer(int dari, int ke, long nominal) {}

    //Menyimpan data anggota dan biaya transfer antarplatform
    public record Kasus(List<Anggota> anggota, long[][] biaya) {}

    // Aturan yang harus diikuti oleh setiap algoritma
    public interface Solver {
        List<Transfer> solve(Kasus kasus);
    }
}
