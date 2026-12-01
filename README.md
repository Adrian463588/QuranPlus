# Quran Plus

<div align="center">

[![Download APK](https://img.shields.io/badge/Download-APK%20v1.0.14-10b981?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Adrian463588/QuranPlus/releases/latest/download/app-debug.apk)
[![Latest Release](https://img.shields.io/github/v/release/Adrian463588/QuranPlus?style=for-the-badge&color=0284c7)](https://github.com/Adrian463588/QuranPlus/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-7f52ff?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack-Compose-4285f4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-API%2032%20(Android%2012)-orange?style=for-the-badge&logo=android)](https://android.com)

**Aplikasi Al-Qur'an 30 Juz, Hadist 9 Kitab, Tahsin, Dzikir & Hizib, serta Asisten AI Islami (Tanya AI) berbasis On-Device RAG Offline-First.**

**Dibuat oleh:** Adrian Syah Abidin

</div>

---

## ⚡ Unduh & Pasang Cepat (Direct Install)

Untuk langsung menginstal aplikasi **Quran Plus** di smartphone atau tablet Android Anda:

1. **[📥 Unduh APK Versi Terbaru (v1.0.14)](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.14/app-debug.apk)** *(Direct Mirror: [releases/latest/download/app-debug.apk](https://github.com/Adrian463588/QuranPlus/releases/latest/download/app-debug.apk))*.
2. Setelah unduhan selesai, buka file `app-debug.apk` melalui notifikasi browser atau aplikasi **File Manager / Pengelola File**.
3. Jika Android menampilkan peringatan keamanan sumber tidak dikenal, pilih **Setelan / Settings** lalu aktifkan **Izinkan dari sumber ini (Allow from this source)**.
4. Tekan tombol **Pasang / Install**, tunggu hingga proses selesai, dan buka **Quran Plus**.
5. Kunjungi bagian [Riwayat Rilis & Arsip Versi](#-riwayat-rilis--arsip-versi-download-links) di bawah untuk mengunduh versi sebelumnya atau melihat detail changelog.

---

## 🌟 Fitur Utama

### 📖 1. Al-Qur'an Al-Karim 30 Juz
- **114 Surah & 6.236 Ayat Lengkap:** Disertai arti nama surah bahasa Indonesia terverifikasi (Kemenag RI), penanda Juz, Halaman, dan Makkiyyah/Madaniyyah.
- **Tajwid Berwarna Interaktif:** Dibuat menggunakan native Compose `AnnotatedString` dengan pewarnaan standar Kemenag RI (Ikhfa, Idgham, Iqlab, Qalqalah, Mad, Gunnah).
- **Word-by-Word (Per Kata):** 77.429 unit sumber menyajikan teks Arab, transliterasi Latin presisi, dan terjemahan per kata berbasis standar [Islamic.app Word API](https://docs.islamic.app/api-reference/words) & Quran.com API v4.
- **Pencarian Kilat FTS5:** Pencarian teks Arab, transliterasi, maupun terjemahan Indonesia menggunakan full-text search SQLite FTS5.
- **Bookmark & Riwayat Baca:** Sinkronisasi posisi terakhir dibaca secara otomatis.

### 📚 2. Ensiklopedia 9 Kitab Hadist
- **65.716 Hadist Arab–Indonesia & 120.616 Rujukan Lintas Edisi:** Mencakup seluruh 9 kitab offline-first bawaan (`sunnah-canonical-bundle.zip` terverifikasi SHA-256): Kutubus Sittah (Bukhari 7.580, Muslim 7.360, Abu Dawud 5.272, Tirmidzi 3.926, An-Nasa'i 5.679, Ibnu Majah 4.340), Muwatha' Malik (1.829), Musnad Ahmad (26.363), dan Sunan Ad-Darimi (3.367).
- **Penomoran Multi-Edisi Presisi:** Mendukung pemindahan skema rujukan (`Sunnah.com`, `Ar-Risalah` untuk Musnad Ahmad, dan `Al-Alamiyah` / arsip lokal) tanpa substitusi nomor lintas edisi secara diam-diam. Slot edisi yang belum terpetakan ditandai eksplisit beserta pemisahan jumlah hadist terpasang dan rentang nomor rujukan.
- **Integritas Teks & Pencarian FTS5:** Pencarian nomor eksak maupun teks Arab/Indonesia via Room FTS5, dilengkapi registry koreksi SHA-256 (`content-corrections.json`) serta preservasi status riwayat (seperti atsar Mauquf sahabat).
- **Penyimpanan SAF & RAG Terintegrasi:** Bookmark/marker pengguna disinkronkan aman ke folder Storage Access Framework (SAF), dan korpus hadist terindeks langsung ke vector database lokal (`sqlite-vec`) untuk rujukan Tanya AI.

### 📿 3. Dzikir & Hizib Terlengkap
- **Koleksi Dzikir Harian:**
  - **Al-Ma'tsurat Kubro & Sughro** (Pagi & Petang) susunan Imam As-Syahid Hasan Al-Banna.
  - **Ratib Al-Haddad** karya Al-Imam Al-Habib Abdullah bin Alawi Al-Haddad.
  - **Ratib Al-Attas** karya Al-Imam Al-Habib Umar bin Abdurrahman Al-Attas.
  - **Hizib Bahr & Hizib Nashr** karya Syaikh Abu Hasan Asy-Syadzili.
  - **Hizib Nawawi** karya Al-Imam Yahya bin Syaraf An-Nawawi.
- **Tasbih Digital Interaktif:** Dilengkapi penghitung target per bacaan (3x, 7x, 10x, 100x), feedback haptik, dan reset otomatis.
- **Transliterasi Latin Presisi:** Penerapan kaidah fonetik tajwid dan ikhfa' yang rapi dan mudah dibaca pemula.

### 🎓 4. Belajar Tahsin & Ensiklopedia Gharib
- **54 Materi Tahsin Lengkap:** Pembelajaran sistematis meliputi Makharijul Huruf, Sifatul Huruf, Ahkamut Tajwid, Ahkamul Mad, hingga Kaidah Waqaf & Ibtida'.
- **Ensiklopedia Ayat Gharib:** Penjelasan mendalam beserta cara membaca ayat-ayat unik dalam riwayat Hafsh 'an 'Ashim (Saktah, Imalah, Isymam, Tashil, Naql).
- **Contoh Ayat Nyata:** Setiap kaidah merujuk langsung pada ayat Al-Qur'an yang ada di dalam database.

### 🤖 5. Tanya AI (On-Device Islamic RAG Companion)
- **Inferensi On-Device:** Model **Google AI Edge LiteRT-LM** berjalan di perangkat. Jika rujukan lokal belum memadai dan pencarian online aktif, hanya teks Quran/Hadist yang dicari melalui provider sumber asli; pertanyaan pencarian dikirim ke provider tersebut.
- **Model yang Didukung:**
  - **Gemma 4 E2B IT** (Google LiteRT-LM)
  - **Qwen 2.5 1.5B Instruct** (LiteRT-LM)
  - **Alif Islamic v4 Base** (Model khusus fiqih & konsultasi agama)
- **Vector Retrieval Lokal (RAG):** Menggunakan **sqlite-vec** dan model embedding **all-MiniLM-L6-v2 ONNX** untuk mencari ayat dan hadits paling relevan dengan akurasi tinggi (BM25 + Cosine Similarity).
- **Batas Waktu Komputasi 5 Menit (Strict Timeout Budget):** Menjamin perangkat terhindar dari *thermal throttling* atau *out-of-memory*, dengan penanganan status `GenerationStatus.TIMEOUT` yang menyelamatkan teks parsial yang sudah terbentuk.
- **Pemrosesan Tipografi Otomatis (`AiResponsePostProcessor`):**
  - Membersihkan artefak model seperti tanda bintang ganda/tiga (`***Heading:***` → `**Heading:**`).
  - Pemisahan baris otomatis sebelum subheading tebal agar struktur jawaban rapi.
  - *Conjunction-aware sentence truncation* memotong kata sambung menggantung (`dan`, `atau`, `karena`, dll.) jika generasi terhenti.
  - Penyeimbangan tanda baca dan penutup delimiter (`**`, `()`, `""`).
- **Material 3 Rich Markdown:** Teks jawaban AI dirender secara visual menggunakan `ChatMarkdownText` tanpa memunculkan karakter mentah (`###`, `**`).
- **Quran/Hadist sebagai Sumber Jawaban:** Fallback otomatis tanpa dialog mencari Quran/Hadist melalui Al Quran Cloud dan Sunnah.com. Artikel, Wikipedia, tafsir terpisah, dan dokumen pengguna tidak menjadi grounding jawaban. Toggle online tetap tersedia. Tanpa rujukan memadai, chatbot menyatakan keterbatasannya; keluaran model diperiksa sebelum tampil dan diganti kutipan sumber bila marker rujukannya tidak valid.

### 🎧 6. Audio Murottal Per Ayat
- **Qari Ternama:** Mishary Rashid Alafasy, Mahmud Khalil Al-Husary, dan Abdurrahman As-Sudais.
- **Download Resumable:** Menggunakan HTTP Range request, verifikasi MD5 checksum otomatis dari katalog [EveryAyah](https://everyayah.com/recitations_ayat.html), dan pemutaran offline melalui background service.

### 📂 7. Penyimpanan SAF (Storage Access Framework)
Penyimpanan model AI, indeks RAG, dan bundle Hadist dialokasikan ke folder pengguna pilihan Anda:
```text
QuranPlus/
├── models/             # File bobot model LLM & ONNX (.litertlm, .onnx)
├── rag/
│   ├── source/hadith/  # Arsip JSON hadist 9 kitab
│   └── index/          # Database vektor sqlite-vec
└── manifests/          # Verifikasi checksum SHA-256
```
Dengan skema ini, aset berukuran besar tidak akan terhapus secara tidak sengaja saat aplikasi diperbarui atau di-reinstall.

---

## 🤖 Model AI yang Dapat Diunduh

Semua model diverifikasi dengan checksum SHA-256 sebelum dapat dijalankan:

| Nama Model | Runtime / Engine | Ukuran | Sumber / Lisensi | Checksum (SHA-256) |
|---|---|---|---|---|
| **Qwen 2.5 1.5B Instruct** | LiteRT-LM | 1.56 GB | [HuggingFace](https://huggingface.co/litert-community/Qwen2.5-1.5B-Instruct) | `98c289e1c43cc592ac535594d5de4bdde449e8dc012ac66909064b6880f8b717` |
| **Alif Islamic v4 Base** | LiteRT-LM | 946 MB | [HuggingFace](https://huggingface.co/ahmedtamseer3/alif-islamic-v4-base) | `79deeca9f2120c08454ccb09f0399b42d4b3146e8d3fdc0bde4cfa2787f2bbaa` |
| **Gemma 4 E2B IT** | LiteRT-LM | 2.58 GB | [HuggingFace](https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm) | `181938105e0eefd105961417e8da75903eacda102c4fce9ce90f50b97139a63c` |
| **all-MiniLM-L6-v2 ONNX** | ONNX Runtime | 23 MB | [HuggingFace](https://huggingface.co/sentence-transformers/all-MiniLM-L6-v2) | `4278337fd0ff3c68bfb6291042cad8ab363e1d9fbc43dcb499fe91c871902474` |

---

## 🛠️ Arsitektur & Teknologi

- **Bahasa:** Kotlin 2.0+ (100% modern Kotlin)
- **UI Toolkit:** Jetpack Compose + Material Design 3 (M3) dengan dukungan Adaptive Layout (Ponsel, Tablet Portrait, dan Tablet Landscape)
- **Arsitektur:** Clean Architecture + MVVM + Modular Pattern
- **Injeksi Dependensi:** Koin DI
- **Database Lokal:** Room Database 2.7+ dengan SQLite FTS5 Full-Text Search
- **Vector Database:** sqlite-vec untuk mobile vector embedding retrieval
- **Asynchronous:** Kotlin Coroutines & Reactive StateFlow
- **Jaringan & Latar Belakang:** Ktor HTTP Client (HTTP Range) & AndroidX WorkManager

---

## 💻 Cara Build dari Source Code

Pastikan Anda telah memasang **Android Studio Ladybug / Koala** atau yang lebih baru dengan **JDK 21** dan **Android SDK 35**. Artefak LiteRT-LM yang dipakai berisi class Java 21; JVM untuk build dan unit test harus mendukungnya:

```powershell
# 1. Clone repositori
git clone https://github.com/Adrian463588/QuranPlus.git
cd QuranPlus

# 2. Compile modul
.\gradlew.bat :shared:compileDebugKotlinAndroid --no-daemon --console=plain
.\gradlew.bat :app:compileDebugKotlin --no-daemon --console=plain

# 3. Jalankan unit test
.\gradlew.bat :app:testDebugUnitTest --no-daemon --console=plain

# 4. Build APK Debug
.\gradlew.bat :app:assembleDebug --no-daemon --console=plain

# 5. Pasang ke perangkat yang terhubung (ADB)
.\gradlew.bat installDebug
```

---

## 📱 Preview Aplikasi di Smartphone & Tablet

Tampilan antarmuka responsif Material 3 yang dioptimalkan untuk perangkat layar compact (smartphone) hingga layar lebar (tablet):

### 📱 Tampilan Smartphone (Samsung Galaxy S20 Ultra)

| Beranda Al-Qur'an | Mushaf & Tajwid Berwarna | Tanya AI (On-Device RAG) |
|:---:|:---:|:---:|
| ![Al-Quran Home](art/mobile-quran-home.png) | ![Al-Quran Reader](art/mobile-quran-reader.png) | ![Tanya AI](art/mobile-tanya-ai.png) |

| Ensiklopedia 9 Kitab Hadist | Dzikir Pagi-Petang & Counter | Pembelajaran Tahsin & Makharij |
|:---:|:---:|:---:|
| ![Hadist 9 Kitab](art/mobile-hadith.png) | ![Dzikir & Hizib](art/mobile-dzikir-hizib.png) | ![Tahsin Detail](art/mobile-tahsin-detail.png) |

| Ensiklopedia Bacaan Gharib | Audio Manager Murottal Offline |
|:---:|:---:|
| ![Gharib](art/mobile-gharib-encyclopedia.png) | ![Audio Manager](art/mobile-audio-manager.png) |

### 🖥️ Tampilan Tablet Layar Lebar (Samsung Galaxy Tab S7)

| Al-Qur'an Home & Navigasi | Reader Tajwid & Terjemahan | Tanya AI (RAG Terverifikasi) |
|:---:|:---:|:---:|
| ![Quran Home Tablet](art/tab-s7-quran-home.png) | ![Reader Tajwid Tablet](art/tab-s7-quran-reader.png) | ![Tanya AI Tablet](art/tab-s7-tanya-ai.png) |

| Ensiklopedia 9 Kitab Hadist | Dzikir, Wirid & Hizib | Menu Tambahan & Pengaturan |
|:---:|:---:|:---:|
| ![Hadist 9 Kitab Tablet](art/tab-s7-hadith-bukhari.png) | ![Dzikir & Hizib Tablet](art/tab-s7-dzikir-hizib.png) | ![Menu More Tablet](art/tab-s7-more-menu.png) |

---

## 📦 Riwayat Rilis & Arsip Versi (Download Links)

Tabel berikut menyediakan tautan unduh langsung (direct download) untuk setiap rilis aplikasi Quran Plus:

| Versi | Status | Sorotan Perubahan Utama | Tautan Unduh Langsung |
|:---:|:---:|---|:---:|
| **v1.0.14** | **Terbaru (Latest)** | Integritas harakat Arab, tajwid & arti 114 nama surah: migrasi font Al-Qur'an, Dzikir & Hizib ke `Noto Naskh Arabic UI` (SIL OFL 1.1) sehingga kasrah di bawah tasydid (`رَبِّهِ`, `نُفَرِّقُ`, `بِرَبِّكُمْ`, `سَيِّئَاتِنَا`, `رَبِّي`, `الْمُتَمَرِّدَةِ`) tampil jelas di bawah huruf dasar, cluster-safe `AnnotatedString` spanning pada `TajwidParser` & `DzikirTajwidFormatter` agar pembentukan huruf Arab bersambung & harakat utuh, guard karakter `'ع'` di dalam kata pada `WaqafParser`, penghapusan tag spurius `[u[رِّ]]` pada Hizib An-Nashr, perbaikan visibilitas teks Dark Mode saat Tajwid OFF & Light Mode (`DzikirCard`, `AyahActionBottomSheet`), golden regression tests `TC-AR-001..006`, serta penambahan arti nama surah bahasa Indonesia untuk seluruh 114 surah. | [📥 Download APK v1.0.14](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.14/app-debug.apk) |
| **v1.0.13** | Arsip | Integritas & restorasi penuh korpus 9 Kitab Hadist (65.716 riwayat & 120.616 rujukan terverifikasi SHA-256): pemulihan `Bukhari 3617`, `Abu Dawud 4000`, `Tirmidzi 3000 & 813`, `Musnad Ahmad 4001 & 4302` dengan perbaikan crosswalk `Ar-Risalah`, kelengkapan 3.367 riwayat `Sunan al-Darimi 2841` beserta atribusi Mauquf di Tanya AI, koreksi terjemahan `Sunan an-Nasa'i 5111/5022` & `5112` via `content-corrections.json`, migrasi non-destruktif Room `v14→v16` + FTS5, serta preservasi posisi gulir layar adaptif saat rotasi. | [📥 Download APK v1.0.13](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.13/app-debug.apk) |
| **v1.0.12** | Arsip | Hardening keamanan aplikasi offline (OWASP MASVS-RESILIENCE): optimasi R8/ProGuard agresif dengan penghapusan logging debug di release, proteksi refleksi Room/Koin/Media3/AI JNI, verifikasi runtime integritas signature SHA-256 APK, pendeteksian anti-debugging & tracer (/proc/self/status TracerPid), deteksi dynamic hooking (Frida/Xposed), dan enkripsi lokal berbasis hardware Android Keystore AES-256-GCM. | [📥 Download APK v1.0.12](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.12/app-debug.apk) |
| **v1.0.11** | Arsip | Pencarian dan kutipan hadis memakai pemetaan isi lintas edisi; Abu Dawud 3837 sesuai riwayat kurma dan mentega. Koreksi Arab/harakat, kutipan Quran, serta tag tajwid palsu. Fallback otomatis menolak nomor yang berbeda; bookmark dan marker tetap memakai identitas arsip. | [📥 Download APK v1.0.11](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.11/app-debug.apk) |
| **v1.0.10** | Arsip | Perbaikan Arab, mad, waqaf dan fallback Quran/Hadist dari v1.0.8–v1.0.9, ditambah label sumber/status yang sesuai: rujukan tidak memadai tidak lagi disebut sebagai model tidak tersedia. | [📥 Download APK v1.0.10](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.10/app-debug.apk) |
| **v1.0.9** | Arsip | Semua perbaikan v1.0.8, ditambah koreksi tag Mad Tabi'i/Mad Lazim pada huruf muqaththa'ah dan tes warna mad. CI memakai JDK 21 sesuai artefak LiteRT-LM. | [📥 Download APK v1.0.9](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.9/app-debug.apk) |
| **v1.0.8** | Arsip | Koreksi tanda mad huruf muqaththa'ah; kutipan Al-Baqarah 1–5 dan Yasin 1–9 mengikuti Mushaf bawaan beserta harakat/waqaf. Latin dipertahankan. Fallback chatbot otomatis khusus Quran/Hadist; perbaikan pembaca HTTP dan parser Hadist; tes regresi dan CI. | [📥 Download APK v1.0.8](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.8/app-debug.apk) |
| **v1.0.7** | Arsip | • **Pemisahan Bookmark Hadist & Al-Qur'an:** Tab terpisah khusus bookmark Hadist dan Al-Qur'an di layar Bookmark, lengkap dengan catatan pengguna, edit, swipe-to-delete, dan navigasi langsung ke hadits.<br>• **Persistensi Bookmark Hadist ke SAF Folder:** Bookmark Hadist otomatis tersimpan dan disinkronkan ke `userdata/hadith_bookmarks.json` di folder SAF pengguna, aman dari kehilangan data saat reinstall aplikasi.<br>• **Pembedaan Konsep Bookmark vs Marker:** Bookmark (🔖) untuk menyimpan/memfavoritkan ayat/hadits dengan catatan dan tersimpan permanen; Marker (📌) untuk menandai titik berhenti membaca sementara dengan kode warna dinamis (hingga 15 marker). | [📥 Download APK v1.0.7](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.7/app-debug.apk) |
| **v1.0.6** | Arsip | • **Multi-Penanda Berhenti Baca (Hingga 15 Marker):** Penanda membaca Al-Qur'an & Hadist fleksibel hingga 15 slot dengan palet warna unik berurutan (#1 Biru Ocean `#0284C7`, #2 Merah Muda `#EC4899`, #3 Orange `#F97316`, dst).<br>• **Pembedaan Ikon Marker & Bookmark:** Ikon penanda baca dibedakan menggunakan PushPin (📌) dan bookmark menggunakan pita bookmark (🔖).<br>• **Persistensi Penuh SAF Folder saat Reinstall:** Auto-sync & restore bookmark dan markers dari `userdata/` di folder SAF tanpa takut hilang saat reinstall.<br>• **Perbaikan History Pencarian:** Kata/frasa pencarian hanya tersimpan saat user submit pencarian secara penuh. | [📥 Download APK v1.0.6](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.6/app-debug.apk) |
| **v1.0.5** | Arsip | • **Sinkronisasi SAF saat Reinstall:** Auto-reload Model AI, Bundle Hadist, Bookmarks & Markers dari folder SAF.<br>• **Penanda Berhenti Baca (Marker):** Fitur penanda khusus tilawah Al-Qur'an & Hadist warna Ocean Light Blue (`#0284C7`), auto-sync ke `userdata/markers.json`.<br>• **Perbaikan History Chips:** Riwayat pencarian hanya tersimpan saat submit / klik hasil (bukan per karakter ketikan). | [📥 Download APK v1.0.5](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.5/QuranPlus-v1.0.5.apk) |
| **v1.0.4** | Draft | • **Tajwid Berwarna Dzikir & Hizib:** Pewarnaan tajwid interaktif pada Al-Ma'tsurat, Ratib Al-Haddad, Ratib Al-Attas, Hizib Bahr, Hizib Nashr, & Hizib Nawawi.<br>• **Pencarian Riwayat dengan Chips:** Filter history interaktif dan multi-reference jump. | APK belum dipublikasikan; gunakan versi terbaru atau arsip publik lainnya. |
| **v1.0.3** | Arsip | • **Murottal Offline Resumable:** Download per-ayat HTTP Range dengan checksum EveryAyah.<br>• **Audio Player Background Service:** Pemutaran audio di latar belakang dengan kontrol notifikasi. | [📥 Download APK v1.0.3](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.3/app-debug.apk) |
| **v1.0.2** | Arsip | • **Ensiklopedia 9 Kitab Hadist Offline:** Impor corpus 38.102 hadist dari arsip zip lokal SAF.<br>• **Integrasi RAG Hadist:** Pengindeksan hadits ke dalam sqlite-vec untuk rujukan AI. | APK belum dipublikasikan |
| **v1.0.1** | Arsip | • **Tanya AI On-Device RAG Companion:** Konsultasi Islam lokal ditenagai Google LiteRT-LM & all-MiniLM-L6-v2 ONNX.<br>• **Safe Guard Budgeting:** Timeout 5 menit anti-throttling dan pemrosesan tipografi cerdas. | APK belum dipublikasikan |
| **v1.0.0** | Arsip | • **Rilis Awal Quran Plus:** Mushaf 30 Juz, Tajwid Kemenag RI, Word-by-Word, Tahsin & Gharib. | [📥 Download APK v1.0.0](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.0/app-debug.apk) |

---

## 📜 Lisensi & Sumber Referensi

1. **Al-Qur'an & Tajwid:** Mengikuti standar mushaf Kementerian Agama Republik Indonesia (Kemenag RI) dan [Quran Foundation API](https://api-docs.quran.com/).
2. **Word-by-Word:** Data bersumber dari [Islamic.app Word API](https://docs.islamic.app/api-reference/words).
3. **Koleksi Hadist:** Bundel terverifikasi SHA-256 menggabungkan [fawazahmed0/hadith-api](https://github.com/fawazahmed0/hadith-api/tree/df57907be35291c91ad6a6691180e22ca9920784) (`Unlicense`, 7 kitab `Sunnah.com`) dan [irsyadulibad/hadits-database](https://github.com/irsyadulibad/hadits-database) (`MIT`, 26.363 riwayat *Musnad Ahmad* & 3.367 riwayat *Sunan Ad-Darimi*) dengan pemetaan lintas edisi (`Sunnah.com`, `Ar-Risalah`, `Al-Alamiyah`), kompatibilitas arsip [gadingnst/hadith-api](https://github.com/gadingnst/hadith-api), serta audit koreksi `content-corrections.json`. Nomor Muslim memakai penomoran Arab beserta rujukan kitab/hadis untuk membedakan varian.
4. **Audio Murottal:** Sumber rekaman audio dan checksum MD5 EveryAyah ([EveryAyah.com](https://everyayah.com/recitations_ayat.html)).
5. **Model AI:** Google Gemma Terms of Use ([ai.google.dev/gemma/terms](https://ai.google.dev/gemma/terms)) dan Apache 2.0 untuk Qwen 2.5 & MiniLM.

---

<div align="center">
<b>Quran Plus — Membaca, Memahami, dan Mengamalkan Al-Qur'an & Sunnah dengan Bimbingan Teknologi Cerdas.</b>
</div>
