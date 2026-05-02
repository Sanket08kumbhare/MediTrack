# Setup Instructions — MediTrack

## Step 1: Install JDK 17+

### Windows
1. Download JDK 17+ from https://adoptium.net or https://www.oracle.com/java/
2. Run the installer.
3. Set `JAVA_HOME`:
   - System Properties → Environment Variables → New System Variable
   - Variable: `JAVA_HOME`, Value: `C:\Program Files\Java\jdk-17`
4. Add `%JAVA_HOME%\bin` to the `Path` variable.
5. Verify: open Command Prompt → `java -version`

### macOS
```bash
brew install openjdk@17
echo 'export JAVA_HOME=$(brew --prefix openjdk@17)' >> ~/.zshrc
source ~/.zshrc
java -version
```

### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install openjdk-17-jdk
java -version
```

---

## Step 2: Open in VS Code

1. Install VS Code from https://code.visualstudio.com
2. Install the **Extension Pack for Java** (Microsoft) from the Extensions panel.
3. Open the `meditrack/` folder: `File → Open Folder`.
4. VS Code will auto-detect Java source roots.

---

## Step 3: Compile

Open the integrated terminal (`Ctrl+`` `) and run:

```bash
# From the meditrack/ project root
find src -name "*.java" > sources.txt
javac -d out @sources.txt
```

Or use the VS Code "Run Java" button in `Main.java`.

---

## Step 4: Run

```bash
# Main application (seeds demo data)
java -cp out com.airtribe.meditrack.Main

# Main application loading from CSV
java -cp out com.airtribe.meditrack.Main --loadData

# Manual tests
java -cp out com.airtribe.meditrack.test.TestRunner
```

---

## Step 5: Verify Output

You should see:
```
╔══════════════════════════════════════════════════╗
║   MediTrack — Clinic & Appointment Management    ║
╚══════════════════════════════════════════════════╝
[Constants] Loaded: TAX_RATE=0.18, SENIOR_CUTOFF=60
[IdGenerator] Eager singleton initialised.
```

---

## Troubleshooting

| Issue | Solution |
|---|---|
| `javac: command not found` | JDK not installed or `JAVA_HOME/bin` not in PATH |
| `Error: Could not find or load main class` | Run from `meditrack/` root; check `-cp out` |
| `NoSuchFileException: data/patients.csv` | Run save (option 8) before using `--loadData` |

---

## Data Directory

CSV files are stored in `meditrack/data/` (auto-created on first save).

```
meditrack/
├── data/
│   ├── doctors.csv
│   ├── patients.csv
│   └── appointments.csv
├── out/          ← compiled .class files
└── src/          ← source code
```
