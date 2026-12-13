# Neural Network dengan WEKA (`Tugas 3 - Neural Network WEKA`)

Implementasi tugas kelompok mata kuliah **Pengembangan Sistem Cerdas** untuk klasifikasi menggunakan algoritma **MultilayerPerceptron (MLP)** dari library **WEKA 3.8.6** berbasis Java di **Eclipse IDE**.

---

## 1. Tujuan Project

1. Melatih model **Artificial Neural Network (MultilayerPerceptron)** dengan backpropagation dan momentum menggunakan library WEKA.
2. Mengevaluasi performa klasifikasi pada dataset klasik **Iris** (`150` instance, `4` atribut numerik, `3` kelas) dengan **10-fold Cross-Validation** dan **Percentage Split 70/30**.
3. Membandingkan pengaruh hyperparameter (`hiddenLayers`, `learningRate`, dan `epoch`) serta memverifikasi prediksi pada data uji secara nyata.

---

## 2. Struktur File

| File | Peran |
| :--- | :--- |
| [src/nn/WekaNeuralNetApp.java](src/nn/WekaNeuralNetApp.java) | Program utama Java: load dataset ARFF, training baseline MLP, 10-fold CV, split 70/30, prediksi sampel, dan tabel eksperimen 10 konfigurasi. |
| [data/iris.arff](data/iris.arff) | Dataset Iris (`150` data: `sepallength`, `sepalwidth`, `petallength`, `petalwidth`, `class`). |
| [lib/weka.jar](lib/weka.jar) | Library WEKA `3.8.6`. |
| [WekaNeuralNetApp.launch](WekaNeuralNetApp.launch) | Konfigurasi Run Eclipse dengan VM argument `--add-opens java.base/java.lang=ALL-UNNAMED`. |
| [.project](.project), [.classpath](.classpath) | Konfigurasi project Java Eclipse (`JavaSE-21` + `lib/weka.jar`). |
| [AGENTS.md](AGENTS.md) | Aturan pembatas scope project. |

---

## 3. Cara Menjalankan di Eclipse IDE

1. Buka Eclipse dengan workspace default (misal `C:\Users\<user>\eclipse-workspace`, bukan di dalam folder repo Git).
2. Pastikan JDK 21+ (misal `C:\Program Files\Java\jdk-25`) aktif di `Window > Preferences > Java > Installed JREs` dan dipilih di `Execution Environments > JavaSE-21`.
3. Import project:
   - `File > Import... > General > Existing Projects into Workspace` > **Next**.
   - **Select root directory**: arahkan ke folder `Tugas 3 - Neural Network WEKA` > centang project > **Finish**.
4. Jalankan aplikasi:
   - Klik kanan `WekaNeuralNetApp.launch` > `Run As > WekaNeuralNetApp`.
   - *(Jika menjalankan langsung dari `WekaNeuralNetApp.java > Run As > Java Application` pada JDK 17+, tambahkan VM arguments `--add-opens java.base/java.lang=ALL-UNNAMED` di `Run Configurations > Arguments`.)*
5. Hasil muncul di tab **Console** Eclipse.

### Menjalankan lewat Terminal (PowerShell)
Dari folder `Tugas 3 - Neural Network WEKA`:

```powershell
javac --release 21 -encoding UTF-8 -cp lib\weka.jar -d bin src\nn\WekaNeuralNetApp.java
java --add-opens java.base/java.lang=ALL-UNNAMED -cp "lib\weka.jar;bin" nn.WekaNeuralNetApp
```

---

## 4. Hasil Pengujian Nyata (JDK 25 + WEKA 3.8.6)

### A. Ringkasan Evaluasi Baseline (`Hidden=a`, `LR=0.30`, `Epoch=500`)
- **10-Fold Cross-Validation**:
  - Correctly Classified: **146 / 150 (97.3333%)**
  - Kappa statistic: **0.96**
  - RMSE: **0.1291**
  - Confusion Matrix: `Iris-setosa` `50/50`, `Iris-versicolor` `48/50` (2 salah ke virginica), `Iris-virginica` `48/50` (2 salah ke versicolor).
- **Percentage Split 70% Train / 30% Test (`45` data uji)**:
  - Correctly Classified: **44 / 45 (97.7778%)**
  - Kappa statistic: **0.9666**
  - RMSE: **0.1153**

### B. Contoh Prediksi 5 Data Uji Pertama (Split 70/30)

```text
Uji #1 | Aktual: Iris-setosa      | Prediksi: Iris-setosa      (conf: 94.98%)
Uji #2 | Aktual: Iris-setosa      | Prediksi: Iris-setosa      (conf: 98.78%)
Uji #3 | Aktual: Iris-versicolor  | Prediksi: Iris-versicolor  (conf: 98.84%)
Uji #4 | Aktual: Iris-virginica   | Prediksi: Iris-virginica   (conf: 99.68%)
Uji #5 | Aktual: Iris-versicolor  | Prediksi: Iris-versicolor  (conf: 98.93%)
```

### C. Eksperimen 10 Konfigurasi Parameter (10-Fold CV)

| No | Hidden | LR | Epoch | Akurasi | Kappa | RMSE |
| :---: | :--- | :---: | :---: | :---: | :---: | :---: |
| 1 | `0` | 0.30 | 500 | 95.33% | 0.93 | 0.1967 |
| 2 | `2` | 0.30 | 500 | 97.33% | 0.96 | 0.1290 |
| 3 | `a` | 0.30 | 500 | 97.33% | 0.96 | 0.1291 |
| 4 | `6` | 0.30 | 500 | 97.33% | 0.96 | 0.1303 |
| 5 | `10` | 0.30 | 500 | **98.00%** | **0.97** | 0.1296 |
| 6 | `6,3` | 0.30 | 500 | 96.00% | 0.94 | 0.1457 |
| 7 | `a` | 0.10 | 500 | 96.67% | 0.95 | 0.1338 |
| 8 | `a` | 0.50 | 500 | 97.33% | 0.96 | 0.1357 |
| 9 | `a` | 0.30 | 100 | 96.00% | 0.94 | 0.1304 |
| 10 | `a` | 0.30 | 300 | 97.33% | 0.96 | 0.1251 |

**Konfigurasi terbaik**: `Hidden=10, LR=0.30, Epoch=500` dengan akurasi **98.00%** dan Kappa **0.97**.
