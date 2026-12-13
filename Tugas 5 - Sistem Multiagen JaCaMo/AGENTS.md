# AGENTS.md

## Scope
- **Project**: Tugas Kelompok *Agent & Multiagent Systems*: implementasi **JaCaMo Getting Started** (`https://jacamo-lang.github.io/getting-started`) berbasis Java di **Eclipse IDE**.
- **Stack**: JaCaMo `1.3.1` (Jason BDI + CArtAgO Environment + Moise Organization), Gradle Wrapper, Java 21+ (lokal: `C:\Program Files\Java\jdk-25`).
- **In-Scope**:
  - Konfigurasi MAS (`my1st_app.jcm`), agent `.asl` (`alice.asl`, `bob.asl`), artifact Java (`Counter.java`), organisasi Moise (`org.xml`).
  - Setup Eclipse IDE (`eclipse` Gradle plugin / Buildship import + `.project` / `.classpath` + launcher Java/Gradle).
  - Verifikasi build, run, & log eksekusi nyata.
- **Out-of-Scope** (JANGAN tambah kecuali diminta user):
  - LangGraph / LLM / Python / MQTT / broker eksternal / web UI custom.
  - Abstraksi, wrapper, atau fitur tambahan di luar tutorial JaCaMo Getting Started.

## Active Rules
1. **Ponytail**: Solusi terkecil yang jalan penuh. YAGNI, nol boilerplate, nol file/kelas ekstra yang tidak diminta, wajib test/run setelah edit.
2. **Anti-Slop**: Tanpa em-dash di UI/copy, tanpa klaim/angka palsu, tanpa dead code/UI palsu; laporkan hanya hasil run yang benar-benar diamati.
3. **Java Version**: Selalu jalankan Gradle/Eclipse memakai JDK >= 21 (`C:\Program Files\Java\jdk-25`), bukan JDK 8 default PATH.
