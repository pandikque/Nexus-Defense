# NEXUS DEFENSE

Game tower defense 2D berbasis Java Swing dan Java2D dengan penyimpanan profil serta skor menggunakan MySQL melalui JDBC.

## Fitur
- Login profil pemain dan registrasi profil baru.
- Pengelolaan profil: lihat, ubah username, dan hapus profil.
- Arena 2D dengan Pulse Turret, Rocket Launcher, Tesla Tower, dan Ice Tower.
- Tiga tingkat kesulitan: Easy, Normal, dan Hard.
- Game loop berjalan pada thread terpisah; tombol pause dan lanjut.
- Wave musuh, Nexus HP, skor, kredit, dan reward.
- Penyimpanan dan pemuatan progress melalui berkas lokal.
- Riwayat skor dan leaderboard dari MySQL.
- Ekspor leaderboard ke CSV.

## Teknologi
- Java 17 atau lebih baru.
- Java Swing dan Java2D (tanpa game engine eksternal).
- MySQL 8.x.
- JDBC MySQL Connector/J.

## Persiapan database
1. Jalankan MySQL Server.
2. Buka HeidiSQL atau MySQL client.
3. Jalankan seluruh isi `database/nexus_defense.sql`.
4. Periksa konfigurasi koneksi pada `src/database/DatabaseConnection.java`:
   - URL: `jdbc:mysql://localhost:3306/nexus_defense`
   - USER: `root`
   - PASSWORD: sesuaikan dengan konfigurasi MySQL lokal.

## Menjalankan aplikasi di Windows PowerShell
Dari folder utama project:

```powershell
.
un.ps1
```

Jika PowerShell memblokir eksekusi script:

```powershell
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

Atau compile dan jalankan manual:

```powershell
$sources = Get-ChildItem -Path .\src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
javac --release 17 -encoding UTF-8 -cp "lib/*" -d out $sources
java -cp "out;lib/*" Main
```

## Struktur paket
- `controller` — penghubung tampilan dengan logika game.
- `dao` — operasi database profil dan skor.
- `database` — koneksi JDBC.
- `exception` — hierarki exception aplikasi.
- `factory` — pembuatan tower dan enemy.
- `interfaces` — kontrak perilaku objek.
- `manager` — logika wave, ekonomi, collision, dan game.
- `model` — objek domain game.
- `test` — program pengujian manual.
- `util` — penyimpanan dan pemuatan game.
- `view` — antarmuka Swing dan arena Java2D.

## Penyimpanan game
File save dibuat di `saves/nexus-defense.save`. Save menyimpan profil, kredit, skor, tingkat kesulitan, wave, serta posisi dan jenis tower. Saat dilanjutkan, permainan dimulai kembali dari awal wave yang tersimpan; posisi musuh dan timer spawn yang sedang berjalan tidak disimpan.

## Atribusi
Proyek dikembangkan sebagai tugas pembelajaran PBO. Bantuan AI digunakan sebagai pendamping penyusunan dan pemeriksaan kode; pemahaman dan pengujian akhir tetap menjadi tanggung jawab pengembang.
