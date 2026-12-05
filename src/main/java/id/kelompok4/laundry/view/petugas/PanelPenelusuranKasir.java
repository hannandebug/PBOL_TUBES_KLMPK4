package id.kelompok4.laundry.view.petugas;

import id.kelompok4.laundry.model.Pengaduan;
import id.kelompok4.laundry.service.PengaduanService;
import id.kelompok4.laundry.util.FormatUtil;
import id.kelompok4.laundry.util.SessionManager;
import id.kelompok4.laundry.view.komponen.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

// Fitur: Penelusuran Pengaduan
// OOP: Inheritance - PanelPenelusuranKasir mewarisi JPanel.
public class PanelPenelusuranKasir extends JPanel {

    private final PengaduanService pengaduanService = new PengaduanService();

    private final DefaultTableModel modelTugas = new DefaultTableModel(
        new String[]{"ID", "No. Komplain", "No. Transaksi", "Pelanggan", "Masalah", "Barang", "Batas Waktu", "Temuan"}, 0
    );
    private final TabelKustom tabelTugas = new TabelKustom(modelTugas);

    public PanelPenelusuranKasir() {
        setLayout(new BorderLayout());
        setBackground(TemaWarna.LATAR_BELAKANG);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        initUI();
        muatData();
    }

    private void initUI() {
        PanelKartu kartu = new PanelKartu(new BorderLayout(0, 16), 20);

        JPanel pnlAtas = new JPanel(new BorderLayout());
        pnlAtas.setOpaque(false);
        pnlAtas.add(TemaWarna.buatJudulBagian("Tugas Pengecekan Komplain"), BorderLayout.WEST);

        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlToolbar.setOpaque(false);

        TombolKustom btnDetail = TombolKustom.buatSekunder("Detail");
        btnDetail.addActionListener(e -> lihatDetail());

        TombolKustom btnIsiHasil = TombolKustom.buatAksiUtama("Catat Hasil Cek");
        btnIsiHasil.addActionListener(e -> prosesInputHasil());

        TombolKustom btnRefresh = TombolKustom.buatSekunder("Muat Ulang");
        btnRefresh.addActionListener(e -> muatData());

        pnlToolbar.add(btnDetail);
        pnlToolbar.add(btnIsiHasil);
        pnlToolbar.add(btnRefresh);
        pnlAtas.add(pnlToolbar, BorderLayout.EAST);

        kartu.add(pnlAtas, BorderLayout.NORTH);
        tabelTugas.sembunyikanKolom(0);
        kartu.add(TemaWarna.bungkusTabel(tabelTugas), BorderLayout.CENTER);

        add(kartu, BorderLayout.CENTER);
    }

    public void muatData() {
        modelTugas.setRowCount(0);
        try {
            List<Pengaduan> list = pengaduanService.ambilTugasPenelusuranPetugas();
            for (Pengaduan p : list) {
                modelTugas.addRow(new Object[]{
                    p.getIdPengaduan(),
                    p.getNomorPengaduan(),
                    p.getNomorTransaksi(),
                    p.getNamaPelanggan(),
                    p.getJenisPengaduan(),
                    p.getDeskripsiPakaian(),
                    FormatUtil.formatTanggalWaktu(p.getBatasWaktuPenelusuran()),
                    p.getHasilPenelusuran() != null ? p.getHasilPenelusuran() : "Belum dicek"
                });
            }
        } catch (Exception e) {
            System.err.println("[PanelPenelusuranPetugas] Gagal muat tugas: " + e.getMessage());
        }
    }

    // Fitur: Proses Input Hasil
    private void prosesInputHasil() {
        int baris = tabelTugas.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih tugas pengecekan pada tabel terlebih dahulu.", "Pilih Baris", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int barisModel = tabelTugas.convertRowIndexToModel(baris);
        Long idPengaduan = (Long) modelTugas.getValueAt(barisModel, 0);
        String noPengaduan = (String) modelTugas.getValueAt(barisModel, 1);

        JTextArea txtHasil = new JTextArea(5, 38);
        txtHasil.setFont(TemaWarna.FONT_REGULER);
        txtHasil.setLineWrap(true);
        txtHasil.setWrapStyleWord(true);
        txtHasil.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        TemaWarna.aturPlaceholder(txtHasil, "Tuliskan hasil pengecekan barang di gerai...");

        JScrollPane scrollHasil = new JScrollPane(
            txtHasil,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollHasil.setPreferredSize(new Dimension(400, 130));
        scrollHasil.setMinimumSize(new Dimension(360, 110));

        JPanel pnlInput = new JPanel(new BorderLayout(0, 8));
        pnlInput.setOpaque(false);
        JLabel lblPrompt = new JLabel("Catat hasil pengecekan di gerai untuk komplain " + noPengaduan + ":");
        lblPrompt.setFont(TemaWarna.FONT_REGULER);
        lblPrompt.setForeground(TemaWarna.TEKS_GELAP);
        pnlInput.add(lblPrompt, BorderLayout.NORTH);
        pnlInput.add(scrollHasil, BorderLayout.CENTER);

        int opsi = JOptionPane.showConfirmDialog(
            this,
            pnlInput,
            "Hasil Pengecekan",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (opsi == JOptionPane.OK_OPTION) {
            String hasil = txtHasil.getText().trim();
            if (hasil.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Hasil pengecekan wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                pengaduanService.isiHasilPenelusuran(idPengaduan, hasil, SessionManager.getIdPenggunaAktif());
                JOptionPane.showMessageDialog(this, "Hasil pengecekan berhasil disimpan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                muatData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Fitur: Ambil komplain terpilih dari database (data terbaru)
    private Pengaduan getTugasTerpilih() {
        int baris = tabelTugas.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih tugas pengecekan pada tabel terlebih dahulu.", "Pilih Baris", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        int barisModel = tabelTugas.convertRowIndexToModel(baris);
        Long idPengaduan = (Long) modelTugas.getValueAt(barisModel, 0);
        try {
            return pengaduanService.cariPengaduanBerdasarkanId(idPengaduan);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat komplain: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    // Fitur: Rincian komplain sebelum petugas mengisi hasil pengecekan
    private void lihatDetail() {
        Pengaduan p = getTugasTerpilih();
        if (p == null) return;

        String telepon = p.getNomorTeleponPelanggan() != null ? p.getNomorTeleponPelanggan() : "-";
        String hasilCek = p.getHasilPenelusuran() != null
            ? p.getHasilPenelusuran() : "(Belum ada catatan pengecekan)";

        String pesan = String.format("%-22s : %s\n", "No. Komplain", p.getNomorPengaduan())
            + String.format("%-22s : %s\n", "No. Transaksi", p.getNomorTransaksi())
            + String.format("%-22s : %s\n", "Pelanggan", p.getNamaPelanggan() + " (" + telepon + ")")
            + String.format("%-22s : %s\n", "Masalah",
                  p.getJenisPengaduan() + " (" + p.getJumlahPakaian() + " pcs)")
            + String.format("%-22s : %s\n", "Barang", p.getDeskripsiPakaian())
            + "\n"
            + String.format("%-22s : %s\n", "Kronologi Kejadian", p.getUraianKejadian())
            + "\n"
            + String.format("%-22s : %s\n", "Hasil Pengecekan Petugas", hasilCek)
            + "\n"
            + String.format("%-22s : %s\n", "Bukti Foto", DialogBukti.ringkasanBukti(p.getBuktiPengaduan()));

        JTextArea ta = new JTextArea(pesan, 13, 38);
        ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        ta.setEditable(false);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, DialogBukti.buatPanelRincian(ta, p.getBuktiPengaduan()),
            "Rincian Pengaduan", JOptionPane.PLAIN_MESSAGE);
    }
}
