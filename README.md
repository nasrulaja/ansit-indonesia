<p align="center">
  <img src="design/ansit-icon.svg" width="120" height="120" alt="AnsIt Logo">
</p>

<h1 align="center">AnsIt</h1>

<p align="center"><strong>Asisten menjawab soal berbasis AI untuk Android yang lebih aman</strong></p>

<p align="center">
  <a href="https://ko-fi.com/J1F02AL174"><img src="https://ko-fi.com/img/githubbutton_sm.svg" alt="ko-fi"></a>
</p>

<p align="center">
  <a href="https://ansit.tgwgroup.ltd">Situs resmi</a> ·
  <a href="https://ansit.tgwgroup.ltd/#download">Unduh &amp; pasang</a> ·
  <a href="#mulai-cepat">Panduan penggunaan</a> ·
  <a href="https://github.com/AntiOblivionis/AnsIt">GitHub</a> ·
  <a href="#dukung-proyek">Dukung proyek</a>
</p>

<p align="center">Android 12+ · Root + LSPosed · Lisensi MIT</p>

**Tahan status bar, biarkan AI memahami soal, dan tampilkan jawabannya langsung di layar.**

AnsIt menempatkan anti-deteksi sebagai inti desain: dari pemicu, pemindaian layar, hingga penampilan jawaban, sinyal tambahan yang bisa dikenali aplikasi lain ditekan seminimal mungkin, sehingga tangkapan layar biasa tetap mendapat gambar dasar utuh.

**1.0** menambahkan pemicu cepat lewat URI dan prompt menjawab khusus. Untuk banyak soal, jawaban didahulukan dalam daftar ringkas; pada perangkat HyperOS 4 yang diuji, posisi gulir halaman asli tetap terjaga saat pindah soal. [Catatan rilis dan APK bertanda tangan](https://github.com/AntiOblivionis/AnsIt/releases/tag/1.0)

## Anti-deteksi di sepanjang proses menjawab

- **Pemicu tetap di antarmuka sistem.** Tahan lama hanya dikenali di SystemUI; tidak ada kode penanganan gestur AnsIt yang disuntikkan ke aplikasi target, dan tidak ada jendela sentuh layar penuh baru.
- **Pemindaian layar menghindari antarmuka tangkapan sistem.** Gambar diambil lewat Root, sehingga alat tangkapan layar tidak muncul dan hasilnya tidak ditulis ke galeri.
- **Jawaban tampil terpisah, gambar dasar tetap utuh.** Lapisan jawaban dikecualikan dari tangkapan layar standar, sehingga jawaban tidak ikut terekam dan tidak ada blok warna yang menutupi gambar asli. Pada lingkungan yang telah diverifikasi, gambar dasar yang tertangkap biasa tetap sama saat jawaban ditampilkan maupun disembunyikan.

Pengujian yang ada mencakup tahan lama nyata, pengamatan peristiwa tangkapan layar dan rekaman layar, tangkapan dengan izin biasa, serta pembandingan piksel gambar dasar. [Lihat verifikasi khusus dan cakupan berlakunya →](https://ansit.tgwgroup.ltd/evidence/)

Hasil nyata bergantung pada sistem, ROM, dan cara aplikasi mendeteksi; gunakan sesuai cakupan verifikasi dan pengujian pada perangkat kamu sendiri.

## Menjawab jadi lebih praktis

- **Getaran kecil, lepaskan untuk mulai.** Setelah tahan lama mencapai ambang waktu, akan terasa getaran; lepaskan untuk masuk mode menjawab berturut-turut. Ketuk untuk soal berikutnya (bawaan: tanpa konteks), ketuk dua kali untuk soal berikutnya (bawaan: dengan konteks); tahan lagi untuk keluar. Ketuk dan ketuk dua kali bisa ditukar di pengaturan.
- **Terhubung ke model pilihanmu.** Mendukung endpoint model visual berformat OpenAI; isi sendiri alamat, API Key, dan nama model.
- **Konteks disimpan sesuai kebutuhan.** Ketuk untuk soal berikutnya dan mulai sesi baru; ketuk dua kali untuk membawa tangkapan layar dan jawaban putaran ini ke sesi yang sama; jika konteks penuh akan ada pemberitahuan, ketuk untuk menghapus konteks, tahan untuk keluar.
- **Pindah soal dengan alat cepat.** URI mendukung masuk atau keluar mode menjawab berturut-turut, serta memicu soal berikutnya dengan atau tanpa konteks secara terpisah.
- **Pilih gaya menjawab.** Bawaannya semua jawaban didaftar lebih dulu, jawaban pendek diutamakan sebaris, dan penjelasan ditambahkan sesuai kebutuhan soal. Preferensi menjawab bisa disimpan di layar utama.
- **Cari saat diperlukan.** Opsional terhubung ke pencarian web DeepSeek, dan model akan mencari materi publik sesuai kebutuhan.
- **Menyesuaikan layarmu.** Warna Monet Material 3, dengan pengaturan posisi, ukuran, dan transparansi area jawaban.


## Mulai cepat

### 1. Siapkan perangkat

- Android **12 atau lebih baru**.
- Akses **Root** sudah diperoleh.
- **LSPosed** sudah terpasang dan berfungsi normal.
- Endpoint model yang mendukung input gambar beserta API Key.

Pemicu memakai pintu masuk status bar standar Android dan tidak bergantung pada kelas khusus Xiaomi. Antarmuka sistem tetap berbeda antar ROM, jadi pemasangan yang berhasil belum tentu berarti perangkat sepenuhnya didukung.

### 2. Pasang dan aktifkan

1. [Unduh paket dari situs resmi](https://ansit.tgwgroup.ltd/#download), pasang, lalu buka AnsIt.
2. Izinkan akses Root mengikuti panduan dalam aplikasi.
3. Aktifkan modul di **LSPosed → Modul → AnsIt**.
4. Centang cakupan hanya **Antarmuka Sistem (com.android.systemui)**.
5. Kembali ke AnsIt, **mulai ulang SystemUI** lewat pintu masuk pada panduan, lalu tunggu status bar kembali.

### 3. Hubungkan model

Isi pada「Konfigurasi model」:

| Item | Isi |
| --- | --- |
| Alamat API | Alamat kompatibel OpenAI dari penyedia; mendukung alamat dasar, `/v1`, atau alamat `/chat/completions` lengkap |
| API Key | API Key dari penyedia terkait |
| Nama model | ID model dari penyedia yang mendukung input gambar |

Ketuk **「Uji dan simpan」**; setelah pengujian lolos, AnsIt siap dipakai. Model teks saja tidak dapat menyelesaikan pemindaian layar.

Pengujian mengirim gambar uji dan menghasilkan permintaan API nyata; biaya mengikuti aturan penyedia yang kamu gunakan.

### 4. Mulai menjawab

1. Ketuk **「Mulai」** di AnsIt, lalu tunggu layanan siap.
2. Buka layar yang berisi soal, lalu **tahan di sekitar baterai pada status bar**.
3. Setelah terasa getaran, lepaskan untuk masuk mode menjawab berturut-turut dan tunggu jawaban muncul di layar.
4. **Ketuk baterai**: soal berikutnya tanpa konteks; **ketuk dua kali baterai**: soal berikutnya dengan konteks.
5. Tahan lagi di area yang sama untuk keluar dari mode menjawab berturut-turut. Jika konteks penuh, ketuk untuk menghapus konteks dan lanjut, atau tahan untuk keluar.

Jika tata letak baterai tidak dikenali, **tahan ujung paling kanan status bar**. Pada perangkat tanpa motor getaran, tahan sampai waktu tahan yang diatur lalu lepaskan.

Setelah selesai, ketuk **「Hentikan」** di aplikasi. Menutup halaman pengaturan tidak menghentikan layanan yang sudah berjalan.

### Memicu jawaban lewat URI

Mulai layanan di AnsIt terlebih dahulu, lalu buka URI dari alat pintasan pada layar yang sudah tidak terkunci.

- `ansit://` atau `ansit://trigger`: memindai layar dan masuk mode menjawab berturut-turut; jalankan sekali lagi untuk keluar.
- `ansit://next`: dalam mode menjawab berturut-turut, hapus konteks sebelumnya dan pindah ke soal berikutnya.
- `ansit://next-context`: dalam mode menjawab berturut-turut, pertahankan konteks dan pindah ke soal berikutnya.

Pindah soal harus menunggu jawaban saat ini selesai dibuat. Perilaku kedua tautan pindah soal tidak terpengaruh pengaturan tukar ketuk dan ketuk dua kali.

### Opsional: prompt menjawab khusus

Tambahkan bahasa, format, atau tingkat kedetail penjelasan pada「Prompt menjawab」di layar utama. Contoh: "jawab soal bahasa Inggris dalam bahasa Inggris; untuk soal hitung cukup tambahkan satu baris rumus kunci". Maksimal 1000 karakter; berlaku mulai soal berikutnya setelah disimpan. Kosongkan dan simpan untuk kembali ke bawaan.

### Opsional: aktifkan pencarian web

## Pertanyaan umum

**Menahan baterai tidak ada reaksi?**

Pastikan layanan sudah dimulai, modul LSPosed aktif, dan cakupannya benar, lalu mulai ulang SystemUI sekali lagi. Untuk tata letak baterai khusus, coba tahan ujung paling kanan status bar. Pemicu tidak bekerja saat layar terkunci, layanan berhenti, atau status tidak bisa dipastikan; jika status bar disembunyikan dalam mode layar penuh, tampilkan dulu status bar.

**Ketuk/ketuk dua kali tidak ada reaksi?**

Saat soal sedang diproses, ketuk dan ketuk dua kali akan diabaikan; coba lagi setelah jawaban muncul. Jika konteks penuh, ketuk dua kali hanya menampilkan pemberitahuan; ketuk untuk menghapus konteks dan lanjut, atau keluar dengan tahan lama lalu mulai ulang.

**Apa yang perlu dilakukan setelah memperbarui dengan nama paket sama?**

Buka AnsIt, biarkan aplikasi memeriksa status layanan Root dan modul, lalu mulai ulang SystemUI sekali agar modul baru berlaku. Menimpa APK saja tidak akan mengganti kode lama yang sudah dimuat di SystemUI.

**Ke mana tangkapan layar dikirim?**

Tangkapan layar dan prompt menjawab khusus yang tersimpan dikirim langsung ke endpoint model yang kamu isi; situs resmi AnsIt tidak menjadi perantara. Saat pindah soal dengan konteks, permintaan juga menyertakan tangkapan layar dan jawaban sebelumnya dalam sesi tersebut. Jika pencarian web aktif, kata kunci pencarian dikirim ke DeepSeek. API Key disimpan di direktori privat aplikasi; gunakan endpoint dan lingkungan perangkat yang tepercaya.

**Apakah jawaban AI selalu benar?**

Kejelasan gambar, kondisi soal, dan kemampuan model memengaruhi hasil, jadi periksa kembali untuk hal-hal penting.

Penjelasan lain ada di [panduan penggunaan](https://ansit.tgwgroup.ltd/guide/) dan [penjelasan data](https://ansit.tgwgroup.ltd/privacy/).

## Penulis dan umpan balik

Dikembangkan oleh **[AntiOblivionis](https://github.com/AntiOblivionis)**.

- Halaman pribadi: [id.tgwgroup.ltd](https://id.tgwgroup.ltd)
- Situs proyek: [ansit.tgwgroup.ltd](https://ansit.tgwgroup.ltd)
- Laporan masalah: [GitHub Issues](https://github.com/AntiOblivionis/AnsIt/issues)
- Email: [antioblivionis@gmail.com](mailto:antioblivionis@gmail.com)

Umpan balik kompatibilitas perangkat, saran perbaikan, dan Pull Request sangat diterima. Saat melaporkan masalah, sebutkan versi aplikasi, versi Android/ROM, dan langkah reproduksi, serta samarkan data pribadi dan API Key pada tangkapan layar maupun log.

## Dukung proyek

Jika AnsIt bermanfaat, kamu bisa secara sukarela [mendukung penulis](https://tgwgroup.ltd/2025/10/19/support-me/). Terima kasih atas dukungannya!

## Lisensi

Proyek ini memakai **[Lisensi MIT](LICENSE)**; penggunaan, modifikasi, dan distribusi diizinkan selama pemberitahuan hak cipta dan lisensi dipertahankan. Komponen pihak ketiga mengikuti lisensinya masing-masing.

Copyright © 2026 AntiOblivionis.


Isi API Key platform DeepSeek pada「Pencarian web DeepSeek」, aktifkan **「Izinkan AI mencari sesuai kebutuhan」**, lalu ketuk **「Uji dan simpan」**.

Saat pencarian aktif, model utama harus mendukung input gambar sekaligus pemanggilan alat. Setelah pengujian sesuai petunjuk di layar selesai, model akan mencari ketika memerlukan materi dan tetap bisa menjawab langsung. Menonaktifkan pencarian tetap menyimpan Key agar mudah diaktifkan lagi.
