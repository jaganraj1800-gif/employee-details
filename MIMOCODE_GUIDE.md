# MiMoCode Setup & Usage Guide

MiMoCode is a terminal-native AI coding assistant designed to help developers read/write code, run commands, manage Git, and track tasks with a cross-session persistent memory system.

---

## 1. Installation

### macOS & Linux (Recommended)
Run the official one-liner script in your terminal to download, compile, and configure the path variables automatically:
```bash
curl -fsSL https://mimo.xiaomi.com/install | bash
```

### Windows & NPM Environments
If you are on Windows or prefer installing through Node Package Manager, run (requires Node.js 18+):
```bash
npm install -g @mimo-ai/cli
```

### Verification
Confirm that the installation succeeded by opening a new terminal session and checking the version:
```bash
mimo --version
```

---

## 2. Workspace Setup

1. Open your project folder in VS Code.
2. Launch the integrated terminal in VS Code (`Ctrl + ~` or `Cmd + ~` on macOS).
3. Type `mimo` and press **Enter**.
4. **Safety Check**: On first launch in a folder, you will be prompted to trust the directory:
   - Select **"Yes, I trust this folder"** to grant read, edit, and command execution permissions.

---

## 3. Configuration & Model Providers

On the first launch, the setup wizard will guide you through choosing a model provider:
- **MiMo Auto**: A built-in free-for-limited-time channel (requires zero configuration).
- **Xiaomi MiMo Platform**: Login via OAuth.
- **Claude Code Import**: Migrates existing API key credentials from Claude in one step.
- **Custom Provider**: Add any OpenAI-compatible custom endpoint (e.g. DeepSeek, Kimi, OpenAI) within the UI.

To change your settings at any time while the interface is running, press:
*   `Ctrl + P` (Opens the Interactive Settings menu).

---

## 4. How to Work with MiMoCode

### Keyboard Shortcuts
*   `Tab` — Toggle between the primary Agent modes (Build, Plan, Compose).
*   `Ctrl + P` — Open Settings and Model Configuration.
*   `Ctrl + C` — Stop the agent's active execution or cancel a running subagent.

### Referencing Files (Context Injection)
Type `@` followed by a filename or folder to attach files directly to the chat context:
> **Example**: *`Review @employee-list.html and check the layout alignment`*

### Agent Modes
*   **Build** (`tab` to switch): Full read/write files and terminal command execution permission (use for coding and debugging).
*   **Plan** (`tab` to switch): Read-only exploration mode. Safe for examining unfamiliar code bases without modifying anything.
*   **Compose** (`tab` to switch): Spec-driven development orchestration.

### Slash Commands
Type `/` in the prompt to view active commands:
*   `/goal [condition]` — Set a condition for the task. The agent will keep executing commands and writing code recursively until an independent judge model evaluates that the condition is fully satisfied.
*   `/settings` — Open configuration.
*   `/exit` — Safely close the session.

---

## 5. Cross-Session Persistent Memory

MiMoCode uses a persistent SQLite FTS5 database to retain project context across sessions, creating files in your project directory:
*   `MEMORY.md` — Stores persistent project rules, guidelines, and structural design choices.
*   `checkpoint.md` — Auto-saves structured snapshots of the session state so that you can resume exactly where you left off.
*   `notes.md` — Scratchpad area for temporary information.
