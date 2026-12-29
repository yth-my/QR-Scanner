# QR Scanner — Pemindai & Pembuat QR

![Logo QR Scanner](docs/favicon.svg)

Aplikasi QR lengkap: pindai QR apa pun lewat kamera atau gambar galeri,
dan buat QR sendiri. QR WiFi (stiker router, kartu tamu, layar HP
keluarga) menampilkan nama jaringan (SSID), jenis keamanan, dan
password-nya (tersembunyi, tekan ikon mata untuk melihat) dengan tombol ikon salin serta simpan hasil otomatis.

## Fitur

- Pindai QR lewat kamera atau gambar galeri; jenis QR dikenali otomatis
  (WiFi, teks, telepon, SMS, email, website, lokasi, kontak vCard,
  kalender) dan ditampilkan rapi dengan aksi yang sesuai
  (telepon, kirim SMS/email, buka website/peta, salin)
- QR WiFi: tampilkan SSID dan keamanan; password tersembunyi secara bawaan, tombol ikon mata / salin password / salin semua dalam satu baris
- Buat QR 9 jenis: WiFi, Teks, Telepon, SMS, Email, Website, Lokasi,
  Kontak, Kalender — formulir Bahasa Indonesia, unduh PNG, salin teks
- Riwayat hasil pindai + QR yang dibuat, tersimpan di perangkat,
  bisa dihapus satu per satu atau semuanya
- Simpan hasil ke data hasil "Hasil Pemindaian QR WiFi" secara otomatis
  sekali per hasil pindai (atau tombol salin baris siap tempel), lewat
  Apps Script `Code.txt` yang dipasang sendiri di data hasil
- Bahasa Indonesia, sederhana, phone-first

## Cara pakai

- Web: buka https://yth-my.github.io/QR-Scanner/ di HP. Kamera langsung
  butuh izin kamera browser; bila ditolak, pakai tombol galeri/foto QR.
- Android: pasang APK-nya, izinkan kamera, arahkan ke QR WiFi sampai
  terbaca otomatis. Untuk QR dari galeri, pilih gambarnya lewat menu
  "Dari Gambar / Galeri".

## Penyimpanan Hasil

Hasil pindai bisa disimpan ke data hasil "Hasil Pemindaian QR WiFi"
(tab "Hasil Pindai", kolom Waktu | Nama WiFi (SSID) | Password |
Keamanan | Sumber | Catatan). Perangkat yang sudah pernah diatur
menyimpan hasil otomatis lewat Apps Script `Code.txt`; perangkat lain
memakai tombol Salin Baris Hasil di kartu hasil lalu menempelnya di
data hasil lewat tombol Buka Data Hasil.

## Privasi

Semua proses pemindaian berjalan di perangkat. Kamera, gambar, dan
gambar tidak dikirim ke mana pun; hasil pindai WiFi hanya dikirim ke
data hasil milik sendiri bila penyimpanan otomatis sudah diatur di perangkat itu. Gunakan hanya untuk QR
WiFi milik sendiri atau keluarga.

## Struktur repo

- `docs/index.html` — versi web (GitHub Pages)
- `android/` — sumber aplikasi Android (WebView, package
  `id.edunusa.pemindaiqrwifi`, minSdk 24, targetSdk 34, izin CAMERA)
- `Code.txt` — Apps Script penerima hasil pindai ke data hasil
- `build.yml` — workflow GitHub Actions pembuat APK; salin isinya ke
  `.github/workflows/build.yml` untuk mengaktifkannya. Penandatanganan
  memakai secrets `KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`
  (alias `pemindaiqrwifi`) bila diisi; keystore tidak pernah disimpan
  di repo.
