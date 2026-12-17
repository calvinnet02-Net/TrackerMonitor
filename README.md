# Tracker Monitor — Android starter project

Versi awal fondasi Android native untuk pencatatan perjalanan GPS secara manual.

## Yang sudah ada
- Android Java project (min SDK 26, target SDK 34)
- Dashboard sederhana
- Tombol mulai dan hentikan pelacakan GPS manual
- Foreground location service dengan notifikasi
- Penyimpanan perjalanan dan titik koordinat di SQLite
- Daftar 20 perjalanan terakhir
- GitHub Actions workflow untuk membangun debug APK

## Yang belum ada
- GPS otomatis berbasis deteksi aktivitas/perjalanan
- Peta interaktif dan tampilan rute
- Login, role pengguna, keluarga/armada
- Supabase dan sinkronisasi
- Geofence, SOS, notifikasi gerakan kendaraan
- Modul kendaraan, servis, BBM, dan biaya
- Pengujian pada perangkat nyata dan optimasi baterai

## Cara build APK melalui GitHub
1. Buat repository GitHub baru, misalnya `TrackerMonitor`.
2. Ekstrak ZIP ini, lalu unggah seluruh isi folder ke root repository.
3. Pastikan file `.github/workflows/build-apk.yml` ikut terunggah.
4. Buka tab **Actions** di repository.
5. Jalankan workflow **Build Tracker Monitor APK** dengan tombol **Run workflow**.
6. Setelah selesai, buka hasil workflow dan unduh artifact `TrackerMonitor-debug`.
7. Ekstrak artifact, lalu instal `app-debug.apk` di Android.

## Izin dan privasi
Pelacakan hanya dimulai setelah pengguna menekan tombol mulai dan memberikan izin lokasi. Jangan gunakan untuk melacak orang tanpa sepengetahuan dan persetujuannya. Untuk pemakaian GPS latar belakang jangka panjang, periksa pengaturan izin, notifikasi, dan optimasi baterai pada perangkat.

## Catatan teknis
- Build menggunakan Gradle 8.7, Android Gradle Plugin 8.5.2, Java 17.
- Project ini adalah fondasi awal; belum diuji di perangkat Android fisik.
- Jangan memasukkan kunci rahasia Supabase ke source code publik. Integrasi backend akan ditambahkan pada tahap berikutnya.


## Pemeriksaan update otomatis
- Aplikasi memeriksa GitHub Releases saat dibuka dan menjadwalkan pemeriksaan berkala (sekitar 24 jam) saat internet tersedia.
- Jika versi rilis lebih tinggi daripada versi terpasang, aplikasi menampilkan notifikasi.
- Pengguna mengetuk notifikasi untuk membuka halaman GitHub Releases, lalu mengunduh dan memasang APK.
- Android tetap meminta persetujuan pengguna. Update tidak dipasang diam-diam.
- Update mempertahankan data lokal jika `applicationId` dan sertifikat tanda tangan APK sama serta `versionCode` meningkat.
- Belum ada rilis yang dipublikasikan, sehingga pemeriksaan belum akan menemukan versi baru sampai GitHub Release pertama dibuat.

## Cara menerbitkan versi baru
1. Naikkan `versionCode` dan `versionName` di `app/build.gradle`.
2. Build APK release yang ditandatangani dengan keystore yang sama.
3. Buat GitHub Release dengan tag seperti `v1.0.1` dan unggah APK.
4. Jangan mengganti atau kehilangan keystore. Simpan cadangan aman di luar repository.

### GitHub Actions untuk release bertanda tangan
Workflow `release-apk.yml` memerlukan GitHub Actions secrets:
- `ANDROID_KEYSTORE_BASE64`: isi file keystore dalam Base64
- `ANDROID_KEY_ALIAS`: alias kunci
- `ANDROID_KEYSTORE_PASSWORD`: password keystore
- `ANDROID_KEY_PASSWORD`: password key

Tanpa secrets tersebut, release bertanda tangan tidak dapat dibangun. Jangan unggah keystore atau password ke repository publik.
