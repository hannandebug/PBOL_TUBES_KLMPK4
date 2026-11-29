package id.kelompok4.laundry.view.komponen;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

// Fitur: Ringkasan dan pratinjau bukti foto pada dialog rincian pengaduan.
public class DialogBukti {

    private static final int UKURAN_MAKSIMAL = 500;

    private DialogBukti() {}

    // Fitur: Teks baris "Bukti Foto" yang sejajar dengan baris rincian lain
    public static String ringkasanBukti(String buktiPengaduan) {
        if (buktiPengaduan == null || buktiPengaduan.trim().isEmpty()) {
            return "Tidak dilampirkan";
        }
        return "Tersedia (" + namaFile(buktiPengaduan) + ")";
    }

    // Fitur: Panel rincian = teks rincian + tombol "Lihat Bukti" bila file tersedia
    public static JPanel buatPanelRincian(JTextArea areaRincian, String buktiPengaduan) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.add(new JScrollPane(areaRincian), BorderLayout.CENTER);

        Path bukti = pathBukti(buktiPengaduan);
        if (bukti != null && Files.isRegularFile(bukti)) {
            TombolKustom btnLihat = TombolKustom.buatSekunder("Lihat Bukti");

            JPanel pnlTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            pnlTombol.setOpaque(false);
            pnlTombol.add(btnLihat);
            panel.add(pnlTombol, BorderLayout.SOUTH);

            btnLihat.addActionListener(e -> tampilkanPratinjau(areaRincian, bukti));
        }
        return panel;
    }

    // Fitur: Pratinjau gambar proporsional dengan batas 500x500 px
    private static void tampilkanPratinjau(Component parent, Path bukti) {
        ImageIcon gambar = new ImageIcon(bukti.toString());
        int lebarAsli = gambar.getIconWidth();
        int tinggiAsli = gambar.getIconHeight();
        if (lebarAsli <= 0 || tinggiAsli <= 0) {
            JOptionPane.showMessageDialog(parent, "Bukti foto tidak dapat ditampilkan.",
                "Pratinjau Bukti", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double faktor = Math.min(1.0, Math.min(
            (double) UKURAN_MAKSIMAL / lebarAsli,
            (double) UKURAN_MAKSIMAL / tinggiAsli
        ));
        int lebar = Math.max(1, (int) Math.round(lebarAsli * faktor));
        int tinggi = Math.max(1, (int) Math.round(tinggiAsli * faktor));

        ImageIcon diskalakan = new ImageIcon(
            gambar.getImage().getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH)
        );
        JLabel lblGambar = new JLabel(diskalakan);
        JOptionPane.showMessageDialog(parent, new JScrollPane(lblGambar),
            "Pratinjau Bukti", JOptionPane.PLAIN_MESSAGE);
    }

    private static Path pathBukti(String buktiPengaduan) {
        if (buktiPengaduan == null || buktiPengaduan.trim().isEmpty()) return null;
        try {
            return Paths.get(buktiPengaduan.trim().replace('\\', '/'));
        } catch (Exception e) {
            return null;
        }
    }

    private static String namaFile(String buktiPengaduan) {
        Path path = pathBukti(buktiPengaduan);
        if (path != null && path.getFileName() != null) return path.getFileName().toString();

        String teks = buktiPengaduan.trim().replace('\\', '/');
        int slash = teks.lastIndexOf('/');
        return slash >= 0 ? teks.substring(slash + 1) : teks;
    }
}
