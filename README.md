# 实验四 · 智能家居控制系统

使用 JDK 21 和 Java 标准库。项目源码位于 `src/main/java`，程序入口为 `lab4.app.SmartHomeDemo`。功能分工和验收标准见[四人任务单](./项目设计与四人分工.md)。

## 本地运行

在项目根目录运行 `javac -version` 和 `java -version` 确认版本。Windows 支持以下运行方式。若设置了 `JAVA_HOME`，脚本从该目录选用 JDK，否则使用 PATH 上的 JDK。

```powershell
.\run.ps1
.\run.ps1 -Test
```

macOS 或 Linux 可以直接编译运行。

```sh
mkdir -p build
find src/main/java -name '*.java' > build/sources.txt
javac --release 21 -encoding UTF-8 -d build/classes @build/sources.txt
java -cp build/classes lab4.app.SmartHomeDemo
```

默认演示会依次展示设备注册、日间和观影场景、空调与报警器联动、暂停观影、睡眠和离家场景。`-Test` 会运行 8 组验收检查，每组通过后输出一行 `PASS`。

如需在 macOS 或 Linux 上运行验收，从项目根目录执行。

```sh
mkdir -p build
find src/main/java src/test/java -name '*.java' > build/test-sources.txt
javac --release 21 -encoding UTF-8 -Xlint:all -d build/test-classes @build/test-sources.txt
java -cp build/test-classes lab4.app.SmartHomeTest
```

在 IntelliJ IDEA 中，可以将 `src/main/java` 标为 Sources Root，将 `src/test/java` 标为 Test Sources Root，然后使用 JDK 21 运行相应的入口。

模块关系、UML、验收用例和实测输出见[设计与验收](./docs/设计与验收.md)。
