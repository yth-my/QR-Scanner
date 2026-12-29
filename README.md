# Pemindai QR WiFi

Aplikasi pindai QR WiFi: arahkan kamera ke QR code WiFi (stiker router,
kartu tamu, atau layar HP keluarga yang sudah terhubung), lalu nama
jaringan (SSID), jenis keamanan, dan password-nya tampil dengan tombol
salin. Bisa juga dari gambar di galeri.

## Fitur

- Pindai QR WiFi lewat kamera atau gambar galeri
- Tampilkan SSID, keamanan, dan password + tombol salin
- Buat QR WiFi sendiri untuk dicetak/dibagikan ke keluarga dan tamu
- Riwayat hasil pindaian tersimpan di perangkat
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
