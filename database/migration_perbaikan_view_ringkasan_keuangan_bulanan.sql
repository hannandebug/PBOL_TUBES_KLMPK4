USE laundry_kelompok4;

CREATE OR REPLACE
    ALGORITHM = UNDEFINED
    SQL SECURITY INVOKER
VIEW v_ringkasan_keuangan_bulanan AS
SELECT
    CAST(DATE_FORMAT(arus.tanggal, '%Y-%m-01') AS DATE) AS bulan,
    SUM(CASE WHEN arus.jenis = 'PEMASUKAN' THEN arus.nominal ELSE 0 END) AS total_pemasukan,
    SUM(CASE WHEN arus.jenis = 'PENGELUARAN' THEN arus.nominal ELSE 0 END) AS total_pengeluaran,
    SUM(CASE WHEN arus.jenis = 'PEMASUKAN' THEN arus.nominal ELSE -arus.nominal END) AS saldo_bersih
FROM (
    SELECT pt.waktu_verifikasi AS tanggal, 'PEMASUKAN' AS jenis, pt.jumlah_bayar AS nominal
    FROM pembayaran_transaksi pt
    WHERE pt.status_verifikasi = 'DISETUJUI'

    UNION ALL

    SELECT rd.waktu_pengembalian AS tanggal, 'PENGELUARAN' AS jenis, rd.jumlah_pengembalian AS nominal
    FROM pengembalian_dana rd
    WHERE rd.status_pengembalian = 'DIBAYAR'

    UNION ALL

    SELECT ck.tanggal_dibayar AS tanggal, 'PENGELUARAN' AS jenis, ck.nominal
    FROM catatan_keuangan_penyelesaian ck
    WHERE ck.status_catatan = 'DIBAYAR'
) AS arus
GROUP BY CAST(DATE_FORMAT(arus.tanggal, '%Y-%m-01') AS DATE);
