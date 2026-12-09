# 实验四 · 智能家居控制系统

使用 JDK 21 和 Java 标准库。项目源码位于 `src/main/java`，程序入口为 `lab4.app.SmartHomeDemo`。功能分工和验收标准见[四人任务单](./项目设计与四人分工.md)。

## 本地运行

在项目根目录运行 `javac -version` 和 `java -version` 确认版本。Windows 支持以下运行方式。若设置了 `JAVA_HOME`，脚本从该目录选用 JDK，否则使用 PATH 上的 JDK。

```powershell
.\run.ps1
```

macOS 或 Linux 可以直接编译运行。

```sh
mkdir -p build
find src/main/java -name '*.java' > build/sources.txt
javac --release 21 -encoding UTF-8 -d build/classes @build/sources.txt
java -cp build/classes lab4.app.SmartHomeDemo
```

看到「智能家居控制系统 · 开发环境已就绪」即表示入口能正常运行。也可以在 IntelliJ IDEA 中打开项目，将 `src/main/java` 标记为 Sources Root，选用 JDK 21 后运行 `SmartHomeDemo.main`。
