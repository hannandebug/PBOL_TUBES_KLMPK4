package id.kelompok4.laundry.view.pelanggan;

import id.kelompok4.laundry.dao.PembayaranDAO;
import id.kelompok4.laundry.dao.TransaksiDAO;
import id.kelompok4.laundry.model.Pelanggan;
import id.kelompok4.laundry.model.PembayaranTransaksi;
import id.kelompok4.laundry.model.PermohonanPembatalan;
import id.kelompok4.laundry.model.TransaksiLaundry;
import id.kelompok4.laundry.service.PembatalanRefundService;
import id.kelompok4.laundry.util.CetakStrukUtil;
import id.kelompok4.laundry.util.FormatUtil;
import id.kelompok4.laundry.util.SessionManager;
import id.kelompok4.laundry.view.komponen.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Fitur: Riwayat dan Pembatalan Pesanan
// OOP: Inheritance - PanelRiwayatPelanggan mewarisi JPanel.
public class PanelRiwayatPelanggan extends JPanel {

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();
    private final PembatalanRefundService pembatalanService = new PembatalanRefundService();

    private final DefaultTableModel modelRiwayat = new DefaultTableModel(
        new String[]{"ID", "No. Transaksi", "Layanan", "Paket", "Berat", "Total Biaya", "Status", "Estimasi Selesai", "No. Struk", "Status Asli"}, 0
    );
    private final TabelKustom tabelRiwayat = new TabelKustom(modelRiwayat);

    private TombolKustom btnBatal;

    // Fitur: Daftar transaksi yang sudah memiliki pengajuan batal (dari database).
    private final Set<Long> transaksiDiajukanBatal = new HashSet<>();
    private final Map<Long, String> statusPengajuanPerTransaksi = new HashMap<>();

    public PanelRiwayatPelanggan() {
        setLayout(new BorderLayout());
        setBackground(TemaWarna.LATAR_BELAKANG);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        initUI();
        muatRiwayat();
    }

    private void initUI() {
        PanelKartu kartu = new PanelKartu(new BorderLayout(0, 16), 20);

        JPanel pnlAtas = new JPanel(new BorderLayout());
        pnlAtas.setOpaque(false);
        pnlAtas.add(TemaWarna.buatJudulBagian("Riwayat Cucian Anda"), BorderLayout.WEST);

        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlToolbar.setOpaque(false);

        TombolKustom btnLihatStruk = TombolKustom.buatAksiUtama("Lihat Struk");
        btnLihatStruk.addActionListener(e -> prosesLihatStruk());

        btnBatal = TombolKustom.buatBahaya("Ajukan Batal");
        btnBatal.addActionListener(e -> prosesAjukanBatal());

        TombolKustom btnRefresh = TombolKustom.buatSekunder("Muat Ulang");
        btnRefresh.addActionListener(e -> muatRiwayat());

        pnlToolbar.add(btnLihatStruk);
        pnlToolbar.add(btnBatal);
        pnlToolbar.add(btnRefresh);
        pnlAtas.add(pnlToolbar, BorderLayout.EAST);

        kartu.add(pnlAtas, BorderLayout.NORTH);
        tabelRiwayat.sembunyikanKolom(0, 9);
        tabelRiwayat.getColumnModel().getColumn(6).setMinWidth(190);
        tabelRiwayat.getColumnModel().getColumn(6).setPreferredWidth(210);
        tabelRiwayat.getColumnModel().getColumn(6).setCellRenderer(new BadgeStatusRenderer());
        tabelRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            sinkronkanTombolBatal();
        });
        kartu.add(TemaWarna.bungkusTabel(tabelRiwayat), BorderLayout.CENTER);

        add(kartu, BorderLayout.CENTER);
    }

    public void muatRiwayat() {
        modelRiwayat.setRowCount(0);
        transaksiDiajukanBatal.clear();
        statusPengajuanPerTransaksi.clear();
        if (!(SessionManager.getPenggunaAktif() instanceof Pelanggan)) return;

        Pelanggan p = (Pelanggan) SessionManager.getPenggunaAktif();
        if (p.getIdPelanggan() == null) return;

        try {
            for (PermohonanPembatalan pengajuan : pembatalanService.ambilPermohonanPelanggan(p.getIdPelanggan())) {
                transaksiDiajukanBatal.add(pengajuan.getIdTransaksi());
                statusPengajuanPerTransaksi.put(pengajuan.getIdTransaksi(), pengajuan.getStatusPermohonan());
            }
        } catch (Exception e) {
            System.err.println("[PanelRiwayatPelanggan] Gagal muat pengajuan batal: " + e.getMessage());
        }

        try {
            List<TransaksiLaundry> list = transaksiDAO.ambilTransaksiPelanggan(p.getIdPelanggan());
            for (TransaksiLaundry t : list) {
                String statusAsli = t.getStatusTransaksi();
                modelRiwayat.addRow(new Object[]{
                    t.getIdTransaksi(),
                    t.getNomorTransaksi(),
                    t.getNamaLayanan(),
                    t.getNamaPaket(),
                    FormatUtil.formatBerat(t.getBeratTagihan()),
                    FormatUtil.formatRupiah(t.getTotalBiaya()),
                    statusTampilBatal(statusAsli, t.getIdTransaksi()),
                    t.getEstimasiSelesai() != null ? FormatUtil.formatTanggalWaktu(t.getEstimasiSelesai()) : "Menunggu Bayar",
                    t.getNomorStruk() != null ? t.getNomorStruk() : "-",
                    statusAsli
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat cucian: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
        sinkronkanTombolBatal();
    }

    // Fitur: Tampilkan status pengajuan batal di kolom Status tanpa mengubah data transaksi di database
    private String statusTampilBatal(String statusAsli, Long idTransaksi) {
        String statusPengajuan = statusPengajuanPerTransaksi.get(idTransaksi);
        if (statusPengajuan == null || statusPengajuan.trim().isEmpty()) return statusAsli;

        switch (statusPengajuan.toUpperCase()) {
            case "DIAJUKAN": return "MENUNGGU_PERSETUJUAN_ADMIN";
            case "DISETUJUI": return "DISETUJUI_ADMIN";
            case "SELESAI":   return "SELESAI_REFUND";
            case "DITOLAK":   return "BATAL_DITOLAK_ADMIN";
            default:          return statusAsli;
        }
    }

    // Fitur: Nonaktifkan "Ajukan Batal" bila baris terpilih sudah pernah diajukan
    private void sinkronkanTombolBatal() {
        if (btnBatal == null) return;

        int baris = tabelRiwayat.getSelectedRow();
        if (baris < 0) {
            btnBatal.setEnabled(true);
            btnBatal.setToolTipText("Pilih pesanan yang ingin dibatalkan.");
            return;
        }

        int barisModel = tabelRiwayat.convertRowIndexToModel(baris);
        Long idTrx = (Long) modelRiwayat.getValueAt(barisModel, 0);
        boolean sudahDiajukan = transaksiDiajukanBatal.contains(idTrx);
        btnBatal.setEnabled(!sudahDiajukan);
        btnBatal.setToolTipText(sudahDiajukan
            ? "Pengajuan batal untuk transaksi ini sudah dikirim."
            : "Ajukan pembatalan untuk transaksi ini.");
    }

    // Status transaksi asli disimpan pada kolom tersembunyi agar tidak terpengaruh label UI
    private String statusTransaksiAsli(int barisModel) {
        if (barisModel < 0 || barisModel >= modelRiwayat.getRowCount()) return "";
        Object status = modelRiwayat.getValueAt(barisModel, 9);
        return status != null ? status.toString() : "";
    }

    // Fitur: Proses Lihat Struk
    private void prosesLihatStruk() {
        int baris = tabelRiwayat.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan pada tabel untuk melihat struk.", "Pilih Baris", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long idTrx = (Long) modelRiwayat.getValueAt(baris, 0);
        try {
            TransaksiLaundry trx = transaksiDAO.cariBerdasarkanId(idTrx);
            PembayaranTransaksi bayar = pembayaranDAO.cariBerdasarkanTransaksiId(idTrx);

            if (bayar == null) {
                JOptionPane.showMessageDialog(this,
                    "Struk belum tersedia karena pembayaran pesanan ini belum dikonfirmasi Petugas.",
                    "Struk Belum Terbit",
                    JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            JTextArea ta = new JTextArea(CetakStrukUtil.susunTeksStruk(trx, bayar), 18, 38);
            ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            ta.setEditable(false);

            JOptionPane.showMessageDialog(
                this,
                new JScrollPane(ta),
                "Struk Pembayaran",
                JOptionPane.PLAIN_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat struk: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Fitur: Proses Ajukan Batal (validasi UI + service/database)
    private void prosesAjukanBatal() {
        int baris = tabelRiwayat.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang ingin dibatalkan.", "Pilih Baris", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int barisModel = tabelRiwayat.convertRowIndexToModel(baris);
        Long idTrx = (Long) modelRiwayat.getValueAt(barisModel, 0);
        String noTrx = (String) modelRiwayat.getValueAt(barisModel, 1);
        String status = statusTransaksiAsli(barisModel);

        // Fitur: Cek database lebih dulu agar satu transaksi tidak bisa dikirim dua kali
        PermohonanPembatalan pengajuanLama;
        try {
            pengajuanLama = pembatalanService.cariPengajuanBerdasarkanTransaksi(idTrx);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Gagal memeriksa pengajuan batal: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (pengajuanLama != null) {
            String statusPengajuan = pengajuanLama.getStatusPermohonan();
            String pesan;
            if ("DISETUJUI".equalsIgnoreCase(statusPengajuan)) {
                pesan = "Pengajuan batal untuk transaksi ini sudah dikirim dan telah disetujui admin.\nRefund sedang diproses, sehingga tidak perlu diajukan ulang.";
            } else if ("SELESAI".equalsIgnoreCase(statusPengajuan)) {
                pesan = "Pengajuan batal untuk transaksi ini sudah diselesaikan (refund sudah dicairkan).";
            } else if ("DITOLAK".equalsIgnoreCase(statusPengajuan)) {
                pesan = "Pengajuan batal untuk transaksi ini sudah dikirim dan ditolak admin.\nPengajuan ulang untuk transaksi yang sama tidak diizinkan.";
            } else {
                pesan = "Pengajuan batal untuk transaksi ini sudah dikirim dan sedang menunggu persetujuan admin.";
            }

            JOptionPane.showMessageDialog(this, pesan, "Pengajuan Sudah Ada", JOptionPane.INFORMATION_MESSAGE);

            // Sinkronisasi langsung: tampilkan status terbaru dan kunci tombol tanpa mengubah DB
            transaksiDiajukanBatal.add(idTrx);
            statusPengajuanPerTransaksi.put(idTrx, statusPengajuan);
            modelRiwayat.setValueAt(
                statusTampilBatal(statusTransaksiAsli(barisModel), idTrx), barisModel, 6
            );
            sinkronkanTombolBatal();
            return;
        }

        if ("DIPROSES".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this,
                "Cucian Anda sudah mulai dicuci sehingga tidak bisa dibatalkan.\nPembatalan hanya berlaku sebelum proses cuci dimulai.",
                "Tidak Bisa Dibatalkan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!"DITERIMA".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this,
                "Hanya pesanan berstatus 'Diterima' yang bisa diajukan pembatalan.",
                "Info",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Pelanggan p = (Pelanggan) SessionManager.getPenggunaAktif();
        String alasan = JOptionPane.showInputDialog(this,
            "Alasan membatalkan pesanan " + noTrx + ":\n(Dana akan dikembalikan penuh jika disetujui admin)",
            "Ajukan Pembatalan",
            JOptionPane.PLAIN_MESSAGE
        );

        if (alasan != null && !alasan.trim().isEmpty()) {
            try {
                pembatalanService.ajukanPembatalan(idTrx, p.getIdPelanggan(), p.getIdPengguna(), alasan.trim());
                JOptionPane.showMessageDialog(this,
                    "Pengajuan batal berhasil dikirim ke Admin.",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
                );
                muatRiwayat();
            } catch (IllegalArgumentException ex) {
                // Jalan lain: service/DB menolak duplikat (unique constraint pada id_transaksi)
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Pengajuan Sudah Ada", JOptionPane.INFORMATION_MESSAGE);
                muatRiwayat();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengajukan batal: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
