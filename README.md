# SIGNAL XAUUSD PRO — Android prototype

## Isi
- Aplikasi Android native Java sederhana.
- Input manual 22+ candle close M5.
- Menghitung EMA 9, EMA 21, RSI 14 dan menghasilkan kandidat BUY/SELL/WAIT.
- Notifikasi lokal Android saat kandidat BUY/SELL muncul.

## Batasan penting
Versi ini BELUM terhubung ke feed harga Exness/MT5, belum mengirim push ke aplikasi MT5, dan tidak mengeksekusi order. Harga harus dimasukkan manual. Level SL/TP adalah estimasi sederhana untuk prototipe, bukan rekomendasi trading tervalidasi.

MT5 Android tidak menjalankan EA. Agar notifikasi benar-benar masuk ke MT5, dibutuhkan terminal MT5 desktop yang online dan EA/script pengirim notifikasi, atau layanan perantara. Opsi gratis hanya mungkin jika ada komputer yang selalu menyala dan koneksi internet stabil; tidak ada jaminan VPS gratis 24/7.

## Build APK
1. Buka folder proyek ini di Android Studio pada komputer.
2. Tunggu Gradle sync.
3. Pilih Build > Build Bundle(s) / APK(s) > Build APK(s).
4. APK debug biasanya ada di `app/build/outputs/apk/debug/app-debug.apk`.

Membutuhkan Android Studio dan Android SDK (compile SDK 35).


## Build APK gratis melalui GitHub Actions (tanpa AndroidIDE)
1. Buat akun di https://github.com/signup.
2. Buat repository baru bernama `SignalXAUUSDPro`. Untuk pemula, pilih Public agar Actions mudah diaktifkan; jangan unggah password, token, atau data akun broker.
3. Unggah seluruh isi folder proyek (termasuk folder tersembunyi `.github/workflows/android.yml`) ke repository pada branch `main`. Pastikan `settings.gradle`, `build.gradle`, `gradle.properties`, dan folder `app` berada di root repository.
4. Buka tab **Actions** repository. Jika diminta, pilih **I understand my workflows, go ahead and enable them**.
5. Workflow akan berjalan otomatis setelah commit. Jika tidak, pilih workflow **Build SIGNAL XAUUSD PRO APK**, lalu **Run workflow**.
6. Tunggu sampai selesai dengan tanda centang hijau. Buka hasil run, bagian **Artifacts**, lalu unduh `SIGNAL-XAUUSD-PRO-debug-apk`.
7. Ekstrak ZIP hasil artifact untuk mendapatkan `app-debug.apk`, lalu buka APK untuk memasang. Jika Samsung memblokir, izinkan instalasi dari sumber yang Anda gunakan.

Catatan: APK debug ini untuk pengujian/pribadi, bukan rilis Play Store. GitHub Actions gratis memiliki batas kuota dan kebijakan penggunaan yang dapat berubah. Workflow ini membangun prototipe; ia belum memperoleh harga live Exness/MT5 atau mengirim notifikasi push ke aplikasi MT5.
