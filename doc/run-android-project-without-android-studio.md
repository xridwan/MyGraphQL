# Menjalankan Project Android Kotlin Tanpa Membuka Android Studio

Dokumen ini merangkum langkah yang tadi dipakai untuk menjalankan project ini langsung dari terminal menggunakan emulator Android yang sudah tersedia.

## Ringkasan

Project ini bisa dijalankan tanpa membuka Android Studio jika hal berikut sudah ada:

- Android SDK sudah terpasang
- Emulator Android sudah tersedia
- Java sudah tersedia
- Project memiliki `./gradlew`

Pada environment ini, SDK berada di:

```bash
/Users/eve/Library/Android/sdk
```

## 1. Cek project Android

Saya mulai dengan memastikan project ini memang Android project berbasis Gradle:

```bash
pwd
rg --files -g 'settings.gradle*' -g 'build.gradle*' -g 'gradle.properties' -g 'app/src/main/AndroidManifest.xml'
```

Hasil penting:

- ada `settings.gradle.kts`
- ada `build.gradle.kts`
- ada `app/build.gradle.kts`
- ada `app/src/main/AndroidManifest.xml`
- ada `./gradlew`

## 2. Cek tools Android yang tersedia

Saya cek apakah `adb` dan `emulator` tersedia langsung di `PATH`:

```bash
which adb
which emulator
which ./gradlew
```

Ternyata `adb` dan `emulator` tidak ada di `PATH`, tetapi `./gradlew` ada.

Lalu saya cek lokasi SDK Android default:

```bash
ls -1 ~/Library/Android/sdk
find ~/Library/Android/sdk -maxdepth 3 \( -name adb -o -name emulator \)
```

Hasil penting:

- `adb` ada di `~/Library/Android/sdk/platform-tools/adb`
- `emulator` ada di `~/Library/Android/sdk/emulator/emulator`

## 3. Cek emulator yang tersedia

Saya cek daftar AVD yang sudah ada:

```bash
$HOME/Library/Android/sdk/emulator/emulator -list-avds
ls -1 ~/.android/avd
```

AVD yang tersedia saat itu:

- `Medium_Phone_API_36.1`
- `Redmi`
- `Tab`

Saya memilih `Medium_Phone_API_36.1` sebagai default.

## 4. Cek Java dan kebutuhan Gradle

Saya cek Java:

```bash
java -version
```

Saya juga cek wrapper Gradle project:

```bash
sed -n '1,200p' gradle/wrapper/gradle-wrapper.properties
```

Hasil penting:

- Java tersedia
- project memakai `gradle-8.11.1`

## 5. Menangani cache Gradle

Saat pertama mencoba menjalankan Gradle, ada dua kendala:

1. Sandbox tidak mengizinkan penulisan ke `~/.gradle`
2. Gradle wrapper perlu mengunduh distribusi `8.11.1`

Karena itu saya menjalankan Gradle dengan cache lokal di dalam workspace:

```bash
GRADLE_USER_HOME=$PWD/.gradle-local
```

Dan saya juga memberikan path SDK lewat environment:

```bash
ANDROID_SDK_ROOT=$HOME/Library/Android/sdk
```

## 6. Menyalakan `adb`

Saya start `adb` langsung dari SDK:

```bash
$HOME/Library/Android/sdk/platform-tools/adb start-server
```

Tujuannya agar emulator dan proses install APK bisa diakses dari terminal.

## 7. Menjalankan emulator

Saya menyalakan emulator dengan AVD yang dipilih:

```bash
$HOME/Library/Android/sdk/emulator/emulator -avd Medium_Phone_API_36.1
```

Setelah emulator jalan, saya cek device yang terbaca:

```bash
$HOME/Library/Android/sdk/platform-tools/adb devices
```

Saat itu sempat terlihat dua entri:

- satu device aktif
- satu emulator lama dengan status `offline`

Karena itu saya harus memastikan serial device yang benar sebelum install.

## 8. Build dan install app

Saya menjalankan build dan install debug dengan perintah:

```bash
GRADLE_USER_HOME=$PWD/.gradle-local \
ANDROID_SDK_ROOT=$HOME/Library/Android/sdk \
ANDROID_SERIAL=emulator-5554 \
./gradlew installDebug
```

Perintah ini berhasil sampai tahap build APK, tetapi gagal saat install karena serial yang dipakai Gradle (`emulator-5554`) ternyata bukan device aktif lagi.

Error intinya:

```text
Connected device with serial 'emulator-5554' not found
```

## 9. Cari serial emulator yang benar

Saya cek ulang device aktif:

```bash
$HOME/Library/Android/sdk/platform-tools/adb devices -l
```

Hasilnya device aktif yang benar adalah:

```text
emulator-5556
```

Jadi APK hasil build saya install manual ke serial yang aktif.

## 10. Install APK manual

Saya cek file APK hasil build:

```bash
find app/build/outputs/apk/debug -maxdepth 2 -type f
```

APK yang dihasilkan:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Lalu saya install manual:

```bash
$HOME/Library/Android/sdk/platform-tools/adb -s emulator-5556 install -r /Users/eve/Portfolio/my_graph_q_l/app/build/outputs/apk/debug/app-debug.apk
```

Hasil:

```text
Success
```

## 11. Menjalankan app

Setelah APK terpasang, saya jalankan activity utama:

```bash
$HOME/Library/Android/sdk/platform-tools/adb -s emulator-5556 shell am start -n id.eve.mygraphql/.MainActivity
```

Komponen activity ini diambil dari manifest project:

```text
id.eve.mygraphql/.MainActivity
```

## 12. Verifikasi app benar-benar terbuka

Saya cek activity yang sedang aktif:

```bash
$HOME/Library/Android/sdk/platform-tools/adb -s emulator-5556 shell dumpsys activity activities | rg 'mResumedActivity|topResumedActivity|id.eve.mygraphql|MainActivity'
```

Hasil penting menunjukkan:

```text
topResumedActivity=ActivityRecord{... id.eve.mygraphql/.MainActivity ...}
Resumed: ActivityRecord{... id.eve.mygraphql/.MainActivity ...}
```

Ini berarti app benar-benar terbuka di foreground.

Saya juga cek log singkat dan terlihat app berhasil start:

```text
Displayed id.eve.mygraphql/.MainActivity for user 0
```

## Perintah yang paling berguna untuk dipakai ulang

Jika ingin mengulangi prosesnya, versi praktisnya adalah:

### Start `adb`

```bash
$HOME/Library/Android/sdk/platform-tools/adb start-server
```

### Lihat daftar emulator

```bash
$HOME/Library/Android/sdk/emulator/emulator -list-avds
```

### Jalankan emulator

```bash
$HOME/Library/Android/sdk/emulator/emulator -avd Medium_Phone_API_36.1
```

### Lihat serial device aktif

```bash
$HOME/Library/Android/sdk/platform-tools/adb devices -l
```

### Build APK debug

```bash
GRADLE_USER_HOME=$PWD/.gradle-local \
ANDROID_SDK_ROOT=$HOME/Library/Android/sdk \
./gradlew assembleDebug
```

### Install APK ke emulator aktif

Ganti `emulator-5556` jika serial device Anda berbeda:

```bash
$HOME/Library/Android/sdk/platform-tools/adb -s emulator-5556 install -r app/build/outputs/apk/debug/app-debug.apk
```

### Jalankan app

```bash
$HOME/Library/Android/sdk/platform-tools/adb -s emulator-5556 shell am start -n id.eve.mygraphql/.MainActivity
```

## Catatan penting

- `adb` dan `emulator` pada mesin ini tidak ada di `PATH`, jadi harus dipanggil dengan path lengkap, atau Anda bisa menambahkannya ke shell profile.
- Gradle wrapper pertama kali perlu mengunduh `gradle-8.11.1`.
- Jika ada lebih dari satu emulator, jangan hardcode serial sebelum mengecek hasil `adb devices -l`.
- Jika `installDebug` gagal karena serial berubah, build APK dulu lalu install manual dengan `adb -s <serial> install -r ...`.

## Saran agar lebih nyaman ke depan

Supaya command lebih pendek, Anda bisa menambahkan ini ke `~/.zshrc`:

```bash
export ANDROID_SDK_ROOT="$HOME/Library/Android/sdk"
export PATH="$ANDROID_SDK_ROOT/platform-tools:$ANDROID_SDK_ROOT/emulator:$PATH"
```

Setelah itu reload shell:

```bash
source ~/.zshrc
```

Dengan itu Anda bisa memakai command yang lebih ringkas seperti:

```bash
adb start-server
emulator -list-avds
emulator -avd Medium_Phone_API_36.1
```
