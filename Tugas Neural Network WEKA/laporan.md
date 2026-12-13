# Laporan Tugas Kelompok: Neural Network dengan WEKA
## Klasifikasi Bunga Iris Menggunakan MultilayerPerceptron

**Mata Kuliah**: Pengembangan Sistem Cerdas  
**Anggota Kelompok**:
- `[Nama Anggota 1] - [NIM]`
- `[Nama Anggota 2] - [NIM]`
- `[Nama Anggota 3] - [NIM]`

---

## 1. Tujuan
1. Membangun model klasifikasi berbasis **Artificial Neural Network (MultilayerPerceptron)** menggunakan library **WEKA 3.8.6** di bahasa Java melalui **Eclipse IDE**.
2. Mengevaluasi kinerja model pada dataset **Iris** dengan metode **10-fold Cross-Validation** dan **Percentage Split 70/30**, serta menguji prediksi langsung pada sampel data uji.
3. Menganalisis pengaruh perubahan arsitektur hidden layer, *learning rate*, dan *epoch* terhadap akurasi, Kappa, dan RMSE.

---

## 2. Dataset
Dataset yang digunakan adalah **Iris** (`data/iris.arff`, 150 data):
- **Jumlah instance**: 150 baris (masing-masing 50 per kelas, seimbang).
- **Atribut input (4 fitur numerik)**: `sepallength`, `sepalwidth`, `petallength`, `petalwidth`.
- **Atribut target (3 kelas)**: `Iris-setosa`, `Iris-versicolor`, `Iris-virginica`.

---

## 3. Rancangan & Implementasi Program
Implementasi ditulis pada [src/nn/WekaNeuralNetApp.java](src/nn/WekaNeuralNetApp.java) menggunakan `weka.classifiers.functions.MultilayerPerceptron` dengan fungsi aktivasi sigmoid, pelatihan *backpropagation*, serta *momentum* `0.2` dan *seed* `0`.

| Komponen / Method | Fungsi |
| :--- | :--- |
| `main` | Memuat `data/iris.arff`, melatih model baseline, menjalankan 10-fold CV, split 70/30, prediksi 5 sampel uji, dan eksperimen 10 konfigurasi parameter. |
| `buildMlp(hiddenLayers, lr, epochs)` | Membangun objek `MultilayerPerceptron` dengan konfigurasi parameter yang diuji (`momentum = 0.2`, `seed = 0`). |
| `evalCrossValidation(mlp, data, folds)` | Menjalankan evaluasi silang 10-fold (`Random(1)`). |

### Parameter Model Baseline
- `hiddenLayers`: `a` (`(atribut + kelas) / 2 = (4 + 3) / 2 = 3` hidden neuron)
- `learningRate`: `0.30`
- `momentum`: `0.20`
- `trainingTime` (epoch): `500`
- Arsitektur jaringan: **4 input -> 3 hidden -> 3 output**.

---

## 4. Hasil Pengujian Model Baseline

### 4.1 Interpretasi Struktur & Bobot Jaringan
Pada model baseline yang dilatih dengan seluruh 150 data (`Sigmoid Node 0..5`):
- **Hidden Node 3** memiliki bobot besar negatif pada `petallength` (`-5.04`) dan `petalwidth` (`-4.92`), serta positif pada `sepalwidth` (`+1.57`).
- **Hidden Node 4** memiliki bobot negatif pada `petallength` (`-4.13`) dan `petalwidth` (`-4.08`), serta positif kuat pada `sepalwidth` (`+3.13`), yang terhubung positif kuat ke **Output Node 0 (`Iris-setosa`)** sebesar `+9.08`.
- **Hidden Node 5** memiliki bobot positif sangat besar pada `petallength` (`+8.40`) dan `petalwidth` (`+9.46`), yang terhubung positif kuat ke **Output Node 2 (`Iris-virginica`)** sebesar `+8.81`.
- **Output Node 1 (`Iris-versicolor`)** menerima bobot negatif besar dari Node 4 (`-9.77`) dan Node 5 (`-8.60`), serta positif dari Node 3 (`+3.90`), sehingga aktif untuk ukuran mahkota menengah.

### 4.2 Evaluasi 10-Fold Cross-Validation

| Metrik | Nilai |
| :--- | :--- |
| Correctly Classified Instances | **146 / 150 (97.3333%)** |
| Incorrectly Classified Instances | 4 / 150 (2.6667%) |
| Kappa statistic | **0.96** |
| Mean absolute error (MAE) | 0.0327 |
| Root mean squared error (RMSE) | 0.1291 |

**Detail Akurasi per Kelas:**

| Kelas | TP Rate | FP Rate | Precision | Recall | F-Measure | ROC Area |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| `Iris-setosa` | 1.000 | 0.000 | 1.000 | 1.000 | 1.000 | 1.000 |
| `Iris-versicolor` | 0.960 | 0.020 | 0.960 | 0.960 | 0.960 | 0.996 |
| `Iris-virginica` | 0.960 | 0.020 | 0.960 | 0.960 | 0.960 | 0.996 |
| **Weighted Avg.** | **0.973** | **0.013** | **0.973** | **0.973** | **0.973** | **0.998** |

**Confusion Matrix (baris = aktual, kolom = prediksi):**

| Aktual \ Prediksi | `Iris-setosa` | `Iris-versicolor` | `Iris-virginica` |
| :--- | :---: | :---: | :---: |
| **`Iris-setosa`** | **50** | 0 | 0 |
| **`Iris-versicolor`** | 0 | **48** | 2 |
| **`Iris-virginica`** | 0 | 2 | **48** |

### 4.3 Evaluasi Percentage Split 70% Train / 30% Test
Data diacak (`seed = 1`), 105 data untuk latih dan 45 data untuk uji:
- **Correctly Classified**: **44 / 45 (97.7778%)**
- **Incorrectly Classified**: 1 / 45 (2.2222%)
- **Kappa statistic**: **0.9666**
- **MAE / RMSE**: `0.0240` / `0.1153`
- **Confusion Matrix**: `Iris-setosa` `14/14`, `Iris-versicolor` `16/16`, `Iris-virginica` `14/15` (1 instance terklasifikasi ke `Iris-versicolor`).

### 4.4 Contoh Prediksi 5 Data Uji

| Data Uji | Kelas Aktual | Prediksi Model | Confidence |
| :---: | :--- | :--- | :---: |
| Uji #1 | `Iris-setosa` | `Iris-setosa` | 94.98% |
| Uji #2 | `Iris-setosa` | `Iris-setosa` | 98.78% |
| Uji #3 | `Iris-versicolor` | `Iris-versicolor` | 98.84% |
| Uji #4 | `Iris-virginica` | `Iris-virginica` | 99.68% |
| Uji #5 | `Iris-versicolor` | `Iris-versicolor` | 98.93% |

---

## 5. Eksperimen Variasi Parameter (10-Fold Cross-Validation)

| No | Hidden Layers | Learning Rate | Epoch | Akurasi | Kappa | RMSE |
| :---: | :--- | :---: | :---: | :---: | :---: | :---: |
| 1 | `0` (tanpa hidden) | 0.30 | 500 | 95.33% | 0.93 | 0.1967 |
| 2 | `2` | 0.30 | 500 | 97.33% | 0.96 | 0.1290 |
| 3 | `a` (= 3) | 0.30 | 500 | 97.33% | 0.96 | 0.1291 |
| 4 | `6` | 0.30 | 500 | 97.33% | 0.96 | 0.1303 |
| 5 | **`10`** | **0.30** | **500** | **98.00%** | **0.97** | **0.1296** |
| 6 | `6,3` (2 hidden layer) | 0.30 | 500 | 96.00% | 0.94 | 0.1457 |
| 7 | `a` | 0.10 | 500 | 96.67% | 0.95 | 0.1338 |
| 8 | `a` | 0.50 | 500 | 97.33% | 0.96 | 0.1357 |
| 9 | `a` | 0.30 | 100 | 96.00% | 0.94 | 0.1304 |
| 10 | `a` | 0.30 | 300 | 97.33% | 0.96 | 0.1251 |

---

## 6. Analisis Hasil
1. **Performa baseline sangat tinggi dan stabil**: 10-fold CV mencapai **97.33%** dengan Kappa **0.96**, menunjukkan klasifikasi jauh di atas tebakan acak.
2. **Fitur mahkota (*petal*) menjadi pembeda dominan**: Bobot terbesar jaringan ada pada `petallength` dan `petalwidth`. Kelas `Iris-setosa` terpisah sempurna (`50/50`), sedangkan seluruh error (`2 + 2`) terjadi antara `Iris-versicolor` dan `Iris-virginica` karena rentang ukuran keduanya beririsan.
3. **10-fold CV lebih representatif daripada single split 70/30**: Split 70/30 memperoleh `97.78%` hanya dari 45 data uji (1 kesalahan bernilai ~2.22%), sedangkan 10-fold CV menguji seluruh 150 data secara bergantian.
4. **Arsitektur 1 hidden layer lebih efektif untuk dataset kecil**: Tanpa hidden layer (`0`), akurasi sudah `95.33%` (RMSE lebih tinggi `0.1967`). Satu hidden layer dengan `10` neuron mencapai puncak **98.00%**, sementara menambah 2 hidden layer (`6,3`) justru menurunkan akurasi menjadi `96.00%` karena kapasitas berlebih pada data 150 baris lebih sulit konvergen optimal.
5. **Sensitivitas Learning Rate dan Epoch moderat**: Learning rate `0.30` dan `0.50` memberi hasil identik (`97.33%`), sedangkan `0.10` sedikit lebih rendah (`96.67%`) pada 500 epoch. Epoch `300` sudah menyamai `500` (`97.33%`, RMSE `0.1251`), sedangkan `100` epoch masih kurang optimal (`96.00%`).

---

## 7. Kesimpulan
- `MultilayerPerceptron` WEKA berhasil mengklasifikasikan dataset Iris dengan akurasi **97.33%** (10-fold CV) dan **97.78%** (split 70/30).
- Atribut `petallength` dan `petalwidth` paling berpengaruh dalam memisahkan ketiga kelas bunga Iris.
- Konfigurasi terbaik pada eksperimen adalah **1 hidden layer dengan 10 neuron, learning rate 0.30, dan 500 epoch** (**98.00%**, Kappa **0.97**).

---

## 8. Dokumentasi Eksekusi
*(Sisipkan tangkapan layar Console Eclipse saat menjalankan `WekaNeuralNetApp.launch` di sini sebelum dikumpulkan.)*
