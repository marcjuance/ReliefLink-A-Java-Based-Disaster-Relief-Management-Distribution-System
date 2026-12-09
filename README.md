# ReliefLink: A Java-Based Disaster Relief Management Distribution System

**ReliefLink** is an academic prototype for disaster-relief beneficiary tracking and public ayuda distribution status verification. It is modeled after an official government web portal with a modern **browser look and feel**. Mansilingan, Bacolod City is the default sample location; the active barangay, city, venue, hotline, and purok list can be configured for another location.

---

## ☕ Java Version
- **Java Development Kit (JDK):** Version 17 or later (tested and compatible with JDK 17, JDK 21, and JDK 26)

---

## 💻 Required Software
- **Integrated Development Environment (IDE):**
  - **IntelliJ IDEA** (Community or Ultimate Edition) — *Recommended*
  - **Visual Studio Code** (with Extension Pack for Java)
- **Java Development Kit (JDK):** JDK 17 or higher installed with `JAVA_HOME` configured.

---

## 🏗️ Project Architecture & Package Responsibilities

The codebase follows strict separation of concerns into distinct packages:

| Responsibility | Package / Directory | Classes / Contents | Description |
| :--- | :--- | :--- | :--- |
| **Graphical User Interface & Interaction** | `src/relieflink/gui` | `ReliefLinkApp.java`<br>`NumericField.java` | Java Swing desktop interface designed with browser tabs, URL omnibox, resident status cards, admin dialogs, and claim voucher rendering. |
| **Data Models & Records** | `src/relieflink/model` | `Family.java`<br>`BarangayConfig.java`<br>`Announcement.java`<br>`StatusAction.java`<br>`StatusHistoryEntry.java`<br>`Audit.java` | Core data representations for beneficiaries, location configuration, advisories, status actions, intervention history, and audit events. |
| **Custom Data Structures** | `src/relieflink/datastructures` | `SinglyLinkedList.java`<br>`HashTable.java`<br>`LinearSearch.java`<br>`Stack.java` | Custom computer science data structures implementing linked list storage, O(1) hash table lookup, O(n) sequential linear search, and LIFO stack undo/redo history. |
| **Application & Service Logic** | `src/relieflink/service` | `Store.java`<br>`MasterlistConverter.java` | Central service layer managing business logic, sample resident seeding, CSV/TSV import and CSV export, and status intervention. |
| **Supporting Utilities** | `src/relieflink/util` | `ValidationUtil.java` | Input checking, numeric validation, and boundary verification routines. |
| **Automated Tests** | `test` | `ReliefLinkTest.java` | Unit verification suite covering Linked List, Hash Table, Linear Search, and Stack Undo/Redo operations. |

---

## ⚙️ Setup Instructions

### Setting Up in IntelliJ IDEA:
1. Open **IntelliJ IDEA**.
2. Click **File > Open...** and navigate to:
   ```text
   ./ReliefLink
   ```
3. Set the Project SDK to **JDK 17** or later (**File > Project Structure > Project > SDK**).
4. Verify source folders (**File > Project Structure > Modules**):
   - Mark `src` as **Sources Root** (Blue folder).
   - Mark `test` as **Test Sources Root** (Green folder).
5. Open the project folder in IntelliJ IDEA and set the Project SDK to JDK 17 or later.

### Setting Up in Visual Studio Code:
1. Open **VS Code**.
2. Click **File > Open Folder...** and select `./ReliefLink`.
3. Pre-configured `.vscode/launch.json` and `.vscode/tasks.json` will automatically detect the Java environment.

---

## 🚀 Procedure for Running the Application

### Configuring the Active Barangay
The default sample location is Mansilingan, Bacolod City. Set Java system properties to adapt the app:

```text
-Drelieflink.barangay.name=Sample Barangay
-Drelieflink.city.name=Sample City
-Drelieflink.distribution.venue=Community Gym
-Drelieflink.barangay.hotline=(000) 000-0000
-Drelieflink.barangay.puroks=North,Central,South
-Drelieflink.barangay.defaultPurok=Central
```

`relieflink.barangay.puroks` is a comma-separated list. The built-in resident records remain sample data and are displayed under the configured location.

### Option A: Using the Dedicated Launchers in the "Videos" Directory
Two one-click batch launcher files are located in `C:\Users\user\Videos`:
- **For IntelliJ IDEA:** Double-click `C:\Users\user\Videos\2_Run_ReliefLink_IntelliJ.bat`
- **For Visual Studio Code:** Double-click `C:\Users\user\Videos\1_Run_ReliefLink_VSCode.bat`

### Running Directly in IntelliJ IDEA
1. In the Project Explorer, open `src/relieflink/gui/ReliefLinkApp.java` (or root `Main.java`).
2. Click the green **Run** button (Shift + F10) in the toolbar.
3. The pre-configured run configuration `Run ReliefLink` will compile and launch the application.

### Running in Visual Studio Code
1. Open `Main.java` and click the **Run** CodeLens button above `public static void main` (or press **F5**).
2. Or press **`Ctrl + Shift + B`** to run the default build task.

### Running via Command Line / Terminal
```powershell
cd ./ReliefLink

# Compile all source files
javac -d out -sourcepath src src/Main.java

# Launch the application
java -cp out Main
```

### Running the Test Suite:
```powershell
javac -d out -sourcepath src test/ReliefLinkTest.java
java -cp out ReliefLinkTest
```

---

## 📋 Sample Inputs & Features to Test

### 1. Sample Resident Names to Search (default sample masterlist):
Type any of these resident names into the search bar:
- `Maria Santos` — *Status: Ready for Claim* (Items: Ayuda Food Pack A + Infant Milk)
- `Ramon Dela Cruz` — *Status: Claimed* (Items: Ayuda Food Pack B + Maintenance Medicine)
- `Juanita Reyes` — *Status: Ready for Claim* (Items: Emergency Relief Pack + Sleeping Mat)
- `Eduardo Bautista` — *Status: Scheduled* (Items: Senior Citizen Special Ayuda Pack)
- `Lilibeth Alcantara` — *Status: Ready for Claim* (Items: Family Survival Pack 15kg Rice)
- `Roberto Garcia` — *Status: Pending Verification* (Items: Solo Resident Relief Kit)
- `Benigno Locsin` — *Status: Ready for Claim* (Items: Large Family Calamity Pack 20kg Rice)
- `Gloria Javellana` — *Status: Claimed* (Items: Senior Citizen Ayuda Pack)

### 2. Sample Purok Filters:
Filter the default sample masterlist by these Puroks:
- `Purok Sunflower`, `Purok Riverside`, `Purok Kasilingan`, `Purok Pag-asa`, `Purok Greenhills`, `Purok Bangkal`, `Purok Mahogany`, `Purok Orchids`.

### 3. Importing a CSV / TSV Masterlist:
1. Click the **"📁 Import CSV/TSV"** button on the top toolbar.
2. Select the included sample masterlist file:
   ```text
   ./barangay_mansilingan_masterlist.csv
   ```
3. Click **"⚡ Import & Load Records"**. The system validates the required beneficiary ID, resident name, and member count; skips duplicate IDs and invalid rows; and reports the import counts. The same CSV/TSV data is stored consistently in the Linked List and Hash Table.

### 4. Testing Admin Status Intervention with Undo / Redo:
1. In the Search tab or Masterlist tab, click **"⚙️ Admin: Interfere / Update Status"** on any resident.
2. Change the status from *Scheduled* to *Ready for Claim*, or to *Claimed*.
3. Click **"Apply Status Change"**.
4. Notice the **`↩️ Undo`** button in the top navigation bar updates. Click **Undo** to revert the change, or **`↪️ Redo`** to reapply it!

---

## ⚠️ Current Limitations
- **Data Persistence:** Records and intervention history are maintained in memory during execution. Use CSV import and export to move masterlists between runs.
- **File Formats:** Import supports CSV and TSV text files. Export writes CSV. Native `.xlsx` workbook parsing is not implemented.
- **Barangay Scope:** One active barangay is configured per run; simultaneous multi-barangay management is not implemented.
- **Relational Database:** The project purposely does not utilize an external SQL database (e.g. MySQL, PostgreSQL) to satisfy the computer science course requirement of implementing and demonstrating custom in-memory data structures (Linked List, Hash Table, Linear Search, and Stack).

---

## 👥 Group Members
1. ______________________________
2. ______________________________
3. ______________________________
4. ______________________________
5. ______________________________


## GitHub Notes
- The `.vscode` folder contains shared VS Code launch, task, and Java project settings. It is intentionally included in this repository.
- GitHub displays `.vscode` as a hidden/dot folder, but it is still version-controlled when committed. If Git ignores it locally, run `git add -f .vscode` once.
- Compiled `.class` files and the generated `out/` directory are excluded. They are recreated when you build or run the project.
- Open the **ReliefLink** folder itself in VS Code (File → Open Folder), not the ZIP file or its parent folder.
