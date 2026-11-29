-- Fitur: Menambahkan kolom bukti foto pengaduan pada database yang sudah terpasang
-- Jalankan sekali pada database yang dibuat dari skema lama. Kolom ini opsional,
-- sehingga data pengaduan lama tetap valid.
ALTER TABLE pengaduan
    ADD COLUMN bukti_pengaduan VARCHAR(255) NULL AFTER uraian_kejadian;
