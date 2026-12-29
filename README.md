# QR Scanner

Aplikasi pindai QR WiFi untuk Kang (diminta 2026-12-29): pindai QR WiFi
(`WIFI:T:WPA;S:nama;P:password;;`) lewat kamera atau gambar galeri, tampilkan
SSID + jenis keamanan + password dengan tombol salin. Tambahan: buat QR WiFi
sendiri dan riwayat pindaian di perangkat. Semua proses di perangkat, tidak
ada data dikirim ke server. Untuk QR milik sendiri/keluarga saja.

## Salinan

- Ruang Muse: slug `pemindai-qr-wifi`
- HTML mandiri: `~/workspace/your_files/pemindai-qr-wifi.html` (satu file,
  jsQR + qrcode-generator tersemat, jalan offline)
- APK Android offline v1.2: `~/workspace/your_files/pemindai-qr-wifi-v1.2.apk` (v1.0 digantikan v1.1 sebelum diserahkan; v1.2 memperbaiki bug galeri)
  (package `id.edunusa.pemindaiqrwifi`, minSdk 24, targetSdk 34, izin CAMERA,
  WebView dengan onPermissionRequest + pemilih berkas galeri)

Sumber kanonis HTML: `app-template.html` + `lib/` di folder ini; hasil rakitan
`assets/index.html` dipakai APK dan disalin ke file HTML mandiri. Ruang Muse
implementasi terpisah dari spesifikasi yang sama — samakan manual bila ada
perubahan fitur.

## Penyimpanan hasil pindaian

Data hasil "my-app QR Backup" ID
`1aavOsfJ5dlRAIFPbBT-8hoL7vPtyTEZP5oDPXKcWybk`, tab "Hasil Pindai", kolom
Waktu | Nama WiFi (SSID) | Password | Keamanan | Sumber | Catatan. Pemilik saat
ini edu nusa, yth.abdurrohman@gmail.com Editor (transfer kepemilikan menunggu
persetujuan Kang). Aplikasi: tombol Simpan Hasil (POST ke URL Apps
Script yang sudah pernah tersimpan di perangkat; kartu pengaturan
penyimpanan dihilangkan dari tampilan 2026-12-29 atas arahan Kang,
tanpa kredensial tersemat), Salin Baris TSV siap tempel, tautan Buka Data Hasil. Apps Script
penerima: `Code.txt` di folder ini dan `~/workspace/your_files/Code.txt`
(doPost appendRow, cara pasang di kepala berkas).

## Build APK

`bash build.sh` (memakai JDK/SDK bersama dari `~/workspace/doa-harapan-apk/tools`).
Keystore baru `keystore.jks` + `.keystore-pass` lokal (gitignored, jangan
dibagikan/dikirim ke chat/GitHub). Update berikutnya harus keystore yang sama.

## Uji

- Parse format WIFI: 13/13 kasus lulus (WPA/WPA2/WPA3/WEP/nopass, escape
  `\; \, \: \" \\`, urutan bidang bebas, huruf kecil, H:true, bukan-WiFi,
  roundtrip buat→parse).
- Roundtrip buat QR → pindai jsQR: lulus.
- HP Kang 2026-12-29: kamera APK jalan, pemilih galeri jalan, tapi memilih
  gambar memunculkan "Gambar tidak bisa dibuka" — File dari pemilih foto
  Android gagal dimuat WebView lewat blob URL. Perbaikan v1.2: gambar dibaca
  di sisi native (BitmapFactory, maks 2000px, putar sesuai EXIF, JPEG 92)
  lalu dikirim ke halaman sebagai data URL; jalur web memakai
  FileReader.readAsDataURL (cadangan blob URL), downscale jsQR bertahap
  1600/1024/720/2400, pesan error membedakan gambar gagal dibuka vs QR tidak
  ditemukan. Uji simulasi native+web 9/9 terbaca (PNG 400px, JPG 3000px,
  screenshot 1080x2400). Menunggu uji galeri v1.2 di HP Kang.
