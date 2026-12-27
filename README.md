# QCPocket SYD — Kalkulator QC & Referensi Toleransi SNI + RKS SR NTT

Aplikasi Android **100% offline** (Kotlin + Jetpack Compose + Material 3, tanpa izin internet) yang mengintegrasikan **6 kalkulator teknis QC lapangan** dengan **database terstruktur 518 halaman RKS & Outline Specification Proyek Pembangunan Sekolah Rakyat Tahap IIIb Provinsi NTT-1** (Sikka, Nagekeo, Sumba Tengah).

UI dibangun mengikuti bahasa visual **Notion Editorial Design System** (deep navy hero band dengan aksen *sticky-note dots & mesh wires*, tombol persegi `8dp` signature purple CTA, kartu pastel *flat hairline* `12dp`, dan dukungan penuh Mode Terang & Gelap dengan status bar adaptif).

## Fitur Utama

1. **6 Modul Kalkulator QC Real-Time (dengan Validasi Otomatis SNI & RKS):**
   - **K1 — Mutu Beton ($K \leftrightarrow f'_c$):** Konversi dua arah + preset mutu SR NTT + *Checker* Uji Silinder (SNI 2847 / RKS Psl 2.5.13) & *Checker* Core Drill (85% / 75% $f'_c$).
   - **K2 — Besi Tulangan & Rasio ($\rho$):** Berat satuan SNI 2052 (P6–D32), kebutuhan batang 12 m, estimasi sampel uji lab, serta validasi rasio tulangan + peringatan **Wajib Coupler Tipe 2** untuk kolom dengan $\rho > 3\%$.
   - **K3 — Volume Beton & Kuota Silinder:** Persegi & Silinder/Bore Pile, konversi truk Ready-Mix ($7\text{ m}^3$) & Carmix ($3,5\text{ m}^3$), estimasi semen/fly ash, serta kuota benda uji wajib (10 silinder/100 $\text{m}^3$ kritis atau 150 $\text{m}^3$ umum).
   - **K4 — Dinding, Plester, Acian & HT:** Bata ringan, *thinbed*, plester instan & konvensional (1:2 kedap air / 1:4 umum + peringatan wajib kolom praktis & kawat ayam $>20\text{ mm}$), plus HT $60\times 60$ + **cadangan 5% wajib Owner**.
   - **K5 — Jalan Kawasan (MDP 2024 & HRS-WC):** Volume padat/gembur LFA B & LFA A, kebutuhan Prime Coat (liter & drum), tonase aspal HRS-WC, kuota uji Sand Cone/Core Drill otomatis, dan *cheat sheet* 7 tahap suhu pemadatan.
   - **K6 — Drainase U-Ditch & Cek Slope Invert:** Jumlah unit U-Ditch/Cover, lebar galian wajib ($+60\text{ cm}$), pasir alas 10 cm, validasi *slope* ($0,5\%\text{--}1,0\%$, deteksi *backwater*), dan batas error optis $E \le \pm 8\sqrt{K}\text{ mm}$.
2. **Referensi SNI vs. RKS Proyek:** 47 modul lintas 5 divisi (*Persiapan, Struktur, Arsitektur, MEP, Kawasan*), **13 Tabel Referensi Teknis**, dan **30 Grup Outline Specification** lengkap dengan koridor merek ber-TKDN.
3. **Matriks 36 Konflik RFI:** Filter *severity* (`HIGH`, `MEDIUM`, `LOW`) & divisi, pelacakan status lokal (*Belum / Diajukan / Clear*), serta salin draf RFI siap kirim ke MK/Perencana.
4. **Kamus 51 Istilah Teknis & Tata Kelola Dokumen:** Penjelasan istilah lapangan (*WCR, HSFG, NDT, PVDF, AFDD, GPON, MDP 2024*, dll.) dan catatan hierarki kontrak.

---

## Cara Upload & Build APK Otomatis di GitHub Actions

1. **Ekstrak ZIP** lalu *upload/push* seluruh isi folder `QCPocket-SYD` ke repositori GitHub baru (pastikan folder `.github/workflows/build-release.yml` ikut terunggah dan branch utama bernama `main`).
2. *(Disarankan untuk update permanen tanpa uninstall)* Tambahkan **4 Repository Secrets** di **Settings → Secrets and variables → Actions**:
   - `KEYSTORE_BASE64`: hasil konversi `base64 -w 0 release.keystore`
   - `KEYSTORE_PASSWORD`: password keystore
   - `KEY_ALIAS`: alias key
   - `KEY_PASSWORD`: password key
   > Jika 4 Secrets belum diisi, workflow tetap otomatis membuat *temporary keystore* agar build tetap berhasil di percobaan pertama.
3. Buka tab **Actions** → pilih **Build Signed APK (QCPocket SYD)** → klik **Run workflow** (atau otomatis jalan saat *push* ke `main`).
4. Setelah selesai (~2–4 menit), unduh APK *signed* langsung di menu **Releases** (`QCPocket-SYD-v1.0.<run>-release.apk`).
