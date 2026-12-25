# Audit Keamanan & Pentest AetherDNS

Dokumen ini mencatat hasil audit dan pentest beserta status setiap temuan. Perbarui tabel status setiap kali
temuan diperbaiki, dan tambahkan bagian baru untuk audit berikutnya (yang lama jangan dihapus).

Ringkasan tingkat: **Tinggi** = bisa dieksploitasi dengan dampak nyata; **Sedang** = butuh posisi khusus
(jaringan berbahaya, resolver nakal) atau berdampak pada privasi; **Rendah** = dampak kecil / butuh banyak syarat.

---

## Tinjauan silang 2026-12-25 (laporan agen lain → diperbaiki di v2.1.4)

Laporan audit dari asisten AI lain ternyata dibuat untuk salinan v1.3.0. Setiap temuannya diperiksa ulang
terhadap v2.1.3:

| ID | Temuan | Berlaku di v2.1.3? | Status |
| :--- | :--- | :--- | :--- |
| X-1 | `disable()` / jeda tidak memakai kunci `DnsApplier`; `finally` self-healing bisa menulis ulang mode strict setelah pengguna mematikan proteksi. | Ya | ✅ v2.1.4: `DnsApplier.exclusive` (uji `disableDuringSelfHealingIsNotOverwrittenByRestore`). |
| X-2 | Deteksi sinkhole IPv6 berbasis string. `InetAddress.hostAddress` menulis `::` sebagai `0:0:0:0:0:0:0:0`. | Ya | ✅ v2.1.4: bentuk panjang ditambahkan (uji `javaLongFormIpv6SinkholeIsBlocked`). |
| X-3 | Probe DoT hanya mencoba alamat pertama hasil resolusi (tidak ada fallback IPv4/IPv6). | Ya | ⏳ Dampak kecil (resolver sistem mengurutkan alamat sesuai jaringan; probe hanya pra-cek). |
| X-4 | `pm grant` tanpa `--user` (profil kerja / multi-user). | Ya | ⏳ Perlu uji di HP dengan profil kerja. |
| X-5 | Urutan tulis specifier → mode, tile lewat repository, refresh saat `onResume`, `org.gradle.java.home`, rollback self-healing, `NetworkCallback`. | Tidak (sudah ada sejak v1.4–v2.1) | — |

## Audit 2026-11-11 (v2.1.1 → diperbaiki di v2.1.2)

Cakupan: keamanan & privasi (kode, manifest, PendingIntent, receiver, aktivasi ADB, Shizuku, TLS, NextDNS,
diagnostik, build & CI), kesiapan rilis (string, versi, metadata toko, manifest, CI, test, aksesibilitas).
Audit kebenaran logika (konkurensi Autopilot/Aturan Pintar) **tidak tuntas** karena batas pemakaian; jalur
terpenting (proteksi mati tanpa kembali) diperiksa manual dan tidak ditemukan masalah.

**Kesimpulan:** tidak ada temuan Tinggi. Tidak ada jalur bagi aplikasi lain untuk mengubah DNS tanpa token, dan
token otomasi / API key NextDNS tidak bocor ke log, laporan, maupun backup.

### Keamanan

| ID | Tingkat | Temuan | Status |
| :--- | :--- | :--- | :--- |
| S-1 | Sedang | Autopilot mematikan Private DNS saat sambungan DoT diganggu, termasuk penyadapan TLS dengan sertifikat palsu (fail-open). | ✅ v2.1.2: `CERT_UNTRUSTED` tidak lagi memicu jeda (`NetworkInspector.reachability`). Jaringan yang benar-benar memblokir port 853 tetap dijeda — kompromi yang disengaja, lihat catatan di bawah. |
| S-2 | Rendah | `AutomationReceiver` membaca semua extra sebelum memeriksa token; Parcelable kelas asing bisa membuat proses crash (saat otomasi aktif). | ✅ v2.1.2: hanya 4 kunci yang dikenal, dibungkus `runCatching`. |
| S-3 | Rendah | Aktivasi bawaan bisa memakai endpoint mDNS non-lokal sebagai cadangan; libadb tidak memverifikasi sertifikat adbd. Dampak kecil (SPAKE2 butuh kode 6 digit; perintah tetap). | ⏳ Perlu uji di HP sebelum mengubah cadangan. |
| S-4 | Rendah | `HttpURLConnection` mengikuti redirect; header `X-Api-Key` bisa terkirim ke host lain. | ✅ v2.1.2: `instanceFollowRedirects = false`. |
| S-5 | Rendah | Token otomasi yang disalin tidak ditandai sensitif; token tidak berganti saat otomasi dinyalakan ulang. | ✅ Ditandai sensitif. Rotasi otomatis sengaja tidak dilakukan (merusak konfigurasi Tasker). |

### Privasi

| ID | Tingkat | Temuan | Status |
| :--- | :--- | :--- | :--- |
| P-1 | Sedang | Laporan diagnostik bisa memuat IP perangkat dari pesan exception (`ConnectException … from /192.168.x.x`). | ✅ v2.1.2: `DiagnosticReportFormatter.redactAddresses` (IPv4/IPv6). |
| P-2 | Rendah | Laporan memuat Config ID & nama perangkat NextDNS serta hostname resolver pribadi. | ✅ v2.1.2: `maskHostname` (preset tetap tampil). |

### Kesiapan rilis

| ID | Tingkat | Temuan | Status |
| :--- | :--- | :--- | :--- |
| R-1 | **Penghalang** | Tidak ada berkas `LICENSE` (syarat IzzyOnDroid/F-Droid). | ⏳ Menunggu pilihan pemilik (GPL-3.0 / Apache-2.0). |
| R-2 | Penting | Deskripsi toko mengklaim aplikasi hanya menghubungi resolver pilihan; fitur 2.x tidak disebut. | ✅ v2.1.2 |
| R-3 | Penting | README usang (v1.16.1, menu lama). | ✅ v2.1.2 |
| R-4 | Penting | Workflow rilis tidak gagal bila catatan rilis / changelog toko tidak ada. | ✅ v2.1.2 |
| R-5 | Penting | targetSdk 35 dan toolchain lama (dibutuhkan Google Play). | ⏳ Perlu uji aktivasi bawaan di HP. |
| R-6 | Penting | Bagian Android Autopilot, Aturan Pintar, `DnsRepository` belum diuji otomatis. | Sebagian: `reachability` / `hasPlainInternet` diuji (v2.1.2). |
| R-7 | Kecil | Teks Inggris tanpa bentuk jamak (13 tempat). | ⏳ |
| R-8 | Kecil | APK universal 11,9 MB (ABI x86/x86_64 ikut). | ⏳ |
| R-9 | Kecil | `docs/TESTING.md` menyebut tombol/teks lama dan belum mencakup skenario Autopilot/Aturan Pintar. | ⏳ |
| R-10 | Kecil | Beberapa warna hard-coded dan teks 11sp di UI. | ⏳ |

### Aksesibilitas

| ID | Temuan | Status |
| :--- | :--- | :--- |
| A-1 | Sakelar Autopilot / Aturan Pintar / Otomasi tanpa label TalkBack. | ✅ v2.1.2 (`toggleable` + `Role.Switch`) |
| A-2 | Tombol ⋮ statistik NextDNS tanpa label. | ✅ v2.1.2 |
| A-3 | Tombol salin ADB 28 dp, tombol widget 40 dp. | ✅ v2.1.2 (48 dp) |
| A-4 | Tidak ada heading semantik; titik merah izin tanpa keterangan. | ⏳ |

### Pengamanan tambahan (bukan bug)

| ID | Saran | Status |
| :--- | :--- | :--- |
| H-1 | Verifikasi checksum dependensi JitPack (`gradle/verification-metadata.xml`) dan Gradle wrapper. | ⏳ |
| H-2 | Pin action rilis ke commit SHA; pisahkan test dari langkah yang memegang secret keystore. | ⏳ |
| H-3 | Workflow CI hanya `contents: read`. | ✅ v2.1.2 |
| H-4 | Sarankan menghapus "AetherDNS" dari daftar perangkat terpasang setelah aktivasi bawaan. | ⏳ |

---

## Pentest 2026-11-11 (v2.1.2 → diperbaiki di v2.1.3)

Pengujian dinamis terhadap kode asli, dijalankan di JVM (tidak ada akses ke perangkat). Semua skenario menjadi
test otomatis yang berjalan di CI pada setiap PR, sehingga regresi langsung terlihat:

- `app/src/test/.../pentest/DotProbePentestTest.kt` — server DNS-over-TLS jahat sungguhan di `127.0.0.1`
  (`MaliciousDotServer`, sertifikat uji di `app/src/test/resources/pentest/`).
- `app/src/test/.../pentest/InputFuzzPentestTest.kt` — fuzzing parser dan upaya bypass validasi.

### Hasil

| ID | Serangan | Hasil sebelum perbaikan | Status |
| :--- | :--- | :--- | :--- |
| PT-1 | **Slowloris**: resolver/penyerang mengirim balasan 1 byte tiap 2 detik setelah handshake. | ❌ **Rentan**: probe tertahan 62 detik (tanpa batas; bergantung panjang balasan). Autopilot berjalan di receiver latar berbatas 45 detik. | ✅ v2.1.3: tenggat total sesi 12 detik (`DotProbeClient.SESSION_DEADLINE_MS`, watchdog menutup socket). |
| PT-2 | **Izin tersembunyi di APK release**: analisis APK jadi (aapt2). | ❌ APK meminta `READ_PHONE_STATE`, `READ/WRITE_EXTERNAL_STORAGE`, ditambahkan otomatis karena `libadb-android` tidak mencantumkan targetSdk. | ✅ v2.1.3: dihapus dengan `tools:node="remove"`. |
| PT-3 | MITM dengan sertifikat self-signed. | ✅ Ditolak (`CERT_UNTRUSTED`). | — |
| PT-4 | Sertifikat sah untuk host lain. | ✅ Ditolak (`CERT_MISMATCH`). | — |
| PT-5 | Sertifikat kedaluwarsa. | ✅ Ditolak. | — |
| PT-6 | Layanan non-TLS di port DoT. | ✅ Gagal di TLS. | — |
| PT-7 | ID transaksi DNS dipalsukan / bit QR hilang. | ✅ Ditolak (`DNS_QUERY`). | — |
| PT-8 | Balasan acak / sampah (20 varian). | ✅ Ditolak tanpa crash. | — |
| PT-9 | Balasan terpotong (mengklaim 512 byte, mengirim 10). | ✅ `TIMEOUT` dalam batas. | — |
| PT-10 | Fuzzing parser DNS (200.000 pesan acak + pointer kompresi berulang, hitungan 65535, RDLENGTH raksasa). | ✅ Tidak crash, tidak loop. | — |
| PT-11 | Fuzzing codec berkas lokal (insight, riwayat, Autopilot, aturan, profil) dengan data rusak. | ✅ Tidak crash. | — |
| PT-12 | JSON NextDNS berbahaya (bersarang 10.000 tingkat, tipe salah, angka raksasa). | ✅ Ditangani tanpa hang. | — |
| PT-13 | Injeksi ke `Settings.Global` lewat hostname (newline, NUL, skema, port, path, IP, homoglif, RTL override, 20.000 acak). | ✅ Semua yang lolos adalah FQDN ASCII murni; homoglif dinormalisasi ke punycode. | — |
| PT-14 | Bypass token otomasi (huruf besar, kurang/lebih satu karakter, terbalik, separuh, kosong, 20.000 acak). | ✅ Tidak pernah diterima. Spasi di tepi dibuang dengan sengaja (tidak mengurangi entropi 128 bit). | — |
| PT-15 | Pencarian rahasia di APK release (kunci, token, URL http, berkas uji). | ✅ Bersih. | — |
| PT-16 | Flag APK release (`debuggable`, komponen yang diekspor). | ✅ Tidak debuggable; hanya komponen yang memang perlu diekspor (lihat audit). | — |

### Di luar cakupan (butuh perangkat)

- Serangan mDNS palsu terhadap aktivasi bawaan (S-3) di jaringan Wi-Fi nyata.
- Perilaku Autopilot di bawah Doze / hemat baterai Samsung dan pada captive portal sungguhan.
- Uji `AutomationReceiver` dengan Parcelable berbahaya dari aplikasi lain (perbaikan S-2 sudah ada; butuh aplikasi penyerang di perangkat).

### Catatan: kompromi Autopilot

Di jaringan yang **memblokir** DNS terenkripsi, Autopilot menjeda proteksi agar internet tetap jalan; selama itu
DNS tidak terenkripsi. Alternatifnya Autopilot mati secara bawaan (proteksi selalu ketat, internet putus di
jaringan seperti itu). Keputusan ada pada pemilik produk; saat ini Autopilot aktif secara bawaan.
