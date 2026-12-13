# Tugas Kelompok: Pengujian ID3

Pengembangan Sistem Cerdas (BBK4EBB3), acuan Oracle Academy *AI with ML in Java*
4-1 Decision Tree Algorithms, 4-2 Information Entropy, 4-3 ID3 Worked Example, **4-4 Create an ID3 Tree**.

Kelompok: Reza Dwi Saputra, Ahmad Fathurrohman (102022300218)

## Soal (slide 4-4)

> Buat solusi untuk algoritma ID3. Anggap semua file berformat CSV, kolom terakhir selalu outcome,
> semua data sudah berupa kelas (kategorikal) dan tidak ada nilai kosong.
> Uji algoritma dengan beberapa file CSV, termasuk data *outdoor sport*.

## Cara menjalankan

Butuh JDK 8 atau lebih baru. Jalankan dari folder ini.

```
javac -d bin src/*.java
java -cp bin Main                                   # uji semua CSV di data/
java -cp bin Main data/play_tennis.csv -v           # tampilkan perhitungan entropy & gain tiap langkah
java -cp bin Main data/play_tennis.csv -test data/play_tennis_test.csv   # uji dengan data baru
java -cp bin Main data/credit_risk.csv -i           # prediksi interaktif
java -cp bin Main fileLain.csv                      # CSV apa saja (header di baris 1, kelas di kolom terakhir)
```

Di Windows bisa pakai `run.bat` (argumen sama, misal `run.bat data\play_tennis.csv -v`).

## Struktur kode

| File | Isi |
|---|---|
| `NodeType.java` | `ROOTNODE`, `BRANCH`, `LEAFNODE` (saran slide 4-4). |
| `Node.java` | Simpul pohon **non-biner**: anak disimpan di `Map<nilai, Node>`, sehingga satu atribut bisa punya 2 cabang atau lebih. Cetak pohon, hitung daun/kedalaman, ubah ke aturan IF-THEN. |
| `Dataset.java` | Baca CSV dan tampilkan tabel. |
| `ID3.java` | Entropy, Information Gain, pembentukan pohon rekursif, klasifikasi. |
| `Main.java` | Program pengujian: akurasi data latih, Leave-One-Out Cross Validation, data uji terpisah, confusion matrix, prediksi interaktif. |

## Algoritma

```
Entropy(S)  = - Σ p_i · log2(p_i)
Gain(S, A)  = Entropy(S) - Σ_v (|S_v| / |S|) · Entropy(S_v)

ID3(data, atribut):
  jika semua data satu kelas        -> daun kelas itu
  jika atribut habis                -> daun kelas mayoritas
  A = atribut dengan Gain terbesar
  untuk tiap nilai v dari A:
      cabang v = ID3(data dengan A = v, atribut tanpa A)
```

Saat prediksi, jika ada nilai atribut yang tidak pernah muncul di data latih,
program memakai kelas mayoritas pada simpul itu.

## Dataset uji

| File | Sumber | Baris | Kelas |
|---|---|---|---|
| `play_tennis.csv` | Tabel *Play Outdoor Sport* di slide 3-4 (Quinlan, 1986) | 14 | Yes / No |
| `credit_risk.csv` | `Credit Risk.csv` yang dibagikan dosen | 14 | high / moderate / low |
| `contact_lenses.csv` | Dataset klasik *Contact Lenses* (UCI ML Repository) | 24 | none / soft / hard |
| `play_tennis_test.csv` | 5 kombinasi cuaca baru, dibuat kelompok untuk uji data baru | 5 | Yes / No |

## Hasil pengujian

### 1. Play Tennis (Outdoor Sport)

Gain di akar: Outlook **0.2467**, Humidity 0.1518, Wind 0.0481, Temperature 0.0292, jadi akar = **Outlook**.
Entropy awal 0.9403 (9 Yes, 5 No).

```
\-- [Outlook]
    |-- Sunny
    |   \-- [Humidity]
    |       |-- High   -> No
    |       \-- Normal -> Yes
    |-- Overcast -> Yes
    \-- Rain
        \-- [Wind]
            |-- Weak   -> Yes
            \-- Strong -> No
```

Pohon ini **sama dengan contoh output di slide 4-4** dan worked example 4-3, jadi implementasi benar.
Temperature tidak dipakai sama sekali karena gain-nya kecil.

### 2. Credit Risk

Gain di akar: Income **0.9663**, Credit History 0.2657, Colleteral 0.2060, Debt 0.0629, jadi akar = **Income**.
Penghasilan $0-15k selalu berisiko *high*. Untuk penghasilan lain, Credit History menjadi pembeda berikutnya.
Atribut Colleteral tidak muncul di pohon. Pohon menghasilkan 8 aturan, kedalaman 3.

### 3. Contact Lenses

Akar = **TearRate** (gain 0.5488). TearRate *reduced* langsung menghasilkan *none* untuk 12 dari 24 data.
Pohon lebih dalam (kedalaman 4, 9 aturan) karena kelas ada 3 dan polanya lebih rumit.

### Ringkasan akurasi

| Dataset | Akurasi data latih | Leave-One-Out CV | Data uji baru |
|---|---|---|---|
| Play Tennis | 100% (14/14) | 78.57% (11/14) | 100% (5/5) |
| Credit Risk | 100% (14/14) | 64.29% (9/14) | - |
| Contact Lenses | 100% (24/24) | 70.83% (17/24) | - |

**Analisis:**
- Akurasi data latih selalu 100% karena ID3 terus membelah sampai setiap daun murni (data tanpa konflik).
  Ini belum membuktikan model bagus, karena model bisa *overfitting*.
- Leave-One-Out CV lebih jujur: setiap baris diuji oleh pohon yang dilatih tanpa baris itu.
  Akurasinya turun ke 64-79% karena datanya sangat sedikit (14-24 baris), sehingga menghapus
  satu baris bisa menghilangkan satu-satunya contoh suatu pola.
- Credit Risk paling rendah karena 3 kelas dengan hanya 14 data, dan kelas *moderate* hanya 3 baris.
- Kelemahan ID3: hanya untuk atribut kategorikal, tanpa pruning sehingga mudah overfitting, dan cenderung memilih
  atribut dengan banyak nilai. Perbaikannya ada di C4.5 (gain ratio, atribut numerik, pruning).

Jalankan `java -cp bin Main` untuk melihat output lengkap (tabel, gain, pohon, aturan IF-THEN, confusion matrix).
