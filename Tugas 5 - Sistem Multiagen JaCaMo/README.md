# JaCaMo Getting Started (`my1st_app`)

Implementasi tugas kelompok mata kuliah **Agent & Multiagent Systems** berdasarkan tutorial resmi [JaCaMo Getting Started](https://jacamo-lang.github.io/getting-started) berbasis Java menggunakan framework **JaCaMo 1.3.1** (Jason + CArtAgO + Moise) di **Eclipse IDE**.

---

## 1. Tujuan Project

Membangun aplikasi Multi-Agent System (MAS) sederhana yang menunjukkan perbedaan antara objek pasif (OOP) dan agent otonom dalam satu ekosistem terintegrasi:

1. **Jason (Agent BDI: `alice` & `bob`)**: Mengimplementasikan agent dengan siklus *sense-decide-act* menggunakan *belief*, *goal*, dan *plan* secara eksplisit, serta komunikasi antar-agent lewat pesan.
2. **CArtAgO (Environment: `Counter`)**: Menyediakan *shared artifact* di dalam workspace sebagai simulasi resource bersama yang bisa diakses dan dipersepsi banyak agent sekaligus.
3. **Moise (Organisation: `o1` & `my_group`)**: Mengatur struktur kelompok dan peran (`role1`, `role2`) agar interaksi antar-agent tidak bergantung pada nama agent secara hardcoded, melainkan berdasarkan peran di organisasi.

---

## 2. Struktur File Utama

| File | Peran |
| :--- | :--- |
| [my1st_app.jcm](my1st_app.jcm) | Konfigurasi utama MAS: inisialisasi agent (`alice`, `bob`), workspace `w`, artifact `c1`, dan organisasi `o1` (`my_group`). |
| [src/agt/alice.asl](src/agt/alice.asl) | Agent `alice` (`role1`): mencari pemegang `role2` untuk mengirim `greeting("hello world")`, serta menaikkan counter lewat `inc_get(1, NewValue)` tiap 1000 ms. |
| [src/agt/bob.asl](src/agt/bob.asl) | Agent `bob` (`role2`): mencetak pesan saat menerima `greeting`, menaikkan counter lewat `inc` tiap 2000 ms, dan bereaksi mencetak nilai tiap `count(X)` berubah. |
| [src/env/example/Counter.java](src/env/example/Counter.java) | Artifact CArtAgO berbahasa Java dengan observable property `count` serta operasi `@OPERATION` `inc()` dan `inc_get()`. |
| [src/org/org.xml](src/org/org.xml) | Spesifikasi organisasi Moise: definisi `group1` (`role1`, `role2`), *scheme*, *mission*, dan *norm*. |
| [build.gradle](build.gradle) | Skrip Gradle Wrapper (Java 21+, plugin `eclipse`, task `run` via `jacamo.infra.JaCaMoLauncher`). |
| [my1st_app.launch](my1st_app.launch) | Konfigurasi Run Java Application untuk Eclipse IDE. |
| [AGENTS.md](AGENTS.md) | Aturan batasan scope project agar tetap sesuai stack JaCaMo + Eclipse. |

---

## 3. Alur Kerja Program

1. **Inisialisasi**: JaCaMo membuat organisasi `o1` dengan grup `my_group` (`group1`), lalu menempatkan `alice` pada `role1` dan `bob` pada `role2`. Secara bersamaan, workspace `w` dibuat dengan artifact `c1: example.Counter(3)` (`count = 3`).
2. **Focus Environment**: Kedua agent melakukan `focus` ke `w.c1`, sehingga perubahan observable property `count` langsung masuk ke *belief base* masing-masing.
3. **Komunikasi Berbasis Role**: `alice` menjalankan goal `!say_hello`, menunggu belief organisasi `play(Ag,role2,_)`, lalu mengirim pesan `greeting("hello world")` ke `Ag` (`bob`). Saat belief `greeting` masuk, `bob` mengeksekusi plan dan mencetak pesan ke console.
4. **Koordinasi Resource Bersama**: `alice` (`inc_get` tiap 1 detik) dan `bob` (`inc` tiap 2 detik) terus menaikkan nilai `Counter`. Setiap perubahan nilai otomatis dipersepsi `bob` melalui event `+count(X)`.

---

## 4. Prasyarat & Cara Menjalankan

### Prasyarat
- **Java 21 atau lebih baru** (project ini telah dibangun dan diuji memakai **JDK 25** di `C:\Program Files\Java\jdk-25`; pastikan tidak menggunakan JDK 8 saat menjalankan Gradle/Eclipse).
- **Eclipse IDE** (dengan dukungan Buildship Gradle bawaan).

### Tutorial Lengkap Menjalankan di Eclipse IDE

1. **Buka Eclipse & Pilih Workspace**:
   - Pada dialog *Eclipse IDE Launcher*, biarkan workspace default (misal `C:\Users\<user>\eclipse-workspace`). Jangan arahkan workspace ke folder repo Git agar tidak tercipta folder `.metadata` di dalam repo.
   - Klik **Launch**.
   - Jika muncul dialog *Microsoft Defender Exclusion Check*, pilih `Exclude Eclipse IDE...` (startup/build lebih cepat) atau `Keep Eclipse IDE...` / **Cancel** lalu **Proceed**.
2. **Atur JDK 21+ di Eclipse**:
   - Tutup tab **Welcome**.
   - Buka `Window > Preferences > Java > Installed JREs`, pastikan JDK 21+ (misal `C:\Program Files\Java\jdk-25`) sudah ditambahkan dan dicentang (bukan JDK 8).
   - Buka `Java > Installed JREs > Execution Environments`, pilih `JavaSE-21`, lalu centang JDK 21+ tersebut > **Apply and Close**.
3. **Import Project Gradle (Buildship)**:
   - Pilih `File > Import... > Gradle > Existing Gradle Project` > klik **Next** (2x).
   - Pada **Project root directory**, klik **Browse...** lalu pilih folder `Tugas 5 - Sistem Multiagen JaCaMo` > **Next**.
   - Pada halaman *Import Options*, centang **Override workspace settings** dan isi **Java home** dengan folder JDK 21+ (contoh: `C:\Program Files\Java\jdk-25`), lalu klik **Finish**.
   - Tunggu proses sinkronisasi Gradle selesai (hingga di tab **Problems** tidak ada error pada `my1st_app`).
   - *(Opsional)* Jika muncul popup `'Auto share git projects' has encountered a problem`, klik **OK** saja (tidak mengganggu build/run). Untuk mematikannya permanen: `Window > Preferences > Version Control (Team) > Git > Projects` > hilangkan centang **Automatically share projects located in a Git repository**.
4. **Jalankan Aplikasi (`my1st_app`)**:
   - Buka tab **Gradle Tasks** (jika belum terlihat: `Window > Show View > Other... > Gradle > Gradle Tasks`).
   - Expand `my1st_app > jacamo`, lalu klik 2x pada task **`run`**.
   - *(Alternatif via Java Launcher)*: jalankan `.\gradlew.bat eclipse` sekali di terminal untuk membuat `.project`/`.classpath` lokal, lalu di Eclipse klik kanan `my1st_app.launch` > `Run As > my1st_app`.
5. **Pantau Hasil & Hentikan Aplikasi**:
   - Buka tab **Console** di panel bawah Eclipse untuk melihat log `[Moise]`, `[Cartago]`, `[alice]`, dan `[bob]`.
   - Salin URL Web Inspector yang muncul di baris awal Console (Mind Inspector, CArtAgO, Moise) lalu buka di browser selama aplikasi masih berjalan.
   - Untuk menghentikan aplikasi, klik tombol **Terminate** (ikon kotak merah) di toolbar panel **Console** Eclipse.

### Menjalankan lewat Terminal (PowerShell)
Dari direktori `Tugas 5 - Sistem Multiagen JaCaMo`:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat -q --console=plain
```

Tekan `Ctrl+C` untuk menghentikan eksekusi.

---

## 5. Hasil Pengujian & Observasi

Aplikasi berhasil dikompilasi (`.\gradlew.bat classes`) dan dijalankan melalui Eclipse IDE (`Gradle Tasks > run`, Gradle `9.7.1`, `JDK 25`).

### A. Output Console
Saat dijalankan, sistem memulai 3 HTTP server inspector dan menampilkan interaksi kedua agent:

```text
[Moise] OrgBoard o1 created.
[Moise] group created: my_group: group1 using artifact ora4mas.nopl.GroupBoard
[Cartago] Workspace w created.
[Cartago] artifact c1: example.Counter(3) at w created.
...
[alice] I've got the unique value of 5
[bob] counter = 3
[bob] counter = 4
[bob] counter = 5
[bob] I received hello world from alice
[alice] I've got the unique value of 6
[bob] counter = 6
```

Counter terus bertambah secara sinkron antara `alice` dan `bob` selama aplikasi berjalan.

### B. Output Web Inspector
Saat aplikasi berjalan, state internal MAS terverifikasi melalui 3 antarmuka web bawaan JaCaMo (nomor port menyesuaikan port yang tercetak di baris awal console, contoh `3274`-`3276` atau `3271`-`3273`):

1. **Jason Mind Inspector** (`http://127.0.0.1:3274/`):
   - Menampilkan agent `alice` dan `bob`.
   - Pada inspeksi `alice`, terlihat belief `count(...)`, `focusing(..., c1, "example.Counter", ...)`, `formationStatus(ok)`, `play(alice,role1,my_group)`, `play(bob,role2,my_group)`, serta intention aktif `+!count <- ... .wait(1000); !count`.
2. **CArtAgO Environment Inspector** (`http://127.0.0.1:3275/`):
   - Menampilkan workspace `/main/w` beserta artifact `c1` (`example.Counter`) dengan nilai properti `count` yang diperbarui secara real-time.
3. **Moise Organisation Inspector** (`http://127.0.0.1:3276/`):
   - Menampilkan spesifikasi `my1st_app`, status grup `my_group` (`Formation:ok`), serta daftar pemain peran: `alice plays role1` dan `bob plays role2`.

### C. Catatan Teknis yang Diamati
- Pesan `ERROR guru.nidi.graphviz.service.CommandRunner - Problem finding path for dot.exe` muncul saat halaman grup Moise dibuka karena Graphviz (`dot.exe`) tidak terpasang di sistem; hal ini hanya memengaruhi diagram SVG opsional di web Moise dan tidak mengganggu eksekusi agent.
- Task `testJaCaMo` bawaan `jason-interpreter-3.3.2` mengalami kegagalan di Windows (`Failed to test 'lastSlash(R0)'`) karena utilitas `test_manager.asl` internal Jason mencari pemisah direktori `/`, sedangkan path Windows menggunakan `\`.
