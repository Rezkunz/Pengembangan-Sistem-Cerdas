# Tugas Kelompok: Yes/No Game

Pengembangan Sistem Cerdas (BBK4EBB3), acuan Oracle Academy *AI with ML in Java* 3-4 **Yes/No Game**
(materi pendukung 3-1 Binary Trees, 3-2 Recursion, 3-3 Tree Traversal).

Kelompok: Reza Dwi Saputra, Ahmad Fathurrohman (102022300218)

## Soal (slide 3-4)

> Komputer menebak apa yang dipikirkan pemain dengan pertanyaan ya/tidak.
> Jika tebakan benar, komputer menang. Jika salah, pemain menang dan program "belajar"
> di mana ia salah. Di awal, komputer hanya tahu satu pertanyaan.
> Semakin banyak orang bermain, program semakin pintar. **Tugas: tulis game ini.**

## Cara menjalankan

Butuh JDK 8 atau lebih baru.

- Windows: klik dua kali `run.bat`
- Linux/Mac: `./run.sh`
- Manual:
  ```
  javac -d bin src/*.java
  java -cp bin YesNoGame
  ```

Pohon yang sudah dipelajari disimpan di folder `data/` (`hewan.ser`, `playsport.ser`, `komputer.ser`),
jadi saat program dibuka lagi komputer masih ingat. Menu 7 mengembalikan pohon ke kondisi awal.

## Struktur kode

| File | Isi |
|---|---|
| `Node.java` | Simpul pohon biner. Simpul internal = pertanyaan (anak *ya* dan *tidak*), daun = tebakan. Method `learn()` mengubah daun yang salah menjadi pertanyaan baru. |
| `YesNoTree.java` | Pohon + operasi rekursif: traversal pre/in/post-order, hitung simpul, hitung daun, tinggi, cari jalur ke jawaban, cetak pohon, simpan/muat `.ser`. |
| `YesNoGame.java` | Program utama: menu, alur permainan, proses belajar, pilihan domain. |

## Cara kerja (untuk presentasi)

1. Mulai dari akar. Selama simpul sekarang adalah pertanyaan, tanya pemain lalu turun ke anak *ya* atau *tidak*.
2. Sampai di daun, komputer menebak: "Apakah jawabannya X?"
3. Benar, komputer menang. Salah, komputer bertanya:
   - apa yang kamu pikirkan (misal *Kucing*),
   - pertanyaan apa yang membedakan Kucing dengan tebakan lama (*Anjing*),
   - jawaban pertanyaan itu untuk Kucing.
4. Daun *Anjing* diganti menjadi simpul pertanyaan baru dengan dua anak: *Kucing* dan *Anjing*.
   Pohon tumbuh satu tingkat di cabang itu, lalu disimpan ke file `.ser`.

Contoh sesi (sama dengan alur di slide):

```
Apakah ia mamalia? (y/n) y
Apakah jawabannya Anjing? (y/n) n
Kamu menang. Saya menyerah.
Apa yang kamu pikirkan? Kucing
Pertanyaan apa yang membedakan Kucing dengan Anjing? Apakah ia bisa memanjat pohon
Untuk Kucing, apa jawaban pertanyaan itu? (y/n) y
...
Apakah ia mamalia? (y/n) y
Apakah ia bisa memanjat pohon? (y/n) y
Apakah jawabannya Kucing? (y/n) y
Saya menang! (3 pertanyaan)
```

Pohon setelah belajar (menu 2):

```
\-- Apakah ia mamalia?
    |-- (ya) Apakah ia bisa memanjat pohon?
    |   |-- (ya) [Kucing]
    |   \-- (tidak) [Anjing]
    \-- (tidak) [Ikan]
```

## Yang kami kembangkan dari demo dosen

1. **Tiga domain pengetahuan**, masing-masing dengan file `.ser` sendiri:
   - *Tebak Hewan*: mulai dari satu pertanyaan, sesuai soal.
   - *Main Olahraga Outdoor*: pohon yes/no yang dibuat manual dari tabel Play Sport (Quinlan, 1986) di slide 3-4.
     Pohon ini cocok dengan ke-14 baris data dan hasilnya sama dengan pohon yang dihasilkan ID3 (lihat tugas Pengujian ID3).
   - *Diagnosis Komputer*: contoh slide "Does your computer start / Is it powering on / Is it plugged in".
2. **Traversal pre-order, in-order, post-order** (materi 3-3), semuanya rekursif (materi 3-2).
3. **Statistik pohon**: jumlah simpul, jumlah pertanyaan, jumlah jawaban, tinggi pohon
   (= jumlah pertanyaan terbanyak sebelum menebak), skor permainan.
4. **Cari jalur**: menampilkan urutan pertanyaan dan jawaban menuju suatu jawaban.
   Dipakai juga saat belajar untuk memberi peringatan jika jawaban yang sama sudah ada di cabang lain.
5. Input fleksibel: `y / ya / yes` dan `n / t / tidak / no`.

## Kelemahan pohon manual (pertanyaan diskusi slide 3-4)

- **Urutan pertanyaan tidak optimal.** Pertanyaan pertama yang diajarkan akan selalu jadi akar,
  walaupun bukan pembeda terbaik. Contoh slide: lebih cepat kalau komputer bertanya "Apakah ia menggonggong?" lebih dulu.
- **Pohon bisa tidak seimbang.** Kalau banyak hewan diajarkan di satu cabang, tinggi pohon bertambah
  dan jumlah pertanyaan untuk menebak jadi banyak (cek di menu Statistik).
- **Bergantung pada jawaban pemain.** Jika pemain salah menjawab, pengetahuan yang salah ikut tersimpan
  (misalnya hewan yang sama muncul di dua cabang).
- **Tidak bisa dari data.** Untuk tabel 1000 baris, membuat pertanyaan satu per satu tidak praktis.

Solusinya adalah membangun pohon secara otomatis dari data dengan memilih pertanyaan yang paling informatif
memakai *information entropy*, yaitu algoritma **ID3** (tugas berikutnya: `../Tugas Pengujian ID3`).
