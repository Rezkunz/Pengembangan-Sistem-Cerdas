# Laporan Tugas Kelompok: Neural Network dengan WEKA
## Klasifikasi Bunga Iris Pakai MultilayerPerceptron

**Mata Kuliah**: Pengembangan Sistem Cerdas  
**Anggota Kelompok**:
- Reza Dwi Saputro (102022300078)
- Ahmad Fathurrohman (102022300218)

---

## 1. Tujuan
1. Bikin program klasifikasi **Neural Network (MultilayerPerceptron)** di Java pakai library **WEKA 3.8.6** lewat **Eclipse IDE**.
2. Menguji performa model ke dataset **Iris** pakai **10-fold Cross-Validation** dan **Percentage Split 70/30**, plus coba tebak langsung beberapa data uji.
3. Melihat pengaruh ubah-ubah jumlah neuron hidden layer, *learning rate*, dan *epoch* terhadap akurasi, Kappa, dan RMSE.

---

## 2. Dataset
Dataset yang dipakai adalah **Iris** (`data/iris.arff`, total 150 data):
- **Jumlah data**: 150 baris (masing-masing jenis bunga 50 data, seimbang).
- **Fitur input (4 angka)**: `sepallength`, `sepalwidth`, `petallength`, `petalwidth`.
- **Target kelas (3 jenis bunga)**: `Iris-setosa`, `Iris-versicolor`, `Iris-virginica`.

---

## 3. Cara Kerja Program
Program ditulis di [src/nn/WekaNeuralNetApp.java](src/nn/WekaNeuralNetApp.java) memakai class `MultilayerPerceptron` dari WEKA (fungsi aktivasi sigmoid, dilatih pakai *backpropagation* dengan *momentum* `0.2` dan *seed* `0`).

| Bagian / Method | Tugasnya |
| :--- | :--- |
| `main` | Baca `data/iris.arff`, latih model awal, jalankan 10-fold CV, split 70/30, coba tebak 5 data uji, dan jalankan 10 eksperimen parameter. |
| `buildMlp(hiddenLayers, lr, epochs)` | Bikin objek `MultilayerPerceptron` sesuai parameter yang dicoba (`momentum = 0.2`, `seed = 0`). |
| `evalCrossValidation(mlp, data, folds)` | Menjalankan pengujian 10-fold cross-validation (`Random(1)`). |

### Setting Model Awal (Baseline)
- `hiddenLayers`: `a` (`(atribut + kelas) / 2 = (4 + 3) / 2 = 3` hidden neuron)
- `learningRate`: `0.30`
- `momentum`: `0.20`
- `trainingTime` (epoch): `500`
- Bentuk jaringannya: **4 input -> 3 hidden -> 3 output**.

---

## 4. Hasil Pengujian Model Awal

### 4.1 Pembacaan Bobot Jaringan
Setelah dilatih pakai 150 data, terlihat neuron mana yang paling aktif:
- **Hidden Node 3**: bobot negatif besar di `petallength` (`-5.04`) dan `petalwidth` (`-4.92`), lalu positif di `sepalwidth` (`+1.57`).
- **Hidden Node 4**: bobot negatif di `petallength` (`-4.13`) dan `petalwidth` (`-4.08`), positif di `sepalwidth` (`+3.13`), dan nyambung kuat ke **Output Node 0 (`Iris-setosa`)** (`+9.08`).
- **Hidden Node 5**: bobot positif besar di `petallength` (`+8.40`) dan `petalwidth` (`+9.46`), dan nyambung kuat ke **Output Node 2 (`Iris-virginica`)** (`+8.81`).
- **Output Node 1 (`Iris-versicolor`)**: dapat bobot negatif dari Node 4 (`-9.77`) dan Node 5 (`-8.60`), serta positif dari Node 3 (`+3.90`), jadi aktif saat ukuran mahkotanya di tengah-tengah.

### 4.2 Hasil 10-Fold Cross-Validation

| Ukuran | Hasil |
| :--- | :--- |
| Tebakan Benar | **146 / 150 (97.3333%)** |
| Tebakan Salah | 4 / 150 (2.6667%) |
| Kappa statistic | **0.96** |
| Mean absolute error (MAE) | 0.0327 |
| Root mean squared error (RMSE) | 0.1291 |

**Detail per Kelas:**

| Kelas | TP Rate | FP Rate | Precision | Recall | F-Measure | ROC Area |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| `Iris-setosa` | 1.000 | 0.000 | 1.000 | 1.000 | 1.000 | 1.000 |
| `Iris-versicolor` | 0.960 | 0.020 | 0.960 | 0.960 | 0.960 | 0.996 |
| `Iris-virginica` | 0.960 | 0.020 | 0.960 | 0.960 | 0.960 | 0.996 |
| **Rata-rata** | **0.973** | **0.013** | **0.973** | **0.973** | **0.973** | **0.998** |

**Confusion Matrix (baris = asli, kolom = tebakan model):**

| Asli \ Tebakan | `Iris-setosa` | `Iris-versicolor` | `Iris-virginica` |
| :--- | :---: | :---: | :---: |
| **`Iris-setosa`** | **50** | 0 | 0 |
| **`Iris-versicolor`** | 0 | **48** | 2 |
| **`Iris-virginica`** | 0 | 2 | **48** |

### 4.3 Hasil Percentage Split 70% Train / 30% Test
Data diacak (`seed = 1`), 105 data untuk belajar dan 45 data untuk tes:
- **Tebakan Benar**: **44 / 45 (97.7778%)**
- **Tebakan Salah**: 1 / 45 (2.2222%)
- **Kappa statistic**: **0.9666**
- **MAE / RMSE**: `0.0240` / `0.1153`
- **Confusion Matrix**: `Iris-setosa` `14/14`, `Iris-versicolor` `16/16`, `Iris-virginica` `14/15` (1 data ketebak `Iris-versicolor`).

### 4.4 Coba Tebak 5 Data Uji

| Data Uji | Jenis Asli | Tebakan Model | Tingkat Yakin |
| :--- | :--- | :--- | :---: |
| Uji #1 | `Iris-setosa` | `Iris-setosa` | 94.98% |
| Uji #2 | `Iris-setosa` | `Iris-setosa` | 98.78% |
| Uji #3 | `Iris-versicolor` | `Iris-versicolor` | 98.84% |
| Uji #4 | `Iris-virginica` | `Iris-virginica` | 99.68% |
| Uji #5 | `Iris-versicolor` | `Iris-versicolor` | 98.93% |

---

## 5. Percobaan Ubah-Ubah Parameter (10-Fold Cross-Validation)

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

## 6. Pembahasan
1. **Akurasinya bagus dan stabil**: Lewat 10-fold CV dapat **97.33%** dengan Kappa **0.96** (jauh di atas tebak asal).
2. **Ukuran petal paling menentukan**: Bobot paling besar ada di `petallength` dan `petalwidth`. `Iris-setosa` gampang ketebak (`50/50`), sedangkan semua salah tebak (`2 + 2`) cuma ketukar antara `Iris-versicolor` dan `Iris-virginica` karena ukuran keduanya memang mirip.
3. **10-fold CV lebih meyakinkan daripada split 70/30**: Split 70/30 dapat `97.78%` karena cuma ngetes 45 data (1 salah langsung turun ~2.22%), sedangkan 10-fold CV menguji semua 150 data bergantian.
4. **Cukup 1 hidden layer**: Tanpa hidden layer (`0`) sudah dapat `95.33%`. Pakai 1 hidden layer isi `10` neuron hasilnya paling tinggi (**98.00%**), sementara pakai 2 hidden layer (`6,3`) malah turun ke `96.00%` karena datanya cuma sedikit (150 baris).
5. **Learning rate & epoch tidak perlu ekstrem**: Learning rate `0.30` dan `0.50` hasilnya sama (`97.33%`), sedangkan `0.10` turun sedikit (`96.67%`). Epoch `300` juga sudah sama bagusnya dengan `500` (`97.33%`, RMSE `0.1251`), sementara `100` epoch masih agak kurang (`96.00%`).

---

## 7. Kesimpulan
- `MultilayerPerceptron` WEKA bisa menebak jenis bunga Iris dengan akurasi **97.33%** (10-fold CV) dan **97.78%** (split 70/30).
- Atribut `petallength` dan `petalwidth` paling berpengaruh dalam membedakan kelas bunga Iris.
- Setting paling oke dari percobaan ini adalah **1 hidden layer isi 10 neuron, learning rate 0.30, dan 500 epoch** (**98.00%**, Kappa **0.97**).

---

## 8. Dokumentasi Eksekusi
*(Tempel screenshot Console Eclipse pas run `WekaNeuralNetApp.launch` di sini sebelum dikumpulkan.)*
