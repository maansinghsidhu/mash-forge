# MashForge (`com.northfield.mashforge`)

**MashForge** adalah laboratorium kimia air, suhu strike, dan perhitungan ABV refraktometer pembuatan bir rumahan profesional offline-first yang dibangun secara natif untuk Android dalam Kotlin dan Jetpack Compose.

## 🧪 Fitur Utama

- **Kimia Air All-Grain & Pemecah Garam**: Menghitung alkalinitas sisa (RA) menggunakan persamaan Palmer & Mosher (`RA = Alkalinity_CaCO3 - (Ca/3.5 + Mg/7.0)`), memprediksi pH maserasi dari keasaman Lovibond tagihan malt, dan menyeimbangkan rasio ion kalsium, magnesium, natrium, klorida, sulfat, dan bikarbonat.
- **Penambahan Garam & Asam**: Menakar Gypsum ($\text{CaSO}_4$), Kalsium Klorida ($\text{CaCl}_2$), Garam Epsom ($\text{MgSO}_4$), Asam Laktat (88%), dan Asam Fosfat untuk mencapai profil target Burton, Pilsen, atau Munich.
- **Kalkulator Suhu Strike**: Perhitungan suhu biji Palmer yang tepat dengan koreksi massa termal.
- **Kepahitan Tinseth IBU & Warna Morey SRM**: Perkiraan waktu didih hop secara real-time dan spektrum warna malt.
- **Koreksi ABV Refraktometer Sean Terrill**: Atenuasi fermentasi presisi dan ABV akhir dari pembacaan Brix OG dan FG.
- **Pemindai Laporan Air AI (Didukung Gemini 2.5 Flash)**: Mengekstrak ion dari PDF air kota atau foto instan.
- **Sinkronisasi Cloud & Ekspor Spesifikasi PDF**: Sinkronisasi Firestore multi-perangkat dan ekspor PDF lembar spesifikasi Hari Pembuatan bermerek.

## 🔒 Privasi & Arsitektur Offline-First
MashForge berjalan 100% secara lokal di perangkat Anda tanpa SDK iklan pihak ketiga atau pelacak perilaku. Akun Google opsional untuk sinkronisasi cloud Firestore.

## 🛠️ Kontak & Dukungan
- **Pengembang**: Northfield Software LTD (Maani Singh)
- **Alamat Bisnis**: 89 Queens Head Road, Birmingham, UK
- **Email Kontak**: `maanindersinghsidhu@gmail.com`
- **Telepon**: `+447821354276`
- **Kebijakan Privasi**: Lihat [PRIVACY_POLICY.id.md](PRIVACY_POLICY.id.md)
