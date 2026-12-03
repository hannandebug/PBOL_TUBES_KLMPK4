package id.kelompok4.laundry.util;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Fitur: Format Data Tampilan
public class FormatUtil {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final NumberFormat FORMAT_RUPIAH = NumberFormat.getCurrencyInstance(LOCALE_ID);
    private static final DateTimeFormatter FORMAT_TANGGAL_WAKTU = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd MMMM yyyy");

    static {
        FORMAT_RUPIAH.setMaximumFractionDigits(0);
    }

    // Fitur: Format Rupiah
    public static String formatRupiah(BigDecimal nominal) {
        if (nominal == null) return "Rp0";
        return FORMAT_RUPIAH.format(nominal).replace(",00", "");
    }

    // Fitur: Format Rupiah
    public static String formatRupiah(double nominal) {
        return formatRupiah(BigDecimal.valueOf(nominal));
    }

    // Fitur: Format Berat
    public static String formatBerat(BigDecimal beratKg) {
        if (beratKg == null) return "0,00 Kg";
        return String.format(LOCALE_ID, "%.2f Kg", beratKg);
    }

    // Fitur: Format Tanggal Waktu
    public static String formatTanggalWaktu(Timestamp ts) {
        if (ts == null) return "-";
        return ts.toLocalDateTime().format(FORMAT_TANGGAL_WAKTU);
    }

    // Fitur: Format Tanggal
    public static String formatTanggal(Timestamp ts) {
        if (ts == null) return "-";
        return ts.toLocalDateTime().format(FORMAT_TANGGAL);
    }

    public static String formatStatus(String status) {
        if (status == null || status.trim().isEmpty()) return "-";

        String kode = status.trim().toUpperCase(LOCALE_ID);
        switch (kode) {
            case "MENUNGGU_PEMBAYARAN": return "Belum Bayar";
            case "BELUM_DIBAYAR": return "Belum Bayar";
            case "DITERIMA": return "Diterima";
            case "DIPROSES": return "Sedang Dicuci";
            case "SIAP_DIAMBIL": return "Siap Diambil";
            case "SELESAI": return "Selesai";
            case "DIBATALKAN": return "Dibatalkan";
            case "LUNAS": return "Lunas";
            case "AKTIF": return "Aktif";
            case "NONAKTIF": return "Nonaktif";
            case "DIAJUKAN": return "Menunggu";
            case "DISETUJUI": return "Disetujui";
            case "DITOLAK": return "Ditolak";
            case "MENUNGGU": return "Menunggu";
            case "DIBAYAR": return "Sudah Cair";
            case "DILAPORKAN": return "Baru Masuk";
            case "DALAM_PENELUSURAN": return "Sedang Dicek";
            case "DIVERIFIKASI": return "Sudah Dicek";
            case "MENUNGGU_VERIFIKASI": return "Menunggu Verifikasi";
            case "MENUNGGU_PERSETUJUAN": return "Menunggu Respon";
            case "MENUNGGU_PERSETUJUAN_PELANGGAN": return "Menunggu Respon";
            case "MENUNGGU_PERSETUJUAN_ADMIN": return "Menunggu Persetujuan Admin";
            case "DISETUJUI_ADMIN": return "Disetujui Admin";
            case "SELESAI_REFUND": return "Refund Selesai";
            case "BATAL_DITOLAK_ADMIN": return "Batal Ditolak Admin";
            case "SOLUSI_DITOLAK": return "Solusi Ditolak";
            case "DISETUJUI_PELANGGAN": return "Disetujui";
            case "DITOLAK_PELANGGAN": return "Ditolak";
            case "BELUM_DITENTUKAN": return "Belum Diputuskan";
            case "BELUM_DILAKSANAKAN": return "Belum Dilaksanakan";
            case "DALAM_PROSES": return "Dalam Proses";
            case "DALAM_PENYELESAIAN": return "Dalam Penyelesaian";
            case "TANGGUNG_JAWAB_LAUNDRY": return "Tanggung Jawab Laundry";
            case "TANGGUNG_JAWAB_PENUH": return "Tanggung Jawab Penuh";
            case "TANGGUNG_JAWAB_SEBAGIAN": return "Tanggung Jawab Sebagian";
            case "BUKAN_TANGGUNG_JAWAB_LAUNDRY": return "Bukan Kesalahan Toko";
            case "PEMASUKAN": return "Uang Masuk";
            case "PENGELUARAN": return "Uang Keluar";
            default:
                String[] kata = kode.replace('_', ' ').toLowerCase(LOCALE_ID).split("\\s+");
                StringBuilder hasil = new StringBuilder();
                for (String bagian : kata) {
                    if (bagian.isEmpty()) continue;
                    if (hasil.length() > 0) hasil.append(' ');
                    hasil.append(bagian.substring(0, 1).toUpperCase(LOCALE_ID))
                        .append(bagian.substring(1));
                }
                return hasil.toString();
        }
    }
}
