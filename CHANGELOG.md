# Changelog

Format per versi: `## [X.Y.Z] - YYYY-MM-DD`. Bagian versi yang cocok dengan tag rilis otomatis
dipakai sebagai catatan rilis GitHub oleh `.github/workflows/release.yml`.

## [2.1.4] - 2026-12-25

Tinjauan silang atas laporan audit dari asisten AI lain (dibuat untuk kode v1.3.0); dua temuan masih berlaku di versi ini. Uji resolver live juga menemukan Mullvad sudah mati.

### Resolver
- **Mullvad dihapus**: Mullvad menghentikan layanan DNS publiknya (November 2026); ketiga preset Mullvad tidak lagi menjawab. Bila HP masih memakai `*.dns.mullvad.net`, kartu Kesehatan kini menampilkan "Layanan DNS ini sudah dihentikan — pilih resolver lain". Penggantinya untuk blokir iklan: AdGuard atau Control D.

### Perbaikan
- Mematikan atau menjeda proteksi saat pengecekan resolver baru sedang berjalan (mis. tombol ditekan cepat berturut-turut) bisa tertimpa: pemulihan otomatis menulis ulang setelan lama sehingga proteksi menyala lagi. Kini matikan & jeda menunggu proses itu selesai.
- Audit blokir iklan salah membaca blokir IPv6 (`::`) sebagai "tidak diblokir", karena Android menuliskannya sebagai `0:0:0:0:0:0:0:0`.

## [2.1.3] - 2026-11-11

Hasil pentest (detail di `docs/SECURITY-AUDIT.md`).

### Keamanan
- **Slowloris**: server DNS-over-TLS yang mengirim balasan sangat lambat bisa menahan pengecekan resolver lebih dari 60 detik (termasuk pengecekan latar Autopilot). Kini setiap sesi dibatasi total 12 detik.
- APK release tidak lagi meminta izin telepon (`READ_PHONE_STATE`) dan penyimpanan yang ditambahkan otomatis oleh library aktivasi; AetherDNS tidak pernah memakainya.

### Pengujian
- Suite pentest otomatis di CI: server DoT jahat sungguhan (MITM, sertifikat salah/kedaluwarsa, ID palsu, balasan sampah/terpotong, slowloris) dan fuzzing semua parser serta upaya bypass validasi hostname dan token otomasi.

## [2.1.2] - 2026-11-11

Hasil audit keamanan, privasi, dan kesiapan rilis.

### Keamanan
- Autopilot tidak lagi mematikan proteksi bila sertifikat resolver tidak tepercaya (tanda penyadapan TLS). Sebelumnya penyadap bisa memaksa DNS kembali ke mode tanpa enkripsi.
- Penerima otomasi hanya membaca extra yang dikenal dan tahan terhadap data aneh, sehingga aplikasi lain tidak bisa membuat AetherDNS crash sebelum token diperiksa.
- Klien statistik NextDNS tidak mengikuti redirect, agar API key tidak pernah terkirim ke host lain.
- Token otomasi yang disalin ditandai rahasia (tidak tampil di pratinjau clipboard Android 13+).
- Workflow CI berjalan dengan izin baca saja; rilis gagal bila catatan rilis atau changelog toko belum ada.

### Privasi
- Laporan diagnostik menyamarkan alamat IP dalam pesan error, serta Config ID / nama perangkat NextDNS dan hostname resolver pribadi.

### Aksesibilitas
- Sakelar Autopilot, Aturan Pintar, dan Otomasi kini berlabel untuk TalkBack dan seluruh barisnya bisa diketuk; tombol menu statistik NextDNS berlabel; tombol salin perintah ADB dan tombol widget berukuran sentuh 48 dp.

### Dokumentasi
- Deskripsi toko dan README menyebut Autopilot, Aturan Pintar, Insight, serta kueri uji netral yang dikirim aplikasi.

## [2.1.1] - 2026-11-02

### Diperbaiki
- **Proteksi kadang "putus sendiri"**: Autopilot bisa salah menyimpulkan DNS terenkripsi diblokir ketika aplikasi dibangunkan saat HP tidur atau saat jaringan baru tersambung (Android membatasi akses jaringan aplikasi di latar), lalu menjeda proteksi hingga 15 menit. Kini Autopilot:
  - tidak bertindak bila Android sendiri melaporkan DNS terenkripsi tersambung dan jaringan tervalidasi;
  - tidak bertindak bila DNS biasa pun tidak menjawab (aplikasi/jaringan belum bisa dipakai);
  - menunggu hingga 15 detik (sebelumnya 8) sampai jaringan baru selesai divalidasi.
- Resolver pengganti Autopilot dipertahankan minimal 5 menit agar tidak bolak-balik di jaringan yang goyah.
- Aturan "Tercepat" hanya berganti resolver bila yang lain jelas lebih cepat (≥ 30% dan ≥ 50 ms); setiap pergantian membuat Android menyambung ulang DNS terenkripsi.

### Ditambahkan
- Laporan diagnostik memuat 20 perubahan proteksi terbaru (kapan, apa, oleh siapa) untuk melacak penyebab DNS terputus.

## [2.1.0] - 2026-10-22

### Ditambahkan
- **Aturan Pintar** (Lainnya → Aturan Pintar), tanpa service latar:
  - **Menurut jaringan**: resolver berbeda untuk Wi-Fi dan data seluler, atau **Tercepat** (resolver sekelompok tercepat dipilih otomatis setiap pindah jaringan).
  - **Jadwal mingguan** (bisa melewati tengah malam), misalnya "Mode keluarga malam" 21.00–06.00 memakai AdGuard Family; jadwal mengalahkan aturan jaringan. Satu ketukan untuk template mode keluarga.
  - **Pilihan utama** = resolver yang kamu pilih sendiri; dipakai bila tidak ada aturan yang berlaku. Memilih resolver sendiri selalu menang sampai jaringan atau jadwal berganti.
  - Dipicu oleh pergantian jaringan (bersama Autopilot), satu alarm di batas jadwal berikutnya, dan saat aplikasi dibuka. Autopilot tetap didahulukan saat jaringan bermasalah.
- Kartu status menampilkan aturan yang sedang berlaku; riwayat proteksi mencatat "oleh Aturan Pintar"; laporan diagnostik memuat status aturan.

## [2.0.0] - 2026-10-22

### Ditambahkan
- **Autopilot** (aktif secara bawaan, Lainnya → Autopilot): proteksi menyesuaikan setiap jaringan sendiri, tanpa service latar. Android membangunkan AetherDNS sebentar setiap jaringan berganti (callback jaringan berbasis PendingIntent), lalu:
  - Wi-Fi yang meminta login (hotel, kafe, bandara) → proteksi dijeda agar halaman login terbuka, aktif lagi otomatis.
  - Jaringan yang memblokir DNS terenkripsi → dijeda alih-alih memutus internet, aktif lagi di jaringan lain.
  - Resolver pilihan tak terjangkau tetapi yang sekelompok bisa → pindah sementara, lalu kembali ke pilihan pengguna.
  - Pilihan manual selalu menang: mematikan, menjeda, atau memilih resolver lain membuat Autopilot mundur. Setiap tindakan diberi notifikasi senyap, tercatat di Riwayat proteksi ("oleh Autopilot"), dan ditampilkan di kartu status.
- **"Kenapa masih ada iklan?"** (Lainnya): penjelasan jujur apa yang bisa & tidak bisa diblokir DNS (YouTube/Instagram/TikTok, iklan bawaan aplikasi, cache, browser dengan DNS aman sendiri) dan cara mendapat pemblokiran lebih kuat lewat NextDNS.
- Laporan diagnostik memuat status Autopilot.

### Diubah
- Dialog "jaringan memblokir DNS terenkripsi" hanya muncul bila Autopilot dimatikan (bila aktif, ditangani otomatis).

## [1.20.0] - 2026-10-21

### Ditambahkan
- **Uji stabilitas koneksi** (Insight → Stabilitas koneksi) untuk keluhan internet "putus-nyambung": resolver aktif diukur 12 kali selama ±30 detik bersama resolver sekelompok dan Cloudflare sebagai pembanding. Hasilnya berupa kesimpulan: resolver aktif stabil, jaringan yang bermasalah, atau pindah ke resolver sekelompok yang stabil (dengan tombol Pindah).
- Kartu Kesehatan memperingatkan "DNS terenkripsi sering gagal di jaringan ini" bila ≥ 20% pengukuran ke resolver aktif gagal.

## [1.19.0] - 2026-10-21

### Diubah
- **Tampilan diseragamkan dengan warna brand**: tombol, tautan, navigasi, dan chip kini memakai biru yang sama dengan logo dan kartu status (sebelumnya mengikuti warna wallpaper / Material You sehingga tidak serasi). Skema terang & gelap lengkap; kartu putih bersih di atas latar kebiruan.
- **Tab Resolver**: judul dan penjelasan singkat, tombol "Uji Kecepatan & Filter" selebar layar, kartu preset lebih ringkas dengan penanda pilihan di kanan, hostname tidak lagi mencolok.
- Kartu izin tidak lagi berlatar oranye; bilah atas lebih bersih (versi ada di Tentang).

## [1.18.0] - 2026-10-21

### Ditambahkan
- **Saran resolver lebih cepat** di Insight: bila resolver aktif lambat di jaringan ini dan hasil "Uji Kecepatan" menunjukkan resolver sekelompok (jenis pemblokiran sama) minimal 2× lebih cepat, muncul tombol "Pindah ke …".
- Grafik kecepatan bisa dilihat untuk **7 atau 30 hari**.
- **Riwayat proteksi**: kapan proteksi diaktifkan, dimatikan, dijeda, dilanjutkan, atau resolver diganti, beserta asalnya (aplikasi, Quick Settings, widget/pintasan, otomasi, jeda selesai, atau di luar AetherDNS). Perubahan dari Settings HP dicatat saat aplikasi dibuka berikutnya.
- **Statistik NextDNS 7 hari** di Insight (untuk profil NextDNS dengan API key): grafik kueri & blokir harian, alasan blokir teratas, dan perangkat teratas.

## [1.17.0] - 2026-10-21

### Ditambahkan
- **Insight** (tab Lainnya, atau tombol "Lihat insight" di kartu Kesehatan): kecepatan resolver aktif per jaringan selama 7 hari (median, jumlah pengukuran, grafik harian, label Cepat/Normal/Lambat) dan **rapor jaringan** 30 hari (berapa kali DNS dibelokkan atau DNS terenkripsi diblokir per Wi-Fi / data seluler per operator).
- Kartu Kesehatan menampilkan peringatan "DNS lambat di jaringan ini" bila resolver konsisten lambat (minimal 3 pengukuran, median ≥ 400 ms); tombol "Bandingkan resolver" menjalankan uji kecepatan.
- Data terkumpul otomatis setiap kali aplikasi dibuka, hanya disimpan di HP (tidak ikut backup, maksimal 30 hari), tanpa nama Wi-Fi atau IP, dan bisa dihapus kapan saja.

## [1.16.1] - 2026-10-21

### Diperbaiki
- Tombol "Pasang tombol di Quick Settings" terlihat tidak bereaksi: jawaban sistem diabaikan. Kini muncul pesan bila tile berhasil ditambahkan, sudah terpasang, atau HP tidak menampilkan dialog (dengan langkah menambahkan manual).

## [1.16.0] - 2026-10-21

### Diubah
- **Beranda dirapikan**: kartu Cek jaringan dan Audit digabung menjadi satu kartu **Kesehatan proteksi** berisi beberapa baris berbahasa awam (terenkripsi? iklan diblokir? ISP membelokkan DNS? jaringan mendukung DNS terenkripsi?). Detail teknis (port 53, NXDOMAIN, IP) disembunyikan di "Detail teknis". Pemeriksaan berjalan otomatis.
- Kartu resolver dihapus dari Beranda; nama resolver dan tombol **Ganti resolver** ada di kartu status. Pil validasi OS dipindah ke kartu Kesehatan.
- **Tab Lainnya** menjadi daftar menu (Izin, Otomasi, Laporan diagnostik, Pengaturan DNS HP, Kode sumber, Tentang); setiap item membuka halamannya sendiri, tombol Back kembali ke menu.

## [1.15.0] - 2026-10-21

### Ditambahkan
- **Laporan diagnostik** (tab Lainnya): memeriksa semua fitur sekaligus (izin, resolver aktif + probe DoT, cek jaringan, audit iklan, aktivasi, Shizuku, otomasi, NextDNS, widget, onboarding) dan menyusun teks yang bisa disalin atau dibagikan. Tidak memuat token, API key, nama Wi-Fi, atau IP perangkat.
- **Pencatat crash**: jejak crash terakhir disimpan di perangkat (tidak ikut backup) dan disertakan di laporan; bisa dihapus dari kartu laporan.

## [1.14.1] - 2026-10-21

### Diperbaiki
- Kartu audit menjadi sangat tinggi dan kosong bila sebuah domain di-resolve ke banyak IP (kolom nama terjepit). Chip kini dibatasi lebarnya dan menampilkan "IP pertama +N".
- Audit tidak lagi melaporkan "bocor" untuk domain yang masih berasal dari cache DNS HP sejak sebelum proteksi aktif: saat proteksi aktif, resolver ditanya langsung lewat DoT, dan domain yang ia blokir ditandai "Cache HP (segera terblokir)".

## [1.14.0] - 2026-10-21

### Ditambahkan
- **Statistik blokir NextDNS** di Beranda (24 jam terakhir: jumlah diblokir, persentase, domain paling sering diblokir) bila resolver aktif adalah profil NextDNS pribadi. Butuh API key NextDNS; key hanya disimpan di HP (tidak ikut backup) dan hanya dikirim ke api.nextdns.io.
- **Cek jaringan otomatis** saat aplikasi dibuka (paling sering tiap 10 menit) dan saat jaringan berganti selama aplikasi tampil. Bila DNS terenkripsi diblokir saat proteksi aktif, muncul dialog dengan tombol jeda 15 menit. Tidak ada kerja latar.

### Diperbaiki
- Crash saat membuka kolom isian berlabel (Hostname kustom, helper NextDNS, simpan profil) sejak v1.10.0, akibat tinggi baris tipografi berunit `em`.

## [1.13.0] - 2026-10-21

### Ditambahkan
- **Cek jaringan** di Beranda: mendeteksi penyadapan DNS biasa (port 53), jawaban DNS yang dipalsukan ISP (iklan/halaman pengalihan), dan apakah DNS terenkripsi (port 853) bisa dipakai. Bila DoT diblokir saat proteksi aktif, tersedia tombol jeda satu ketuk agar internet tidak putus.
- Preset **Cloudflare 1.1.1.1** (tanpa filter, tercepat) dan **Cloudflare 1.1.1.3 Families** (malware + konten dewasa), melengkapi Cloudflare 1.1.1.2 Security.
- Preset **Control D Free**, **Mullvad Extended**, **Mullvad All**, **Quad9**, **AdGuard Non-filtering**, dan **Google Public DNS**.
- Daftar resolver dikelompokkan per tujuan: Blokir iklan, Keluarga, Keamanan saja, Enkripsi saja. Onboarding hanya menampilkan grup Blokir iklan dan Keluarga.

## [1.12.0] - 2026-10-21

### Ditambahkan
- Widget layar utama "Status AetherDNS": status proteksi, resolver aktif, tombol aktif/nonaktif, dan jeda 15 menit. Diperbarui otomatis tanpa service latar.
- `CHANGELOG.md` dan panduan rilis `docs/RELEASE.md` (pembuatan keystore + secrets GitHub).

## [1.11.1] - 2026-10-21

### Diperbaiki
- Aktivasi bawaan: kolom kode di aplikasi hanya aktif di layar terpisah (dialog kode di Settings tertutup saat berpindah aplikasi); pesan galat mengarahkan ke notifikasi.
- Pencarian mDNS memakai alamat cadangan bila alamat yang diiklankan tidak cocok dengan antarmuka lokal.

## [1.11.0] - 2026-10-21

### Diubah
- Ikon aplikasi baru (adaptive icon + themed icon Android 13); ikon tile/notifikasi selaras.
- Kartu status bergradien brand, langkah aktivasi bernomor, opsi Shizuku/PC dilipat, animasi antartab.

## [1.10.0] - 2026-10-21

### Diubah
- Navigasi bawah (Beranda / Resolver / Lainnya), mode gelap diperbaiki, pull-to-refresh, konfirmasi hapus profil.

## [1.9.0] - 2026-10-20

### Ditambahkan
- Aktivasi bawaan tanpa Shizuku (Android 11+): pairing Wireless debugging dengan kode lewat notifikasi, lalu `pm grant` otomatis.

## [1.8.0] – [1.8.1]

### Ditambahkan
- Otomasi Tasker / MacroDroid dengan token rahasia, onboarding pertama kali, pintasan pengaturan Shizuku.

## [1.4.0] – [1.7.0]

### Ditambahkan
- Probe DoT dengan query DNS sungguhan, uji kecepatan & filter, profil kustom, helper NextDNS, jeda 15 menit, bahasa Inggris/Indonesia, App Shortcuts, workflow rilis bertanda tangan, uji DoT live mingguan.
