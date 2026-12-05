<div align="center">

<img src="art/banner.png" alt="Quran Plus — Pastel Repository Banner" width="100%" />

# Quran Plus

**Aplikasi Android serba-offline untuk membaca Al-Qur'an 30 Juz, menelusuri 9 Kitab Hadist, mempelajari Tahsin & Gharib, berdzikir harian, serta bertanya kepada Asisten AI Islami langsung di perangkat Anda.**

[![Download APK](https://img.shields.io/badge/Download-APK%20v1.0.15-10b981?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.15/app-debug.apk)
[![Latest Release](https://img.shields.io/github/v/release/Adrian463588/QuranPlus?style=for-the-badge&color=0284c7)](https://github.com/Adrian463588/QuranPlus/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-7f52ff?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack-Compose-4285f4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Min SDK](https://img.shields.io/badge/Android-12%2B%20(API%2032)-orange?style=for-the-badge&logo=android)](https://android.com)

[Pasang APK](#-cara-pasang-di-android-2-menit) • [Fitur Utama](#-fitur-utama) • [Tanya AI Lokal](#-asisten-tanya-ai-lokal) • [Preview Layar](#-preview-layar-di-smartphone--tablet) • [Untuk Developer](#-panduan-developer) • [Riwayat Rilis](#-riwayat-rilis)

**Dibuat oleh:** Adrian Syah Abidin

</div>

---

## 💡 Kenapa Quran Plus?

- **Bekerja Tanpa Internet (Offline-First):** Al-Qur'an, 9 Kitab Hadist, materi Tahsin, bacaan Dzikir & Hizib, hingga asisten AI dapat dijalankan langsung di HP/tablet Anda.
- **Privasi Terjaga:** Tidak ada iklan, tidak ada pelacakan pengguna, dan pencarian online pada Tanya AI bersifat opsional serta bisa dimatikan kapan saja.
- **Data Ibadah Tetap Aman:** Anda dapat menautkan folder pilihan sendiri (*Storage Access Framework*) sehingga file model AI, arsip hadist, bookmark, dan penanda baca tetap aman meski aplikasi dipasang ulang.

---

## ⚡ Cara Pasang di Android (2 Menit)

1. **Unduh APK Terbaru:** **[📥 Download Quran Plus v1.0.15 (`app-debug.apk`)](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.15/app-debug.apk)** *(atau lewat halaman [Releases](https://github.com/Adrian463588/QuranPlus/releases/latest))*.
2. **Buka File APK:** Ketuk file hasil unduhan dari notifikasi browser atau **File Manager**.
3. **Izinkan Instalasi:** Jika Android meminta izin sumber tidak dikenal, pilih **Setelan / Settings** lalu aktifkan **Izinkan dari sumber ini**.
4. **Pasang & Buka:** Ketuk **Pasang / Install** hingga selesai, lalu buka **Quran Plus**.

> **Catatan Update:** Jika sudah pernah memasang versi sebelumnya, langsung instal APK terbaru di atas aplikasi lama (tanpa uninstall) agar bookmark, penanda baca, dan preferensi Anda tetap utuh.

---

## 🌟 Fitur Utama

| Fitur | Ringkasan Manfaat untuk Pengguna |
|---|---|
| 📖 **Al-Qur'an 30 Juz** | 114 Surah lengkap dengan arti nama bahasa Indonesia, 6.236 ayat, 77.429 kata per-kata, tajwid berwarna Kemenag RI, dan pencarian kilat FTS5. |
| 📚 **9 Kitab Hadist** | 65.716 hadist Arab–Indonesia (Kutubus Sittah, Muwatha' Malik, Musnad Ahmad, Sunan Ad-Darimi) dengan nomor edisi `Sunnah.com`, `Ar-Risalah`, dan arsip lokal. |
| 📿 **Dzikir & Hizib** | Al-Ma'tsurat Kubro/Sughro, Ratib Al-Haddad, Ratib Al-Attas, Hizib Bahr, Hizib Nashr, dan Hizib Nawawi beserta tasbih digital. |
| 🎓 **Tahsin & Gharib** | 54 materi Makharij, Sifat Huruf, Tajwid, dan Waqaf beserta ensiklopedia bacaan khusus (Saktah, Imalah, Isymam, Tashil, Naql) lengkap dengan contoh ayat. |
| 🤖 **Tanya AI Lokal** | Asisten Islami berbasis RAG lokal (`LiteRT-LM` + `sqlite-vec`) yang menyertakan tautan langsung ke ayat Al-Qur'an dan hadist rujukan. |
| 🎧 **Murottal Per Ayat** | Pilihan Qari Mishary Alafasy, Al-Husary, dan As-Sudais dengan unduhan resumeable & pemutar latar belakang. |

### 📖 1. Al-Qur'an Al-Karim 30 Juz
- **Lengkap & Nyaman Dibaca:** 114 Surah beserta arti nama surah bahasa Indonesia (standar Kemenag RI), info Makkiyyah/Madaniyyah, Juz, halaman mushaf, dan 15 slot penanda berhenti baca (*Marker*) + *Bookmark* dengan catatan pribadi.
- **Tipografi Arab Jelas:** Menggunakan font `Noto Naskh Arabic UI` dan span tajwid berbasis klaster huruf sehingga harakat seperti tasydid + kasrah tetap tajam dan tidak bergeser, baik dalam mode Tajwid ON maupun OFF, Terang maupun Gelap.
- **Terjemahan Per Ayat & Per Kata:** Tersedia transliterasi Latin, terjemahan Indonesia/Inggris, serta rincian 77.429 unit kata per kata (*Word-by-Word*).

### 📚 2. Ensiklopedia 9 Kitab Hadist
- **65.716 Riwayat & 120.616 Rujukan:** Memuat Shahih Bukhari (7.580), Shahih Muslim (7.360), Sunan Abu Dawud (5.272), Jami' at-Tirmidzi (3.926), Sunan an-Nasa'i (5.679), Sunan Ibnu Majah (4.340), Muwatha' Malik (1.829), Musnad Ahmad (26.363), dan Sunan Ad-Darimi (3.367) dalam satu bundel offline terverifikasi SHA-256.
- **Pencarian Nomor Multi-Edisi & Teks:** Mendukung lompatan nomor lintas edisi (`Sunnah.com`, `Ar-Risalah`, dan `Al-Alamiyah`/arsip lokal) tanpa menukar riwayat yang berbeda secara diam-diam, plus pencarian kata kunci Arab/Indonesia berbasis SQLite FTS5.

### 📿 3. Dzikir, Wirid, Hizib & Tasbih Digital
- Berisi **Al-Ma'tsurat Kubro & Sughro** (Pagi/Petang), **Ratib Al-Haddad**, **Ratib Al-Attas**, **Hizib Bahr**, **Hizib Nashr**, dan **Hizib Nawawi**.
- Dilengkapi pewarnaan tajwid, transliterasi Latin fonetik, keutamaan bacaan, serta penghitung tasbih interaktif (target 1x, 3x, 7x, 10x, 100x) dengan getar haptik.

### 🎓 4. Belajar Tahsin, Panduan Waqaf & Bacaan Gharib
- **54 Materi Tahsin Terstruktur:** Mulai dari Makharijul Huruf, Sifatul Huruf, Hukum Nun & Mim Mati, Hukum Mad, hingga Kaidah Waqaf & Ibtida' disertai kuis latihan interaktif.
- **Ensiklopedia Gharib:** Panduan membaca Saktah, Imalah, Isymam, Tashil, Naql, Sifir Mustadir/Mustatil, Nun Wiqayah, dan Ayat Sajdah yang merujuk langsung pada ayat Al-Qur'an.

---

## 🤖 Asisten Tanya AI Lokal

**Tanya AI** membantu menjawab pertanyaan keislaman langsung dari ponsel menggunakan model bahasa *on-device* (**Google AI Edge LiteRT-LM**) yang dipadukan dengan pencarian vektor lokal (**sqlite-vec** + **all-MiniLM-L6-v2 ONNX**).

- **Berbasis Rujukan Sahih:** Jawaban diprioritaskan dari ayat Al-Qur'an dan 9 Kitab Hadist lokal. Setiap sitasi dapat langsung diketuk untuk membuka ayat atau hadist aslinya.
- **Jujur Saat Data Kurang (*Fail-Closed*):** Jika tidak ada rujukan memadai atau fallback online dimatikan, asisten akan menyatakan keterbatasannya secara eksplisit daripada mengarang jawaban.
- **Ringkas & Aman untuk Perangkat:** Dibatasi batas waktu komputasi 5 menit untuk mencegah panas berlebih (*thermal throttling*) dan dilengkapi perapihan Markdown otomatis.
- **Penyimpanan Folder Aman (SAF):** Model AI (`models/`), arsip hadist (`rag/source/hadith/`), indeks vektor (`rag/index/`), dan checksum (`manifests/`) disimpan di folder pilihan pengguna agar tetap aman saat update aplikasi.

<details>
<summary><b>📋 Daftar Model AI yang Didukung & Verifikasi SHA-256</b></summary>

Semua file model diunduh melalui fitur Download Manager (mendukung jeda/lanjut HTTP Range) dan diverifikasi otomatis dengan SHA-256 sebelum dijalankan:

| Nama Model | Runtime / Engine | Ukuran | Sumber / Lisensi | Checksum (SHA-256) |
|---|---|---|---|---|
| **Alif Islamic v4 Base** | LiteRT-LM | 946 MB | [HuggingFace](https://huggingface.co/ahmedtamseer3/alif-islamic-v4-base) | `79deeca9f2120c08454ccb09f0399b42d4b3146e8d3fdc0bde4cfa2787f2bbaa` |
| **Qwen 2.5 1.5B Instruct** | LiteRT-LM | 1.56 GB | [HuggingFace](https://huggingface.co/litert-community/Qwen2.5-1.5B-Instruct) | `98c289e1c43cc592ac535594d5de4bdde449e8dc012ac66909064b6880f8b717` |
| **Gemma 4 E2B IT** | LiteRT-LM | 2.58 GB | [HuggingFace](https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm) | `181938105e0eefd105961417e8da75903eacda102c4fce9ce90f50b97139a63c` |
| **all-MiniLM-L6-v2 ONNX** | ONNX Runtime | 23 MB | [HuggingFace](https://huggingface.co/sentence-transformers/all-MiniLM-L6-v2) | `4278337fd0ff3c68bfb6291042cad8ab363e1d9fbc43dcb499fe91c871902474` |

</details>

---

## 📱 Preview Layar di Smartphone & Tablet

Antarmuka **Material Design 3** adaptif yang otomatis menyesuaikan tata letak dari layar ponsel (*compact*) hingga tablet layar lebar (*two-pane*).

<details open>
<summary><b>📱 Tampilan Smartphone (Samsung Galaxy S20 Ultra)</b></summary>

| Beranda Al-Qur'an | Mushaf & Tajwid Berwarna | Tanya AI (On-Device RAG) |
|:---:|:---:|:---:|
| ![Al-Quran Home](art/mobile-quran-home.png) | ![Al-Quran Reader](art/mobile-quran-reader.png) | ![Tanya AI](art/mobile-tanya-ai.png) |

| Ensiklopedia 9 Kitab Hadist | Dzikir Pagi-Petang & Counter | Pembelajaran Tahsin & Makharij |
|:---:|:---:|:---:|
| ![Hadist 9 Kitab](art/mobile-hadith.png) | ![Dzikir & Hizib](art/mobile-dzikir-hizib.png) | ![Tahsin Detail](art/mobile-tahsin-detail.png) |

| Ensiklopedia Bacaan Gharib | Audio Manager Murottal Offline |
|:---:|:---:|
| ![Gharib](art/mobile-gharib-encyclopedia.png) | ![Audio Manager](art/mobile-audio-manager.png) |

</details>

<details>
<summary><b>🖥️ Tampilan Tablet Layar Lebar (Samsung Galaxy Tab S7)</b></summary>

| Al-Qur'an Home & Navigasi | Reader Tajwid & Terjemahan | Tanya AI (RAG Terverifikasi) |
|:---:|:---:|:---:|
| ![Quran Home Tablet](art/tab-s7-quran-home.png) | ![Reader Tajwid Tablet](art/tab-s7-quran-reader.png) | ![Tanya AI Tablet](art/tab-s7-tanya-ai.png) |

| Ensiklopedia 9 Kitab Hadist | Dzikir, Wirid & Hizib | Menu Tambahan & Pengaturan |
|:---:|:---:|:---:|
| ![Hadist 9 Kitab Tablet](art/tab-s7-hadith-bukhari.png) | ![Dzikir & Hizib Tablet](art/tab-s7-dzikir-hizib.png) | ![Menu More Tablet](art/tab-s7-more-menu.png) |

</details>

---

## 🛠️ Panduan Developer

### Stack & Arsitektur

| Komponen | Teknologi |
|---|---|
| **Bahasa & UI** | Kotlin 2.0+, Jetpack Compose, Material Design 3 Adaptive |
| **Arsitektur & DI** | Clean Architecture + MVVM, KMM `:shared` + `:app`, Koin DI |
| **Database & Search** | Room 2.7+, SQLite FTS5, `sqlite-vec` |
| **AI & Background** | LiteRT-LM, ONNX Runtime, Coroutines/StateFlow, WorkManager, Ktor/OkHttp |
| **Keamanan Offline** | Hardware Android Keystore (AES-256-GCM), `allowBackup="false"`, `dataExtractionRules`, Verifikasi SHA-256 & R8 Hardening |

### Cara Build & Menjalankan Pengujian

**Prasyarat:** **Android Studio Ladybug / Koala+**, **JDK 21** (dibutuhkan oleh artefak LiteRT-LM), **Android SDK 35**, dan **Python 3** (untuk skrip validasi korpus).

```powershell
# 1. Clone repositori
git clone https://github.com/Adrian463588/QuranPlus.git
cd QuranPlus

# 2. Validasi integritas data korpus Al-Qur'an, Dzikir & Hadist
python scripts/validate_dzikir_corpus.py
python scripts/validate_quran_corpus.py --arabic-integrity
python scripts/validate_quran_corpus.py --surah-meanings-only
python scripts/validate_hadith_numbering.py
python scripts/validate_hadith_corpus.py

# 3. Jalankan unit test (:shared + :app) dan Android Lint
.\gradlew.bat :shared:testDebugUnitTest :app:testDebugUnitTest :app:lintDebug --no-daemon --console=plain

# 4. Build APK Debug atau Release (R8)
.\gradlew.bat :app:assembleDebug :app:assembleRelease --no-daemon --console=plain

# 5. Pasang atau update ke perangkat Android via ADB tanpa menghapus data pengguna
adb install -r -d app/build/outputs/apk/debug/app-debug.apk
```

---

## 📦 Riwayat Rilis

| Versi | Status | Sorotan Perubahan Utama | Tautan Unduh |
|:---:|:---:|---|:---:|
| **v1.0.15** | **Terbaru (Latest)** | Banner & pembaruan dokumentasi `README.md`, tampilan versi aplikasi dinamis (`BuildConfig`) di Layar Pengaturan, cakupan unit test KMM pada modul `:shared` (`SharedDomainTest`), penambahan aturan `data_extraction_rules.xml` untuk proteksi privasi Android 12+, serta perbaikan lint Compose/performa (`ModifierParameter`, `mutableIntStateOf`, pembersihan `ObsoleteSdkInt` & version catalog TOML). | [📥 Download v1.0.15](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.15/app-debug.apk) |
| **v1.0.14** | Arsip | Migrasi font Arab ke `Noto Naskh Arabic UI` (SIL OFL 1.1) agar kasrah di bawah tasydid (`رَبِّهِ`, `نُفَرِّقُ`, `بِرَبِّكُمْ`, `سَيِّئَاتِنَا`, `رَبِّي`, `الْمُتَمَرِّدَةِ`) tampil jelas, cluster-safe `AnnotatedString` spanning pada `TajwidParser` & `DzikirTajwidFormatter`, guard karakter `'ع'` pada `WaqafParser`, perbaikan kontras tema Gelap/Terang, golden regression `TC-AR-001..006`, serta penambahan arti nama surah bahasa Indonesia untuk seluruh 114 surah. | [📥 Download v1.0.14](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.14/app-debug.apk) |
| **v1.0.13** | Arsip | Restorasi penuh 9 Kitab Hadist (65.716 riwayat & 120.616 rujukan SHA-256), pemulihan `Bukhari 3617`, `Abu Dawud 4000`, `Tirmidzi 3000 & 813`, `Musnad Ahmad 4001 & 4302`, `Sunan al-Darimi 2841`, koreksi terjemahan `An-Nasa'i 5111/5022`, Room `v14→v16` + FTS5 non-destruktif, dan preservasi posisi gulir saat rotasi. | [📥 Download v1.0.13](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.13/app-debug.apk) |

<details>
<summary><b>Lihat Arsip Versi Sebelumnya (v1.0.0 – v1.0.12)</b></summary>

| Versi | Status | Sorotan Perubahan Utama | Tautan Unduh |
|:---:|:---:|---|:---:|
| **v1.0.12** | Arsip | Hardening keamanan aplikasi offline (OWASP MASVS-RESILIENCE): R8/ProGuard hardening, verifikasi signature APK SHA-256, deteksi anti-debug/hooking, dan enkripsi Android Keystore AES-256-GCM. | [📥 Download v1.0.12](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.12/app-debug.apk) |
| **v1.0.11** | Arsip | Pemetaan isi hadist lintas edisi (`Abu Dawud 3837` sesuai riwayat kurma dan mentega), perbaikan kutipan Al-Qur'an/harakat, dan penolakan nomor yang berbeda pada fallback. | [📥 Download v1.0.11](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.11/app-debug.apk) |
| **v1.0.10** | Arsip | Perbaikan Arab, mad, waqaf dan pelabelan status sumber rujukan Tanya AI agar lebih transparan. | [📥 Download v1.0.10](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.10/app-debug.apk) |
| **v1.0.9** | Arsip | Koreksi tag Mad Tabi'i/Mad Lazim pada huruf muqaththa'ah, tes warna mad, dan konfigurasi CI JDK 21. | [📥 Download v1.0.9](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.9/app-debug.apk) |
| **v1.0.8** | Arsip | Kutipan Al-Baqarah 1–5 & Yasin 1–9 mengikuti Mushaf bawaan beserta harakat/waqaf serta fallback chatbot khusus Al-Qur'an/Hadist. | [📥 Download v1.0.8](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.8/app-debug.apk) |
| **v1.0.7** | Arsip | Pemisahan tab Bookmark Al-Qur'an & Hadist, sinkronisasi `hadith_bookmarks.json` ke folder SAF, dan pembedaan ikon Bookmark (🔖) vs Marker (📌). | [📥 Download v1.0.7](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.7/app-debug.apk) |
| **v1.0.6** | Arsip | Multi-penanda baca hingga 15 slot warna unik, persistensi SAF saat reinstall, dan penyempurnaan riwayat pencarian. | [📥 Download v1.0.6](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.6/app-debug.apk) |
| **v1.0.5** | Arsip | Auto-reload model AI, bundle Hadist, Bookmark & Marker dari folder SAF serta penanda baca Ocean Blue. | [📥 Download v1.0.5](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.5/QuranPlus-v1.0.5.apk) |
| **v1.0.4** | Draft | Tajwid berwarna Dzikir & Hizib dan filter chips riwayat pencarian. | *APK belum dipublikasikan* |
| **v1.0.3** | Arsip | Pemutar Murottal offline resumeable (HTTP Range + MD5 EveryAyah) dan background notification control. | [📥 Download v1.0.3](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.3/app-debug.apk) |
| **v1.0.2** | Arsip | Impor korpus Hadist offline dari arsip zip SAF dan integrasi vektor ke sqlite-vec. | *APK belum dipublikasikan* |
| **v1.0.1** | Arsip | Asisten Tanya AI On-Device RAG (LiteRT-LM + all-MiniLM-L6-v2 ONNX) dan batas timeout aman. | *APK belum dipublikasikan* |
| **v1.0.0** | Arsip | Rilis awal Quran Plus: Mushaf 30 Juz, Tajwid Kemenag RI, Word-by-Word, Tahsin & Gharib. | [📥 Download v1.0.0](https://github.com/Adrian463588/QuranPlus/releases/download/v1.0.0/app-debug.apk) |

</details>

---

## 📜 Sumber Data & Lisensi

1. **Al-Qur'an & Tajwid:** Standar Mushaf Kementerian Agama Republik Indonesia (Kemenag RI) dan [Quran Foundation API](https://api-docs.quran.com/), dengan font Arab [`Noto Naskh Arabic UI`](app/src/main/res/font/noto_naskh_arabic_ui.ttf) (SIL Open Font License 1.1).
2. **Word-by-Word:** Data unit kata bersumber dari [Islamic.app Word API](https://docs.islamic.app/api-reference/words).
3. **Koleksi 9 Kitab Hadist:** Bundel terverifikasi SHA-256 menggabungkan [fawazahmed0/hadith-api](https://github.com/fawazahmed0/hadith-api/tree/df57907be35291c91ad6a6691180e22ca9920784) (`Unlicense`, 7 kitab `Sunnah.com`) dan [irsyadulibad/hadits-database](https://github.com/irsyadulibad/hadits-database) (`MIT`, 26.363 riwayat *Musnad Ahmad* & 3.367 riwayat *Sunan Ad-Darimi*) beserta pemetaan `Sunnah.com` / `Ar-Risalah` / `Al-Alamiyah` ([gadingnst/hadith-api](https://github.com/gadingnst/hadith-api)) dan registry `content-corrections.json`.
4. **Audio Murottal:** Rekaman audio dan checksum MD5 dari [EveryAyah.com](https://everyayah.com/recitations_ayat.html).
5. **Model AI:** Google Gemma Terms of Use ([ai.google.dev/gemma/terms](https://ai.google.dev/gemma/terms)) serta Apache 2.0 untuk Qwen 2.5 dan MiniLM.

---

<div align="center">
<b>Quran Plus — Membaca, Memahami, dan Mengamalkan Al-Qur'an & Sunnah dengan Tenang dan Offline-First.</b>
</div>
