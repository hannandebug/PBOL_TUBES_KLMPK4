<p align="center">
  <img src="src/main/resources/assets/logo.png" alt="Logo RapiWash" width="160">
</p>

<h1 align="center">RapiWash</h1>

<p align="center">
  Sistem Informasi Manajemen Laundry berbasis Java Swing dan MySQL
  <br>
  Proyek Tugas Besar Pemrograman Berorientasi Objek Lanjutan (PBOL) · Kelompok 4
</p>

<p align="center">
  Java 17+ &nbsp;·&nbsp; Swing &nbsp;·&nbsp; MySQL 8 &nbsp;·&nbsp; Maven
</p>

---

## Tentang Proyek

RapiWash membantu operasional laundry dalam satu aplikasi desktop: mulai dari
pencatatan pesanan dan pembayaran, pemantauan pengerjaan, hingga penanganan
pengaduan dan laporan. Antarmuka menyediakan alur kerja yang berbeda untuk
Admin, Petugas/Kasir, dan Pelanggan.

## Anggota Kelompok 4

| No | Nama Lengkap | NIM |
|---|---|---|
| 1 | Hannan Rava Mahardika | `251402006` |
| 2 | Muhammad Azizih | `251402032` |
| 3 | Cellin Angela Simanungkalit | `251402064` |
| 4 | Sesilia Maria Goretty Sihombing | `251402093` |
| 5 | Debora Elsa Naomi Tampubolon | `251402121` |

## Fitur

| Peran | Fitur |
|---|---|
| **Admin** | Ringkasan operasional, pengelolaan layanan/paket/tarif dan akun petugas, penanganan pengaduan, persetujuan pembatalan/refund, serta laporan. |
| **Petugas/Kasir** | Pencatatan transaksi, verifikasi pembayaran, cetak struk, pembaruan status pengerjaan, pencatatan pengambilan, penelusuran pengaduan, dan pencairan refund. |
| **Pelanggan** | Registrasi, katalog tarif, riwayat pesanan, pengajuan pengaduan dan pembatalan, serta tanggapan atas solusi yang diajukan Admin. |

Pembayaran Tunai, Transfer, dan QRIS dicatat dan diverifikasi oleh Petugas.
Aplikasi ini tidak terhubung ke payment gateway.

## Teknologi

- **Java 17+** dan **Java Swing**
- **FlatLaf** untuk tampilan aplikasi
- **MySQL 8.0.16+** melalui JDBC
- **Maven** untuk mengelola dependency dan proses build
- **BCrypt** untuk hashing kata sandi

## Arsitektur Singkat

```text
id.kelompok4.laundry
├── Main.java       Entry point dan inisialisasi aplikasi
├── konektor/       Koneksi JDBC dan konfigurasi database
├── model/          Entitas serta aturan objek domain
├── dao/            Akses dan operasi data MySQL
├── service/        Aturan bisnis dan alur proses
├── util/           Utilitas format, sesi, password, dan struk
└── view/           Form, dashboard, dan komponen Swing
```

Struktur ini memisahkan antarmuka, aturan bisnis, objek domain, dan akses data
agar tanggung jawab tiap bagian lebih mudah dipahami dan dikembangkan.

## Penerapan Pemrograman Berorientasi Objek (OOP)

Konsep OOP dipakai dari lapisan `model/`, `dao/`, `service/`, `util/`,
`konektor/`, sampai `view/`. Ringkasan berikut hanya memakai nama file, class,
dan method yang benar-benar ada di kode sumber proyek.

### Encapsulation (Enkapsulasi)

State objek disimpan pada atribut `private` dan diakses melalui getter/setter
`public`. Modifier `protected` dipakai pada method Swing yang dioverride,
misalnya `paintComponent(...)`. Nilai awal yang menjaga konsistensi entitas
ditetapkan di konstruktor, sedangkan validasi aturan bisnis diletakkan di
lapisan `service/`.

| Konsep OOP | Fitur Terkait | File & Class Implementasi | Penjelasan Implementasi |
|---|---|---|---|
| Enkapsulasi data akun | Manajemen Akun | `model/Pengguna.java` — `public abstract class Pengguna`: `private Long idPengguna`, `private String kataSandiHash`, `getKataSandiHash()` / `setKataSandiHash(String)` | Data sensitif tidak terekspos langsung. Service hanya memanggil getter untuk verifikasi password dan setter saat membuat akun. |
| Enkapsulasi state transaksi | Transaksi Laundry | `model/TransaksiLaundry.java` — `private BigDecimal totalBiaya`, `getTotalBiaya()` / `setTotalBiaya(BigDecimal)`, konstruktor `TransaksiLaundry()` menetapkan `statusTransaksi = "MENUNGGU_PEMBAYARAN"` | Objek selalu lahir dalam status valid. Perhitungan minimum 2 kg dihitung oleh `TransaksiService.hitungBiaya(...)` sebelum nilai disimpan. |
| Enkapsulasi bukti pengaduan | Pengaduan & Bukti Foto | `model/Pengaduan.java` — `private String buktiPengaduan`, `getBuktiPengaduan()` / `setBuktiPengaduan(String)`, konstruktor `Pengaduan()` menetapkan `statusPengaduan = "DILAPORKAN"` | Path bukti foto menjadi bagian dari entitas, tetapi pembaca tidak perlu tahu bagaimana file disalin ke folder `uploads/`. |
| Proteksi state sesi | Dashboard Multi-Role | `util/SessionManager.java` — `private static Pengguna penggunaAktif`, `setPenggunaAktif(Pengguna)`, `getPenggunaAktif()`, `logout()` (semuanya `static synchronized`) | Sesi login hanya bisa diubah lewat method resmi. `synchronized` mencegah races saat beberapa komponen UI membaca peran aktif. |
| Proteksi konfigurasi | Koneksi database | `konektor/KoneksiDatabase.java` — `private static final Properties properti`, `private static void muatKonfigurasi()`, accessor `getHost()` / `getDbName()` | Detail JDBC dan kredensial disembunyikan dari panel; panel hanya memanggil `getKoneksi()` atau `ujiKoneksi()` melalui service/DAO. |

### Inheritance (Pewarisan)

Pewarisan dipakai baik pada hierarki entitas maupun pada komponen Swing.
Subclass mewarisi state/perilaku induk lalu menambahkan kekhususan peran atau
tampilan.

| Konsep OOP | Fitur Terkait | File & Class Implementasi | Penjelasan Implementasi |
|---|---|---|---|
| Pewarisan entitas pengguna | Manajemen Akun | `model/Pengguna.java` (`public abstract class Pengguna`) → `model/Admin.java` (`Admin extends Pengguna`), `model/Petugas.java` (`Petugas extends Pengguna`), `model/Pelanggan.java` (`Pelanggan extends Pengguna`); konstruktor memanggil `super(...)` | Data umum (ID, nama, hash password, peran, telepon, status aktif) cukup didefinisikan sekali. Masing-masing subclass mengisi `peran` melalui `super(...)` atau `setPeran("ADMIN")`. |
| Pewarisan frame utama | Dashboard Multi-Role | `view/login/FormLogin.java` dan `view/admin/DashboardAdminFrame.java`, `view/petugas/DashboardPetugasFrame.java`, `view/pelanggan/DashboardPelangganFrame.java` (`extends JFrame`) | Setiap role mendapat jendela sendiri dengan perilaku standar `JFrame` (title, close operation, layout) tanpa menduplikasi kode. |
| Pewarisan dialog | Registrasi & setup awal | `view/login/DialogSetupAdminAwal.java` (`extends JDialog`), `view/login/FormRegistrasiPelanggan.java` (`extends JDialog`) | Dialog mewarisi perilaku modal dari Swing, lalu menambahkan form dan validasi spesifik. |
| Pewarisan komponen kustom | Dashboard Multi-Role | `view/komponen/PanelKartu.java` (`extends JPanel`), `view/komponen/KartuStatistik.java` (`extends PanelKartu`), `view/komponen/TabelKustom.java` (`extends JTable`), `view/komponen/TombolKustom.java` (`extends JButton`), `view/komponen/BadgeStatusRenderer.java` (`extends DefaultTableCellRenderer`) | Tampilan seragam (kartu rounded, tabel, tombol, badge status) dibuat sekali di base class, lalu dipakai ulang di seluruh panel role. |
| Pewarisan panel fitur | Transaksi, Pengaduan, Refund | `view/petugas/PanelTransaksiBaru.java`, `view/pelanggan/PanelPengaduanPelanggan.java`, `view/admin/PanelKelolaPembatalanAdmin.java`, `view/petugas/PanelPenelusuranKasir.java` (`extends JPanel`) | Setiap fitur adalah panel mandiri yang bisa dipasang ke `CardLayout` dashboard tanpa mengubah frame induk. |

### Polymorphism (Polimorfisme — Overriding & Overloading)

Polimorfisme terlihat pada method yang dioverride dengan perilaku sesuai tipe
objek, serta pada method/konstruktor yang di-overload dengan parameter berbeda.

| Konsep OOP | Fitur Terkait | File & Class Implementasi | Penjelasan Implementasi |
|---|---|---|---|
| Overriding peran pengguna | Manajemen Akun | `model/Admin.java`, `model/Petugas.java`, `model/Pelanggan.java` — `@Override getNamaPeran()` dan `@Override getDeskripsiPeran()`; `model/Pengguna.java` — `@Override toString()` memanggil `getNamaPeran()` | Satu variabel bertipe `Pengguna` dapat berisi Admin, Petugas, atau Pelanggan. `AutentikasiService.login(...)` mengembalikan `Pengguna`, lalu `SessionManager` menyimpannya tanpa mengetahui subclass-nya. |
| Overriding renderer tabel | Dashboard Multi-Role | `view/komponen/BadgeStatusRenderer.java` — `@Override getTableCellRendererComponent(JTable, Object, boolean, boolean, int, int)` dan `@Override paintComponent(Graphics)` | Status dari banyak fitur (transaksi, pengaduan, refund) dirender oleh satu class yang sama tetapi warna/labelnya ditentukan dari nilai tiap baris. |
| Overriding perilaku tabel | Transaksi Laundry | `view/komponen/TabelKustom.java` — `@Override isCellEditable(int row, int column)` mengembalikan `false` | Seluruh tabel aplikasi menjadi read-only tanpa harus mengatur model satu per satu. |
| Overriding cetak struk | Pembayaran & Struk | `util/CetakStrukUtil.java` — `public class CetakStrukUtil implements Printable` dengan `@Override print(Graphics, PageFormat, int)` | Panel memanggil `cetakKePrinter(...)`; detail `Printable` disembunyikan di util. |
| Overloading konstruktor | Manajemen Akun & komponen UI | `model/Pengguna.java` — `Pengguna()` dan `Pengguna(Long, String, String, String, String, String, boolean)`; `view/komponen/PanelKartu.java` — `PanelKartu()`, `PanelKartu(LayoutManager, int)`, `PanelKartu(LayoutManager, int, int)`; `view/komponen/TabelKustom.java` — `TabelKustom(DefaultTableModel)` dan `TabelKustom()` | Objek bisa dibuat kosong untuk diisi DAO, atau langsung dengan data lengkap/layout tertentu. |
| Overloading method | Pembayaran & Struk, Pengaduan & Bukti Foto | `util/FormatUtil.java` — `formatRupiah(BigDecimal)` dan `formatRupiah(double)`; `service/PengaduanService.java` — `ajukanPengaduan(...)` 7 parameter dan `ajukanPengaduan(..., String buktiPengaduan)` 8 parameter | Pemanggil lama tetap kompatibel, sedangkan form baru dapat mengirim path bukti foto tanpa mengubah signature yang sudah dipakai role lain. |

### Abstraction (Abstraksi)

Abstraksi diterapkan lewat `abstract class`, `interface`, dan kontrak antar-layer
`view` → `service` → `dao` → `model`. Proyek ini tidak memakai interface DAO;
kontrak antar-layer dijaga melalui method publik service dan DAO.

| Konsep OOP | Fitur Terkait | File & Class Implementasi | Penjelasan Implementasi |
|---|---|---|---|
| Abstract class | Manajemen Akun | `model/Pengguna.java` — `public abstract class Pengguna` dengan `public abstract String getNamaPeran()` dan `public abstract String getDeskripsiPeran()` | Induk menetapkan "apa" yang harus dimiliki setiap pengguna, sementara "bagaimana"nya diisi oleh subclass. |
| Interface kontrak | Pembayaran & Struk | `model/MetodePembayaran.java` — `getKodeMetode()`, `getNamaTampilan()`, `getPetunjukVerifikasiKasir()`; diimplementasikan `model/PembayaranTunai.java`, `model/PembayaranTransfer.java`, `model/PembayaranQRIS.java`; dipakai `view/petugas/PanelVerifikasiPembayaran.java` | Ketiga metode memberi petunjuk verifikasi lewat kontrak yang sama, sehingga panel kasir cukup memanggil `getPetunjukVerifikasiKasir()` pada objek `MetodePembayaran` yang dipilih. |
| Abstraksi lapisan service | Transaksi Laundry | `view/petugas/PanelTransaksiBaru.java` memanggil `transaksiService.hitungBiaya(...)` dan `buatTransaksiBaru(...)` dari `service/TransaksiService.java` | Panel tidak menulis SQL dan tidak menghitung ulang aturan minimum berat; semua aturan ada di service. |
| Abstraksi akses data | Pengaduan & Bukti Foto | `view/pelanggan/PanelPengaduanPelanggan.java` → `service/PengaduanService.java` → `dao/PengaduanDAO.java` → `model/Pengaduan.java` | Perubahan query MySQL hanya menyentuh DAO. Service menjaga validasi (misalnya kronologi wajib diisi), model tetap menjadi entitas murni. |
| Abstraksi utilitas | Pembayaran & Struk | `util/CetakStrukUtil.java` — `susunTeksStruk(TransaksiLaundry, PembayaranTransaksi)`, `cetakKePrinter(Component, String)` | Format struk dan proses cetak dipusatkan, sehingga panel riwayat dan panel verifikasi memakai keluaran yang sama. |

### Association, Aggregation, & Composition (Relasi Antar-Objek)

Relasi antar-entitas direpresentasikan dengan field identifier yang
mencerminkan foreign key MySQL; objek terkait diambil kembali melalui DAO.
Komposisi tampilan terlihat pada panel-panel yang dimiliki dashboard.

| Konsep OOP | Fitur Terkait | File & Class Implementasi | Penjelasan Implementasi |
|---|---|---|---|
| Association | Transaksi Laundry | `model/TransaksiLaundry.java` — `idPelanggan`, `idPetugasPencatat`, `idJenisLayanan`, `idPaket`; entitas terkait: `model/Pelanggan.java`, `model/Petugas.java`, `model/JenisLayanan.java`, `model/PaketLaundry.java` | Satu transaksi merujuk pelanggan, petugas pencatat, jenis layanan, dan paket. `dao/TransaksiDAO.java` menggabungkan data tersebut saat menampilkan riwayat. |
| Association | Pengaduan & Bukti Foto | `model/Pengaduan.java` — `idTransaksi`, `idPelanggan`, `idAdminPemeriksa`, `idPetugasPembantu`; `model/PenyelesaianPengaduan.java` — `idPengaduan` | Komplain terikat pada transaksi dan pelanggan, lalu solusi terikat pada komplain. Relasi ini dipakai `service/PengaduanService.java` untuk alur verifikasi dan tanggapan. |
| Aggregation | Pembayaran & Struk, Pembatalan & Refund | `model/PembayaranTransaksi.java` — `idTransaksi`; `model/PermohonanPembatalan.java` — `idTransaksi`; `model/PengembalianDana.java` — `idPermohonanPembatalan` dan `idPenyelesaian` | Pembayaran, pengajuan batal, dan refund dapat hidup sebagai objek tersendiri tetapi tetap merujuk ke transaksi yang sama. Aggregation cocok karena siklus hidupnya tidak bergantung penuh pada induknya. |
| Composition | Dashboard Multi-Role | `view/admin/DashboardAdminFrame.java` — `private final PanelRingkasanAdmin panelRingkasan`, `PanelKelolaLayananPaket panelLayananPaket`, `PanelKelolaPengaduanAdmin panelPengaduan`, `PanelKelolaPembatalanAdmin panelPembatalan`; `view/petugas/DashboardPetugasFrame.java` — `PanelTransaksiBaru`, `PanelVerifikasiPembayaran`, `PanelPenelusuranKasir`; `view/pelanggan/DashboardPelangganFrame.java` — `PanelRiwayatPelanggan`, `PanelPengaduanPelanggan` | Panel dibuat bersama frame dan dikelola oleh `CardLayout pnlKonten`. Jika frame ditutup, seluruh panel ikut habis — ciri composition. |
| Composition | Dashboard Multi-Role (komponen) | `view/komponen/PanelKartu.java` — `extends JPanel` dengan atribut `sudut`, `warnaLatar`, `warnaBorder`; `view/komponen/KartuStatistik.java` — `private final JLabel lblNilai`, `lblJudul`, `private final Color aksen` | `KartuStatistik` adalah `PanelKartu` yang memiliki label dan warna aksen sendiri. Detail menggambar rounded corner diserahkan ke induk lewat `paintComponent(...)`. |

## Persiapan

Pastikan perangkat sudah memiliki:

1. JDK 17 atau lebih baru.
2. MySQL 8.0.16 atau lebih baru.
3. Maven atau IDE yang mendukung proyek Maven.

### 1. Siapkan database

Jalankan MySQL, lalu impor [`database/laundry_kelompok4.sql`](database/laundry_kelompok4.sql)
menggunakan MySQL Workbench, phpMyAdmin, atau klien MySQL lainnya. Skrip ini
membuat database, tabel, constraint, dan trigger.

`database/migration_pengaduan_tindak_lanjut.sql` hanya diperlukan untuk
menyelaraskan constraint pada database lama. Jangan jalankan migrasi tersebut
pada database baru yang sudah dibuat dari skrip utama.

Jika view `v_ringkasan_keuangan_bulanan` pada database lama menampilkan error
MySQL #1356, jalankan `database/migration_perbaikan_view_ringkasan_keuangan_bulanan.sql`
di phpMyAdmin. Migrasi ini hanya mengganti definisi view dan tidak menghapus data.

### 2. Atur koneksi lokal

Salin file contoh konfigurasi ke file lokal yang diabaikan Git:

```powershell
Copy-Item database\database.properties.example database\database.properties
```

Sesuaikan nilainya dengan konfigurasi MySQL setempat:

```properties
db.host=localhost
db.port=3306
db.name=laundry_kelompok4
db.username=root
db.password=
db.useSSL=false
db.serverTimezone=Asia/Jakarta
db.allowPublicKeyRetrieval=true
```

Nilai di atas ditujukan untuk pengembangan lokal. Jangan gunakan akun database
tanpa kata sandi di lingkungan produksi.

### 3. Build dan jalankan

Dari direktori proyek:

```powershell
mvn clean package
mvn exec:java
```

Atau buka proyek melalui `pom.xml` di IntelliJ IDEA, tunggu Maven menyelesaikan
sinkronisasi dependency, lalu jalankan `id.kelompok4.laundry.Main`.

Pada instalasi baru, aplikasi akan meminta pembuatan akun Admin awal jika belum
ada Admin. Setelah login, Admin perlu menambahkan layanan, paket, dan tarif
sebelum Petugas dapat membuat transaksi.

## Identitas Visual

| Warna | Kode | Penggunaan |
|---|---|---|
| Amalfi Tile | `#2E5AA7` | Warna primer dan navigasi |
| Citrus Zest | `#FFA62B` | Aksi utama |
| Sea Breeze | `#86C5FF` | Sorotan dan informasi |
| Cream Gelato | `#F8E6A0` | Aksen lembut |
| Latar belakang | `#F5F8FC` | Latar antarmuka |
| Teks gelap | `#17324D` | Teks utama |

## Skenario Uji Manual

Gunakan database lokal untuk memeriksa alur utama berikut:

- Setup Admin, login, dan registrasi Pelanggan.
- Pembuatan transaksi serta penerapan minimum tagihan 2 kg.
- Verifikasi atau penolakan pembayaran dan pencetakan struk.
- Perubahan status pengerjaan hingga cucian diambil.
- Pengajuan pengaduan, tanggapan solusi, pembatalan, dan refund.
- Pembatasan data dan menu sesuai peran pengguna.

Repository ini belum menyertakan automated test suite. Lakukan pengujian
fungsional secara manual setelah database dan konfigurasi lokal siap.

---

<p align="center">
  Dikembangkan oleh Kelompok 4 untuk mata kuliah PBOL.
</p>
