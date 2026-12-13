# Laporan Tugas Kelompok: Agent dan Sistem Multiagent
## Implementasi Multi-Agent System Berbasis JaCaMo (`my1st_app`)

**Mata Kuliah**: Pengembangan Sistem Cerdas / Agent & Multiagent Systems  
**Anggota Kelompok**:
- `[Nama Anggota 1] - [NIM]`
- `[Nama Anggota 2] - [NIM]`
- `[Nama Anggota 3] - [NIM]`

---

## 1. Tujuan
1. Membangun aplikasi **Multi-Agent System (MAS)** berbasis Java menggunakan platform **JaCaMo 1.3.1** di **Eclipse IDE** sesuai panduan resmi *JaCaMo Getting Started*.
2. Mengintegrasikan tiga dimensi pemrograman MAS secara bersamaan: **Jason** (agent otonom BDI), **CArtAgO** (lingkungan & artifact bersama), dan **Moise** (organisasi & peran).
3. Memverifikasi perilaku proaktif, reaktif, dan sosial antar-agent melalui eksekusi console dan 3 Web Inspector bawaan JaCaMo.

---

## 2. Konsep Tiga Dimensi JaCaMo
Berbeda dari objek Java biasa (OOP) yang pasif, agent pada JaCaMo bersifat otonom dengan siklus *sense-decide-act*:

| Dimensi | Framework | Implementasi pada Project |
| :--- | :--- | :--- |
| **Agent** | **Jason** (AgentSpeak, BDI) | `src/agt/alice.asl` dan `src/agt/bob.asl` mengatur *belief*, *goal*, dan *plan*. |
| **Environment** | **CArtAgO** (Artifact Java) | `src/env/example/Counter.java` menyediakan resource bersama (`c1`) di workspace `w`. |
| **Organisation** | **Moise** (Struktur & Peran) | `src/org/org.xml` mendefinisikan `group1` (`role1`, `role2`) yang diinstansiasi sebagai `my_group`. |
| **Konfigurasi MAS** | JaCaMo Launcher | `my1st_app.jcm` menghubungkan agent, focus artifact, dan peran organisasi. |

---

## 3. Rancangan Sistem

### 3.1 Konfigurasi Organisasi & Lingkungan (`my1st_app.jcm`)
- **Organisasi `o1`** menggunakan spesifikasi [src/org/org.xml](src/org/org.xml) membentuk grup `my_group` bertipe `group1`.
  - `alice` memegang `role1` (memiliki authority link ke `role2`).
  - `bob` memegang `role2` (memiliki communication link ke `role1`).
- **Workspace `w`** menampung artifact `c1: example.Counter(3)` dengan nilai observable property awal `count = 3`.
- Kedua agent (`alice` dan `bob`) melakukan `focus: w.c1`, sehingga setiap perubahan `count` otomatis memperbarui belief `count(X)` di pikiran masing-masing.

### 3.2 Perilaku Agent & Artifact
1. **`alice` ([src/agt/alice.asl](src/agt/alice.asl))**:
   - Goal `!say_hello`: menunggu munculnya belief organisasi `play(Ag,role2,_)`, lalu mengirim pesan `.send(Ag,tell,greeting("hello world"))`. Pengiriman berbasis peran (*loose-coupled*), bukan nama agent secara hardcoded.
   - Goal `!count`: memanggil operasi artifact `inc_get(1,NewValue)` setiap `1000 ms` dan mencetak nilai unik yang diperoleh.
2. **`bob` ([src/agt/bob.asl](src/agt/bob.asl))**:
   - Plan `+greeting(M)[source(A)]`: bereaksi saat pesan dari `alice` masuk menjadi belief, lalu mencetak pesan penerimaan.
   - Goal `!count`: memanggil operasi `inc` setiap `2000 ms` untuk menaikkan counter.
   - Plan `+count(X)`: bereaksi otomatis setiap kali nilai `count` berubah (baik oleh `alice` maupun `bob`) dan mencetaknya.
3. **`Counter` ([src/env/example/Counter.java](src/env/example/Counter.java))**:
   - Menyediakan observable property `count` serta dua operasi `@OPERATION`: `inc()` dan `inc_get(int inc, OpFeedbackParam<Integer> newValueArg)`.

---

## 4. Hasil Pengujian & Observasi
Aplikasi dikompilasi dan dijalankan menggunakan **Eclipse IDE** (Buildship Gradle `9.7.1`, **JDK 25**) melalui task `Gradle Tasks > my1st_app > jacamo > run`.

### 4.1 Output Console
Saat dijalankan, sistem membentuk organisasi `o1`, grup `my_group`, workspace `w`, artifact `c1`, lalu menampilkan interaksi kedua agent:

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
[bob] counter = 7
[bob] counter = 8
[alice] I've got the unique value of 8
```

Nilai counter terus bertambah secara sinkron antara `alice` dan `bob` selama aplikasi aktif.

### 4.2 Verifikasi lewat 3 Web Inspector
Selama eksekusi di Eclipse, status internal sistem terverifikasi melalui browser pada port yang tercetak di console:

1. **Jason Mind Inspector** (`http://127.0.0.1:3274/`):
   - Menampilkan daftar agent `alice` dan `bob`.
   - Pada inspeksi `alice`, tercatat belief `count(...)`, `focusing(..., c1, "example.Counter", ...)`, `formationStatus(ok)`, `play(alice,role1,my_group)`, `play(bob,role2,my_group)`, serta intention aktif `+!count <- ... .wait(1000); !count`.
   - Pada inspeksi `bob`, tercatat belief `greeting("hello world")[source(alice)]` hasil kiriman pesan `alice`.
2. **CArtAgO Environment Inspector** (`http://127.0.0.1:3275/`):
   - Menampilkan workspace `/main/w` dengan artifact `c1` (`example.Counter`) dan nilai `count` yang diperbarui secara real-time.
3. **Moise Organisation Inspector** (`http://127.0.0.1:3276/`):
   - Menampilkan spesifikasi `my1st_app`, status grup `my_group` (`Formation:ok`), serta pemain peran `alice plays role1` dan `bob plays role2`.

---

## 5. Analisis
1. **Perilaku agent memenuhi 3 sifat Intelligent Agent**:
   - *Pro-active*: `alice` dan `bob` berinisiatif mengejar goal `!say_hello` dan `!count`.
   - *Reactive*: `bob` merespons stimulus pesan (`+greeting`) dan perubahan persepsi lingkungan (`+count(X)`).
   - *Social*: komunikasi berbasis pesan `tell` dan koordinasi akses shared artifact `Counter`.
2. **Loose coupling lewat organisasi Moise**: Karena `alice` mencari pemegang `role2` melalui belief `play(Ag,role2,_)`, penggantian agent `bob` oleh agent lain dengan peran yang sama tidak memerlukan perubahan kode pada `alice.asl`.
3. **Sinkronisasi resource di CArtAgO**: Operasi `inc` dan `inc_get` pada `Counter` menjaga pembaruan state terpusat di artifact sehingga kedua agent menerima nilai yang konsisten.
4. **Catatan teknis lingkungan Windows/JDK 25**:
   - Pesan error `guru.nidi.graphviz.service.CommandRunner` (`dot.exe` tidak ditemukan) saat membuka halaman Moise hanya memengaruhi rendering diagram SVG opsional dan tidak mengganggu eksekusi MAS.
   - Task `testJaCaMo` bawaan `jason-interpreter-3.3.2` mengalami kegagalan path separator `/` vs `\` pada Windows di `test_manager.asl`.

---

## 6. Kesimpulan
- Sistem Multi-Agent `my1st_app` berhasil diimplementasikan dan dijalankan dengan **JaCaMo 1.3.1** di **Eclipse IDE** menggunakan **JDK 25**.
- Integrasi **Jason**, **CArtAgO**, dan **Moise** bekerja sesuai rancangan: `alice` berhasil menemukan dan menyapa pemegang `role2` (`bob`), serta kedua agent berkoordinasi mengakses artifact `Counter` secara paralel yang teramati baik di Console maupun di ketiga Web Inspector.

---

## 7. Dokumentasi Eksekusi
*(Sisipkan tangkapan layar Console Eclipse dan halaman Web Inspector Mind/CArtAgO/Moise di sini sebelum dikumpulkan.)*
