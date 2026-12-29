# QR Scanner — Pemindai & Pembuat QR

Aplikasi QR lengkap: pindai QR apa pun lewat kamera atau gambar galeri,
dan buat QR sendiri. QR WiFi (stiker router, kartu tamu, layar HP
keluarga) menampilkan nama jaringan (SSID), jenis keamanan, dan
password-nya dengan tombol salin serta simpan ke spreadsheet.

## Fitur

- Pindai QR lewat kamera atau gambar galeri; jenis QR dikenali otomatis
  (WiFi, teks, telepon, SMS, email, website, lokasi, kontak vCard,
  kalender) dan ditampilkan rapi dengan aksi yang sesuai
  (telepon, kirim SMS/email, buka website/peta, salin)
- QR WiFi: tampilkan SSID, keamanan, dan password + tombol salin
- Buat QR 9 jenis: WiFi, Teks, Telepon, SMS, Email, Website, Lokasi,
  Kontak, Kalender — formulir Bahasa Indonesia, unduh PNG, salin teks
- Riwayat hasil pindai + QR yang dibuat, tersimpan di perangkat,
  bisa dihapus satu per satu atau semuanya
- Simpan hasil ke spreadsheet "Hasil Pemindaian QR WiFi" (tombol salin
  baris siap tempel, atau kirim otomatis lewat Apps Script `Code.txt`
  yang dipasang sendiri di spreadsheet)
- Bahasa Indonesia, sederhana, phone-first

## Cara pakai

- Web: buka https://yth-my.github.io/QR-Scanner/ di HP. Kamera langsung
  butuh izin kamera browser; bila ditolak, pakai tombol galeri/foto QR.
- Android: pasang APK-nya, izinkan kamera, arahkan ke QR WiFi sampai
  terbaca otomatis. Untuk QR dari galeri, pilih gambarnya lewat menu
  "Dari Gambar / Galeri".

## Spreadsheet

Hasil pindai bisa disimpan ke spreadsheet "Hasil Pemindaian QR WiFi"
(tab "Hasil Pindai", kolom Waktu | Nama WiFi (SSID) | Password |
Keamanan | Sumber | Catatan). Cara otomatis: buka spreadsheet →
Ekstensi → Apps Script → tempel isi `Code.txt` → jalankan `tesKoneksi`
sekali dan izinkan → Deploy → Deployment baru → Aplikasi web → salin
URL `/exec` → tempel di Pengaturan Spreadsheet di aplikasi.

## Privasi

Semua proses pemindaian berjalan di perangkat. Kamera, gambar, dan
password tidak dikirim ke mana pun, kecuali saat menekan tombol Simpan
ke Spreadsheet (ke Apps Script milik sendiri). Gunakan hanya untuk QR
WiFi milik sendiri atau keluarga.

## Struktur repo

- `docs/index.html` — versi web (GitHub Pages)
- `android/` — sumber aplikasi Android (WebView, package
  `id.edunusa.pemindaiqrwifi`, minSdk 24, targetSdk 34, izin CAMERA)
- `Code.txt` — Apps Script penerima hasil pindai ke spreadsheet
- `build.yml` — workflow GitHub Actions pembuat APK; salin isinya ke
  `.github/workflows/build.yml` untuk mengaktifkannya. Penandatanganan
  memakai secrets `KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`
  (alias `pemindaiqrwifi`) bila diisi; keystore tidak pernah disimpan
  di repo.
