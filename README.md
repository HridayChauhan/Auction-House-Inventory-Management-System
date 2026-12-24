# Auction House Inventory Management System

An inventory and auction preparation system for OCP, an auction house that deals in collectibles.
Built for the F20-21SF Software Engineering Foundations coursework, stages 1 to 4.

The program reads a comma separated data file into objects, shows them in a Swing interface, lets
the client edit a price and a condition, offers two orderings of the list, writes a statistics
summary to a text file, and saves the inventory back out as data. Damaged data files are reported
line by line rather than repaired.

---

## Requirements

| Item | Version |
| --- | --- |
| JDK | 17 or later (tested on 21) |
| Maven | 3.6 or later, or IntelliJ's bundled Maven |
| JUnit | 5.10.2, declared in `pom.xml`, test scope only |

No other libraries are used. The interface is plain Swing and AWT, both part of the JDK.

---

## Opening the project in IntelliJ IDEA

1. **File, Open**, then choose the folder that contains this `pom.xml`.
2. IntelliJ detects Maven and imports it. If it asks, choose **Trust Project** and **Import as
   Maven**.
3. Wait for the status bar to finish resolving dependencies. If Maven cannot reach the internet, see
   the offline section below.
4. Check **File, Project Structure, Project** and set the SDK to a JDK 17 or later, with the language
   level matching.
5. The source folders should already be marked:
   - `src/main/java` as **Sources Root** (blue)
   - `src/test/java` as **Test Sources Root** (green)

   If they are not, right click each folder, then **Mark Directory as**.

If the `@Test` annotation is red, the dependency has not been imported. Use **Alt and Enter** on the
annotation and choose **Add JUnit 5 to classpath**, or reload the Maven project from the Maven tool
window.

---

## Running the program

From IntelliJ, open `src/main/java/starsf21/Main.java` and press **Run**. The working directory must
be the project root, which is what IntelliJ does by default, because the data path is relative to it.

From the command line:

```bash
mvn clean package
java -jar target/StarsF21.jar                       # the interface, data/inventory.csv
java -jar target/StarsF21.jar data/corrupted_mixed.csv
java -jar target/StarsF21.jar --console data/inventory.csv
```

Or without Maven, using the JDK alone:

```bash
javac -d build $(find src/main/java -name "*.java")
java -cp build starsf21.Main
```

Three ways to start it:

| Command | What happens |
| --- | --- |
| no argument | the interface, loading `data/inventory.csv` |
| a file path | the interface, loading that file |
| `--console <file>` | no window: load the file, print the problems and the statistics summary |

The console form is the quickest way to check a data file, and the easiest way to demonstrate the
damaged files without clicking.

---

## Running the tests

```bash
mvn test
```

Expected result: **85 tests, 0 failures**. IntelliJ shows the same tree in the Run tool window with a
green tick per class.

| Test class | What it covers |
| --- | --- |
| `YearEstimateTest` | Rounding, spread, invalid pairs, and the overflow boundary |
| `TopYearSpreadTest` | The stage 3 ranking: empty, one, three, ties, zero spreads, large inventories |
| `InventoryStatisticsTest` | All four extremes, price extremes, average, deviation, breakdown, owners |
| `DuplicateIdentifierTest` | Identifier uniqueness in the inventory |
| `CollectibleEditTest` | Applying a price and a condition together or not at all, and money formatting |
| `CsvLoaderTest` | Parsing, damage, duplicates, quoted values, round trips, unusable files |
| `CollectibleTest` | Constructor validation and the guarantees of the model |

---

## If Maven cannot download dependencies

Some university networks block Maven Central. Two options.

**Option 1, use the console launcher instead of Maven.** Download
`junit-platform-console-standalone-1.10.2.jar` from Maven Central, put it in a `lib` folder, then:

```bash
javac -d build $(find src/main/java -name "*.java")
javac -cp build:lib/junit-platform-console-standalone-1.10.2.jar -d build-test \
      $(find src/test/java -name "*.java")
java -jar lib/junit-platform-console-standalone-1.10.2.jar execute \
     -cp build:build-test --select-package starsf21.test
```

In IntelliJ, add the same jar through **File, Project Structure, Modules, Dependencies, +, JARs or
Directories**, and set its scope to **Test**.

**Option 2, add JUnit through the IDE.** **File, Project Structure** (`Ctrl Alt Shift S`),
**Modules**, **Dependencies**, **+**, **Library**, **From Maven**, then
`org.junit.jupiter:junit-jupiter:5.10.2` with transitive dependencies enabled and scope Test.

Do not do both at once. Two copies of JUnit on the class path is a common cause of "no tests found"
or duplicate engine errors.

---

## Project layout

```text
StarsF21/
├── pom.xml
├── README.md
├── .gitignore
├── data/
│   ├── inventory.csv                 28 items, four types
│   ├── corrupted_missing_fields.csv
│   ├── corrupted_bad_numbers.csv
│   ├── corrupted_bad_categories.csv
│   └── corrupted_mixed.csv
├── src/main/java/starsf21/
│   ├── Main.java                     entry point and console mode
│   ├── model/                        what a collectible is
│   │   ├── Collectible.java          abstract parent, five shared facts
│   │   ├── Memorabilia.java
│   │   ├── VinylRecord.java
│   │   ├── Toy.java
│   │   ├── Sculpture.java
│   │   ├── YearEstimate.java         low, high, middle, spread
│   │   ├── Condition.java            enumeration
│   │   └── Inventory.java            every question about the collection
│   ├── io/                           files in, files out
│   │   ├── CsvLoader.java            reading, quoting, duplicate detection
│   │   ├── CollectibleFactory.java   type token to object
│   │   ├── FieldParsers.java         text to value
│   │   ├── LoadResult.java           what was understood
│   │   ├── ParseError.java           one problem in one line
│   │   ├── RecordFormatException.java
│   │   ├── CsvSaver.java             writing, with quoting
│   │   └── StatisticsReport.java     the monthly summary
│   └── ui/                           wiring and layout only
│       ├── InventoryPanel.java
│       ├── InventoryFrame.java
│       └── CollectibleTableModel.java
└── src/test/java/starsf21/test/      seven test classes and a fixture builder
```

The dependency rule: `model` knows nothing about files or windows, `io` knows about `model`, and `ui`
knows about both. That is what lets the statistics be tested without a display and the parser be
tested without a window.

---

## The data file format

No header row. Every record starts with the same seven fields and continues with the fields that
belong to its own type.

```text
0 type | 1 id | 2 owner | 3 condition | 4 starting price | 5 low year | 6 high year

memorabilia : 7 personality name | 8 occupation | 9 object type  | 10 autographed
vinyl       : 7 album name       | 8 artist     | 9 genre        | 10 diameter in inches
toy         : 7 toy type         | 8 name       | 9 collection
sculpture   : 7 subject          | 8 material   | 9 height in cm
```

- `condition` must be `MINT`, `RESTORED` or `NEEDS_RESTORING`.
- A record with a repeated identifier is flagged, and the first record wins.
- A value containing a comma, a quote or a newline is written inside double quotes, with internal
  quotes doubled.
- Lines starting with `#` are comments and are skipped.
- An empty field at the end of a toy record means the toy is not part of a collection.

---

## Defects fixed in this version

| Area | Before | Now |
| --- | --- | --- |
| Middle year estimate | Never used to choose an item | `getOldestByMiddleEstimate` and `getNewestByMiddleEstimate`, reported as two extra lines |
| Duplicate identifiers | Accepted silently | Rejected by the inventory, flagged per line by the loader |
| Editing | Price changed even when the edit failed | Both values validated before either is written |
| Middle estimate arithmetic | Overflowed for very large years | Sum computed as a long |
| Startup | Missing file threw a stack trace | `loadSafely` opens the window with a message and an empty inventory |
| Saving | A comma in a value broke the file | Fields are quoted and unquoted on read |
| Money formatting | Followed the machine locale | Always UK format, so `£18,500.50` everywhere |
| Owner list | Case differences counted as two owners | Compared ignoring case, first spelling kept |

---

## Known limitations

- There is no way to add or delete an item from the interface. The client asked for editing only.
- Edits are lost when the window closes without saving, and there is no prompt.
- There is no search or filter. Fine at 28 items, not at 300.
- The data file has no header row, so the column order lives in the code and in this document.
- Nothing is persisted between runs except by explicit save. There is no database, which is right for
  a prototype.

---

## Submitting for the coursework

The brief asks for a zip of `.java` files and CSV data only, named
`f21sf_cw_code_<username>.zip`. This Maven project is the working version. For submission, copy
`src/main/java`, `src/test/java` and `data` into a zip and keep the package folders, so the archive
holds no `pom.xml`, no build output and no IDE files.
