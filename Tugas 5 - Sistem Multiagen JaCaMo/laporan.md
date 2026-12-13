# Laporan Tugas Kelompok: Agent dan Sistem Multiagent
## Aplikasi Multi-Agent System Pakai JaCaMo (`my1st_app`)

**Mata Kuliah**: Pengembangan Sistem Cerdas / Agent & Multiagent Systems  
**Anggota Kelompok**:
- Reza Dwi Saputro (102022300078)
- Ahmad Fathurrohman (102022300218)

---

## 1. Tujuan
1. Bikin aplikasi **Multi-Agent System (MAS)** berbasis Java pakai framework **JaCaMo 1.3.1** di **Eclipse IDE** mengikuti panduan resmi *JaCaMo Getting Started*.
2. Menggabungkan 3 bagian utama MAS dalam satu program: **Jason** (otak agent), **CArtAgO** (lingkungan/resource bersama), dan **Moise** (aturan & peran organisasi).
3. Melihat langsung cara agent bekerja sama, mengirim pesan, dan membaca perubahan lingkungan lewat Console Eclipse dan 3 Web Inspector bawaan JaCaMo.

---

## 2. Tiga Bagian Utama JaCaMo
Berbeda dengan objek Java biasa yang baru jalan kalau dipanggil method-nya, agent di JaCaMo berjalan mandiri dengan siklus *sense-decide-act*:

| Bagian | Teknologi | Dipakai di File Mana |
| :--- | :--- | :--- |
| **Agent** | **Jason** (AgentSpeak, BDI) | `src/agt/alice.asl` dan `src/agt/bob.asl` untuk aturan *belief*, *goal*, dan *plan*. |
| **Environment** | **CArtAgO** (Artifact Java) | `src/env/example/Counter.java` sebagai counter bersama (`c1`) di workspace `w`. |
| **Organisation** | **Moise** (Peran & Grup) | `src/org/org.xml` untuk daftar grup `group1` dan peran `role1`, `role2`. |
| **Konfigurasi Utama** | JaCaMo Launcher | `my1st_app.jcm` untuk menggabungkan agent, artifact, dan organisasinya. |

---

## 3. Alur Program yang Dibangun

### 3.1 Setting Organisasi & Lingkungan (`my1st_app.jcm`)
- **Organisasi `o1`** membaca [src/org/org.xml](src/org/org.xml) lalu membuat grup `my_group` dari `group1`:
  - `alice` memegang `role1` (punya jalur otoritas ke `role2`).
  - `bob` memegang `role2` (punya jalur komunikasi ke `role1`).
- **Workspace `w`** membuat artifact `c1: example.Counter(3)` dengan nilai awal `count = 3`.
- Baik `alice` maupun `bob` sama-sama `focus` ke `w.c1`, jadi tiap nilai `count` berubah, keduanya langsung tahu dan masuk ke *belief* masing-masing.

### 3.2 Tugas Masing-Masing Agent & Artifact
1. **`alice` ([src/agt/alice.asl](src/agt/alice.asl))**:
   - Goal `!say_hello`: menunggu info dari organisasi siapa yang pegang `role2` (`play(Ag,role2,_)`), lalu kirim pesan `.send(Ag,tell,greeting("hello world"))`. Jadi `alice` tidak hardcode nama `bob`.
   - Goal `!count`: panggil operasi `inc_get(1,NewValue)` tiap `1000 ms` lalu print nilai counter barunya.
2. **`bob` ([src/agt/bob.asl](src/agt/bob.asl))**:
   - Plan `+greeting(M)[source(A)]`: kalau dapat pesan dari `alice`, langsung print pesan itu ke console.
   - Goal `!count`: panggil operasi `inc` tiap `2000 ms` buat menaikkan counter.
   - Plan `+count(X)`: tiap nilai `count` berubah (mau yang naikin `alice` atau `bob` sendiri), langsung print `counter = <X>`.
3. **`Counter` ([src/env/example/Counter.java](src/env/example/Counter.java))**:
   - Class Java yang menyimpan angka `count` dan punya dua aksi (`@OPERATION`): `inc()` dan `inc_get(...)`.

---

## 4. Hasil Pengujian
Project dicompile dan dijalankan di **Eclipse IDE** (Gradle `9.7.1`, **JDK 25**) lewat `Gradle Tasks > my1st_app > jacamo > run`.

### 4.1 Hasil di Console
Saat dijalankan, organisasi `o1`, grup `my_group`, workspace `w`, dan counter `c1` langsung aktif, lalu `alice` dan `bob` saling interaksi:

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

Nilai counter terus naik barengan antara `alice` dan `bob` selama aplikasi belum dimatikan.

### 4.2 Hasil di 3 Web Inspector
Saat program masih running, isi sistem bisa dicek lewat browser dari port yang muncul di awal Console:

1. **Jason Mind Inspector** (`http://127.0.0.1:3274/`):
   - Menampilkan agent `alice` dan `bob`.
   - Di halaman `alice`, kelihatan belief `count(...)`, `focusing(..., c1, "example.Counter", ...)`, `formationStatus(ok)`, `play(alice,role1,my_group)`, `play(bob,role2,my_group)`, dan intention `+!count <- ... .wait(1000); !count`.
   - Di halaman `bob`, kelihatan belief `greeting("hello world")[source(alice)]` hasil kiriman pesan `alice`.
2. **CArtAgO Environment Inspector** (`http://127.0.0.1:3275/`):
   - Menampilkan workspace `/main/w` dengan artifact `c1` (`example.Counter`) dan angka `count` yang terus berubah real-time.
3. **Moise Organisation Inspector** (`http://127.0.0.1:3276/`):
   - Menampilkan aturan `my1st_app`, status `my_group` (`Formation:ok`), serta `alice plays role1` dan `bob plays role2`.

---

## 5. Pembahasan
1. **Sudah memenuhi 3 sifat agent**:
   - *Pro-active*: `alice` dan `bob` punya target sendiri (`!say_hello`, `!count`).
   - *Reactive*: `bob` langsung merespons pesan masuk (`+greeting`) dan perubahan `count` (`+count(X)`).
   - *Social*: saling berkirim pesan dan berbagi 1 counter bersama.
2. **Fleksibel lewat peran Moise**: Karena `alice` mencari pemegang `role2` (`play(Ag,role2,_)`), kalau nanti `bob` diganti agent lain yang pegang `role2`, kode `alice.asl` tidak perlu diubah sama sekali.
3. **Berbagi resource di CArtAgO**: Semua perubahan angka terpusat di artifact `Counter`, jadi nilai yang dibaca `alice` dan `bob` selalu sinkron.
4. **Catatan teknis saat dijalankan di Windows / JDK 25**:
   - Pesan error `guru.nidi.graphviz.service.CommandRunner` (`dot.exe` tidak ketemu) pas buka web Moise cuma karena Graphviz belum terpasang; tidak bikin aplikasi error dan agent tetap jalan normal.
   - Task `testJaCaMo` bawaan `jason-interpreter-3.3.2` gagal di Windows karena path test internal Jason mencari `/` padahal Windows memakai `\`.

---

## 6. Kesimpulan
- Aplikasi Multi-Agent `my1st_app` berhasil dijalankan pakai **JaCaMo 1.3.1** di **Eclipse IDE** dengan **JDK 25**.
- Ketiga komponen (**Jason**, **CArtAgO**, dan **Moise**) jalan bersamaan sesuai alur: `alice` mencari pemegang `role2` dan menyapa `bob`, lalu keduanya sama-sama mengakses artifact `Counter` yang terpantau di Console maupun 3 Web Inspector.

---

## 7. Dokumentasi Eksekusi
*(Tempel screenshot Console Eclipse dan halaman Web Inspector Mind/CArtAgO/Moise di sini sebelum dikumpulkan.)*
