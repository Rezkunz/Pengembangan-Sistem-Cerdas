# AGENTS.md

## Scope
- **Project**: Tugas Kelompok *Pengembangan Sistem Cerdas*: implementasi **Neural Network dengan WEKA** berbasis Java di **Eclipse IDE**.
- **Stack**: Java 21+ (lokal: `C:\Program Files\Java\jdk-25`), WEKA `3.8.6` (`lib/weka.jar`), dataset ARFF (`data/iris.arff`).
- **In-Scope**:
  - Implementasi `src/nn/WekaNeuralNetApp.java` (`MultilayerPerceptron`, 10-fold CV, percentage split, tuning parameter, prediksi sampel).
  - Konfigurasi Eclipse IDE (`.project`, `.classpath`, `WekaNeuralNetApp.launch`).
  - Dokumentasi `README.md` berbasis hasil run nyata.
- **Out-of-Scope** (JANGAN tambah kecuali diminta user):
  - Python / PyTorch / TensorFlow / UI web / GUI Swing kustom.
  - Klaim metrik atau angka yang tidak berasal dari hasil eksekusi nyata.

## Active Rules
1. **Ponytail**: Solusi terkecil yang jalan penuh, YAGNI, nol boilerplate, wajib compile & run setelah edit.
2. **Anti-Slop**: Tanpa em-dash, tanpa buzzword, tanpa angka/klaim palsu.
3. **Java Version**: Eclipse launcher memakai `--add-opens java.base/java.lang=ALL-UNNAMED` agar WEKA jalan mulus di JDK 17/21/25.
