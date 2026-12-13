# Tugas Kelompok: Yes/No Game (Tebak Hewan)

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
  javac -encoding UTF-8 -d bin src/*.java
  java -cp bin YesNoGame
  ```

- Eclipse: *File > Import > Existing Projects into Workspace*, pilih folder ini,
  lalu klik kanan `YesNoGame.java` > *Run As > Java Application*

Pohon yang sudah dipelajari disimpan di `data/pohon_hewan.ser`, jadi saat program dibuka lagi
komputer masih ingat. Menu 8 mengembalikan pohon ke kondisi awal.

## Pengetahuan awal

Di soal, komputer awalnya hanya tahu satu pertanyaan. Kami mengembangkannya: pohon awal sudah berisi
49 hewan dan 48 pertanyaan, sehingga game langsung bisa dimainkan. Komputer tetap belajar hewan baru
setiap kali tebakannya salah. Pertanyaan pertama memisahkan mamalia dari bukan mamalia, lalu mengerucut:

| Kelompok | Hewan |
|---|---|
| Mamalia | Paus, Lumba-lumba, Kucing, Harimau, Singa, Macan tutul, Anjing, Serigala, Kambing, Sapi, Unta, Kuda, Kelinci, Hamster, Kelelawar, Monyet, Orangutan, Gajah, Jerapah, Zebra, Kanguru, Badak, Rusa |
| Burung/unggas | Burung hantu, Elang, Kakatua, Merpati, Penguin, Bebek, Burung unta, Ayam |
| Ikan | Hiu, Ikan mas, Ikan tuna |
| Amfibi dan reptil | Katak, Kura-kura, Bunglon, Buaya, Cicak, Ular |
| Tanpa tulang belakang | Lebah, Kupu-kupu, Nyamuk, Semut, Kepiting, Gurita, Laba-laba, Siput, Cacing |

## Struktur kode

| File | Isi |
|---|---|
| `Node.java` | Simpul pohon biner. Simpul internal = pertanyaan (anak *ya* dan *tidak*), daun = tebakan. Method `learn()` mengubah daun yang salah menjadi pertanyaan baru. |
| `YesNoTree.java` | Pohon + operasi rekursif: traversal pre/in/post-order, hitung simpul, hitung daun, tinggi, cari jalur ke jawaban, hapus jawaban, cetak pohon, simpan/muat `.ser`. |
| `AnimalKnowledge.java` | Pohon pengetahuan awal: 49 hewan. |
| `YesNoGame.java` | Program utama: menu, alur permainan, proses belajar. |

## Cara kerja (untuk presentasi)

1. Mulai dari akar. Selama simpul sekarang adalah pertanyaan, tanya pemain lalu turun ke anak *ya* atau *tidak*.
2. Sampai di daun, komputer menebak: "Apakah hewannya X?"
3. Benar, komputer menang. Salah, komputer bertanya:
   - hewan apa yang kamu pikirkan (misal *Koala*),
   - pertanyaan apa yang membedakan Koala dengan tebakan lama (*Kanguru*),
   - jawaban pertanyaan itu untuk Koala.
4. Daun *Kanguru* diganti menjadi simpul pertanyaan baru dengan dua anak: *Koala* dan *Kanguru*.
   Pohon tumbuh satu tingkat di cabang itu, lalu disimpan ke file `.ser`.

Contoh sesi belajar:

```
...
Apakah ia membawa anaknya di dalam kantong? (y/n) y
Apakah hewannya Kanguru? (y/n) n
Kamu menang. Saya menyerah.
Hewan apa yang kamu pikirkan? Koala
Pertanyaan ya/tidak apa yang membedakan Koala dengan Kanguru? Apakah ia makan daun eukaliptus
Untuk Koala, apa jawaban pertanyaan itu? (y/n) y
Terima kasih! Sekarang saya tahu tentang Koala.
```

Cabang itu setelah belajar (menu 2):

```
|-- (ya) Apakah ia makan daun eukaliptus?
|   |-- (ya) [Koala]
|   \-- (tidak) [Kanguru]
```

## Yang kami kembangkan dari demo dosen

1. **Pohon awal berisi 49 hewan**, bukan hanya satu pertanyaan.
2. **Traversal pre-order, in-order, post-order** (materi 3-3), semuanya rekursif (materi 3-2).
3. **Statistik pohon**: jumlah simpul, jumlah pertanyaan, jumlah hewan, tinggi pohon
   (= jumlah pertanyaan terbanyak sebelum menebak), skor permainan.
4. **Cari jalur**: menampilkan urutan pertanyaan dan jawaban menuju suatu hewan.
   Dipakai juga saat belajar: hewan yang sudah dikenal tidak ditambahkan dua kali, dan komputer
   menunjukkan jalur yang benar supaya pemain tahu jawaban mana yang tertukar.
5. **Hapus hewan**: hewan dan pertanyaan pembedanya dihapus, lalu cabang saudaranya naik menggantikan.
6. Input fleksibel: `y / ya / yes` dan `n / t / tidak / no`.

## Kelemahan pohon manual (pertanyaan diskusi slide 3-4)

- **Urutan pertanyaan tidak optimal.** Pertanyaan pertama yang diajarkan akan selalu jadi akar,
  walaupun bukan pembeda terbaik. Contoh slide: lebih cepat kalau komputer bertanya "Apakah ia menggonggong?" lebih dulu.
- **Pohon bisa tidak seimbang.** Kalau banyak hewan diajarkan di satu cabang, tinggi pohon bertambah
  dan jumlah pertanyaan untuk menebak jadi banyak (cek di menu Statistik).
- **Bergantung pada jawaban pemain.** Jika pemain salah menjawab, pengetahuan yang salah ikut tersimpan
  (bisa dikoreksi lewat menu Hapus hewan).
- **Tidak bisa dari data.** Untuk tabel 1000 baris, membuat pertanyaan satu per satu tidak praktis.

Solusinya adalah membangun pohon secara otomatis dari data dengan memilih pertanyaan yang paling informatif
memakai *information entropy*, yaitu algoritma **ID3** (tugas berikutnya: `../Tugas 2 - Pengujian ID3`).
