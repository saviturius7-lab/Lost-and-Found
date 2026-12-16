package lostfound.test;

import java.io.FileWriter;
import lostfound.exception.StorageException;
import lostfound.exception.ValidationException;
import lostfound.model.FoundItem;
import lostfound.model.ItemRecord;
import lostfound.model.LostItem;
import lostfound.service.MatchService;
import lostfound.service.RecordValidator;
import lostfound.storage.RecordStore;

// Plain Java test runner: no JUnit or other testing library is required.
public class ProjectTests {
    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        testValidation();
        testDuplicateId();
        testStorageFull();
        testSearch();
        testMatchScore();
        testPersistenceReload();
        testCorruptFile();
        System.out.println("\nAll " + passed + " tests passed.");
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new RuntimeException("FAILED: " + name);
        passed++;
        System.out.println("PASS: " + name);
    }

    private static LostItem lost(String id) {
        return new LostItem(id, "Wallet", "black leather wallet with cards", "Library",
                "15-12-2026", "A Student", "9876543210");
    }

    private static void testValidation() throws Exception {
        RecordValidator.validateRecord(lost("L1"));
        boolean rejected = false;
        try { RecordValidator.validateFields("L2", "", "desc", "Library", "15-12-2026", "Name", "9876543210"); }
        catch (ValidationException e) { rejected = true; }
        check(rejected, "empty required field rejected");
        rejected = false;
        try { RecordValidator.validateFields("L2", "Wallet", "desc", "Library", "15-12-2026", "Name", "bad-contact"); }
        catch (ValidationException e) { rejected = true; }
        check(rejected, "malformed contact rejected");
        RecordValidator.validateFields("L3", "Wallet", "desc", "Library", "15-12-2026", "Name", "jo@mit.edu");
        check(true, "10-character email contact accepted");
        rejected = false;
        try { RecordValidator.validateFields("L4", "Wallet", "desc", "Library", "15-12-2026", "Name", "a@b@c.com"); }
        catch (ValidationException e) { rejected = true; }
        check(rejected, "multiple-@ email rejected");
    }

    private static void testDuplicateId() throws Exception {
        RecordStore store = new RecordStore("test-duplicate.txt");
        store.add(lost("DUP"));
        boolean rejected = false;
        try { store.add(new FoundItem("dup", "Wallet", "wallet", "Library", "15-12-2026", "B", "b@example.com")); }
        catch (ValidationException e) { rejected = true; }
        check(rejected, "duplicate item ID rejected case-insensitively");
    }

    private static void testStorageFull() throws Exception {
        RecordStore store = new RecordStore("test-full.txt");
        for (int i = 0; i < RecordStore.CAPACITY; i++) store.add(lost("ID" + i));
        boolean rejected = false;
        try { store.add(lost("EXTRA")); }
        catch (ValidationException e) { rejected = e.getMessage().contains("full"); }
        check(rejected && store.getCount() == RecordStore.CAPACITY, "fixed array capacity enforced");
    }

    private static void testSearch() throws Exception {
        RecordStore store = new RecordStore("test-search.txt");
        store.add(lost("SEARCH-1"));
        check(store.matchesSearch(store.get(0), "search-1") &&
                store.matchesSearch(store.get(0), "WALLET") &&
                store.matchesSearch(store.get(0), "LEATHER") &&
                !store.matchesSearch(store.get(0), "") &&
                !store.matchesSearch(store.get(0), null),
                "exact ID, case-insensitive keyword search, and blank/null query rejection");
    }

    private static void testMatchScore() {
        MatchService service = new MatchService();
        ItemRecord a = lost("M1");
        ItemRecord b = new FoundItem("M2", "Wallet", "black leather wallet found", "Library",
                "15-12-2026", "B", "b@example.com");
        // +3 type, +2 same location, +3 distinct shared words (black/leather/wallet).
        check(service.score(a, b) == 8, "matching score uses type, shared words and same location");
        ItemRecord c = new FoundItem("M3", "Wallet", "black, leather wallet!", "Library",
                "15-12-2026", "B", "b@example.com");
        check(service.score(a, c) == 8 && service.score(c, a) == 8,
                "matching score handles punctuation symmetrically");
    }

    private static void testPersistenceReload() throws Exception {
        String path = "test-persistence.txt";
        RecordStore first = new RecordStore(path);
        first.add(lost("SAVE-1"));
        first.save();
        RecordStore second = new RecordStore(path);
        check(second.load() && second.getCount() == 1 && second.get(0).getItemId().equals("SAVE-1"),
                "records survive save and reload");
        new java.io.File(path).delete();
    }

    private static void testCorruptFile() throws Exception {
        String path = "test-corrupt.txt";
        FileWriter out = new FileWriter(path);
        out.write("NOT-A-VALID-RECORD\n");
        out.close();
        RecordStore store = new RecordStore(path);
        boolean rejected = false;
        try { store.load(); }
        catch (StorageException e) { rejected = true; }
        check(rejected && store.getCount() == 0, "corrupt file is rejected and store starts empty");
        new java.io.File(path).delete();
    }
}
