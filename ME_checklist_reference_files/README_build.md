# ME Checklist – Build & Integration Guide

## Files Created

```
ME_Checklist/
└── src/
    └── mechecklist/
        ├── DBConnection.java      ← shared MySQL connection helper
        ├── checklistMain.java     ← main dialog (JDialog, shown from UCAM)
        └── online.java            ← step-by-step viewer (STUB – to be completed)
```

---

## Prerequisites

| Dependency | Notes |
|---|---|
| JDK 8+ | Same JDK used to build the existing UCAM project |
| `ucam.jar` (or the UCAM project on classpath) | Provides `Ucamv6`, `Uiobj` |
| `mysql-connector-j-*.jar` | MySQL JDBC driver |

---

## How to Compile

### Option A – Inside existing NetBeans / IntelliJ UCAM project

1. Copy the `src/mechecklist/` folder into the UCAM project's source root.
2. Make sure `mysql-connector-j` is already on the project classpath (it should be).
3. Build normally (Run → Build Project or `ant jar`).

### Option B – Command-line (standalone compile)

```bat
:: From ME_Checklist\ directory
javac -cp "path\to\ucam.jar;path\to\mysql-connector-j.jar" ^
      -d bin ^
      src\mechecklist\DBConnection.java ^
      src\mechecklist\checklistMain.java ^
      src\mechecklist\online.java
```

---

## How to Launch from UCAM

Add a menu item or toolbar button in the UCAM main frame that calls:

```java
import mechecklist.checklistMain;

// Inside your action listener:
try {
    new checklistMain(Uiobj.getFrame());
} catch (Exception ex) {
    ex.printStackTrace();
}
```

That's it — `checklistMain` opens as a modal `JDialog` on top of UCAM.

---

## Database Layout Expected

```
ucam.customers          idcustomers, customer, stat (1=active), path
ucam.process            idprocess, process
ucam.subproc            idsubproc, subproc, subprocDesc
ucam.emplyoee           idemplyoee, name
<cusId>.process         idprocess (which processes this customer uses)
<cusId>.subproc         idsubproc, idprocess, stat, sorder
<cusId>.checklist       idchecklist, subproc (=idsubproc), chkorder
jobdata.<tbl>           idchecklist, chkorder, idsubproc, startdate, enddate, engineer, stat
                        (table name = jobname_procId_cusId)
templates.checklist     template CREATE TABLE for jobdata tables
templates.jobvar        template for jobvar tables
templates.jobqc         template for jobqc tables
```

---

## Completing `online.java`

Once the subprocess/checkpoint schema details are available:

1. Open `online.java` and search for `// TODO` comments.
2. `loadCurrentCheckpoint()` — replace the stub with a SELECT query that joins
   `jobdata.<pTable>` with `<cusId>.checklist` to get the `checkpoint` text
   for the current `chkorder`.
3. `advanceToNext()` — add an UPDATE that writes `stat`, `enddate`, `engineer`
   to the current row, and sets `startdate` on the next row.
4. In `checklistMain.openOnlineViewer()` — uncomment the `dispose()` call and
   replace the `JOptionPane` with `new online(...)`.

---

## Status Colors in Process Table

| Status text | Cell color |
|---|---|
| BuildChecklist | White |
| Pending | Orange |
| InProgress | Yellow |
| Completed | Green |
