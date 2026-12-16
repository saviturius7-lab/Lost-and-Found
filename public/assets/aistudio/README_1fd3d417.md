# College Lost and Found (Java Console)

## Requirements
- JDK 8 or newer.
- No external libraries and no testing framework.

## Compile
From the `LostFoundSystem` folder:

```bash
javac -d out src/lostfound/model/*.java src/lostfound/exception/*.java src/lostfound/service/*.java src/lostfound/storage/*.java src/lostfound/ui/*.java src/lostfound/test/*.java
```

## Run the application

```bash
java -cp out lostfound.ui.LostFoundApp
```

The program creates `lost_found_records.txt` in the current working directory. It rewrites the text file after each successful report. Each line contains the record kind and seven fields separated by `|`. Fields cannot contain `|` or line breaks. Missing data starts an empty register; malformed data is rejected as a whole and the program starts empty with a message.

## Run tests

```bash
java -cp out lostfound.test.ProjectTests
```

The test runner checks required-field/contact validation, duplicate IDs, capacity, search, score calculation, persistence reload and corrupt-file handling.

## Design and lab-manual mapping

- **Classes, fields, constructors, `display()`**: `model/ItemRecord.java`; this follows the manual's `Student` example (Program 3, pp. 10–11).
- **Inheritance and overriding**: `LostItem` and `FoundItem` extend `ItemRecord` and override `getKind()`; follows the `Shape` example (Program 4, pp. 13–15).
- **Fixed-size arrays and count/full checks**: `storage/RecordStore.java`; follows the array + index and full/empty checking style of the stack (Program 2, pp. 6–8).
- **Methods, loops, conditionals, `switch`, `Scanner`**: `ui/LostFoundApp.java`.
- **Custom checked exceptions with `try`/`catch`/`finally`**: `exception/`, `service/RecordValidator.java`, `storage/RecordStore.java` and `ui/LostFoundApp.java`; follows Program 7 (p. 20).
- **Packages**: all source files use named packages; follows Program 6 (p. 19).
- **Interface**: not needed because inheritance provides the shared record contract; the manual's interface pattern is demonstrated separately in Program 5 (pp. 16–18).

## Explicit assumptions
- Item IDs are unique without regard to letter case.
- Date format is `DD-MM-YYYY`; day/month ranges are checked, but month-specific calendar validity (such as February 30) is not.
- Contact is either exactly 10 digits or a basic email form containing `@` and a later dot.
- The maximum number of records is 500.
- “Nearby” means the location strings are equal without regard to case. This is intentionally a simple text comparison, not geographic distance.
- Match score: same type +3; each distinct shared description word longer than two characters +1; same location +2. Only positive-score candidates are listed, in descending score order.
- Persistence uses basic text-file I/O (`FileReader`, `FileWriter`, `BufferedReader`, `PrintWriter`). File I/O is the one necessary extension because the lab manual does not cover it but the project requirement explicitly requires restart persistence.

## Sample session (illustrative)

```text
No previous data file. Starting with an empty register.

1. Report a found item
2. Report a lost item
3. Search items by ID or keyword
4. View all records
5. Find potential matches
6. Exit
Enter choice: 2
Item ID: L101
Item type: Wallet
Description: black leather wallet with student card
Location: Library
Date (DD-MM-YYYY): 15-12-2026
Reporter name: Asha
Contact (10-digit phone or email): asha@example.com
Record saved successfully.

Enter choice: 1
Item ID: F201
Item type: Wallet
Description: black leather wallet found near desk
Location: Library
Date (DD-MM-YYYY): 15-12-2026
Reporter name: Ravi
Contact (10-digit phone or email): 123
Invalid record: Contact must be a 10-digit phone number or a valid email address.
Please enter the record again.
Item ID: F201
Item type: Wallet
Description: black leather wallet found near desk
Location: Library
Date (DD-MM-YYYY): 15-12-2026
Reporter name: Ravi
Contact (10-digit phone or email): ravi@example.com
Record saved successfully.
Potential lost-item matches:
Match score: 8
ID: L101 | LOST | Type: Wallet
Description: black leather wallet with student card
Location: Library | Date: 15-12-2026
Reporter: Asha | Contact: asha@example.com

Enter choice: 6
Session summary: 2 record(s) added, 1 rejected, 2 record(s) currently stored.
Console input closed. Session ended.
```
