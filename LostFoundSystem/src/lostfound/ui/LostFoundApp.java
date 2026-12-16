package lostfound.ui;

import java.util.Scanner;
import lostfound.exception.StorageException;
import lostfound.exception.ValidationException;
import lostfound.model.FoundItem;
import lostfound.model.ItemRecord;
import lostfound.model.LostItem;
import lostfound.service.MatchService;
import lostfound.service.RecordValidator;
import lostfound.storage.RecordStore;

public class LostFoundApp {
    private static Scanner sc = new Scanner(System.in);
    private static RecordStore store = new RecordStore("lost_found_records.txt");
    private static MatchService matcher = new MatchService();
    private static int added = 0, rejected = 0;

    public static void main(String[] args) {
        try {
            try {
                boolean loaded = store.load();
                if (loaded) System.out.println("Loaded " + store.getCount() + " record(s).");
                else System.out.println("No previous data file. Starting with an empty register.");
            } catch (StorageException e) {
                System.out.println(e.getMessage());
            }

            while (true) {
                printMenu();
                int choice = readMenuChoice();
                if (choice == 6) break;
                switch (choice) {
                    case 1:
                        if (!report(true)) return;
                        break;
                    case 2:
                        if (!report(false)) return;
                        break;
                    case 3:
                        if (!search()) return;
                        break;
                    case 4:
                        viewAll();
                        break;
                    case 5:
                        findAllMatches();
                        break;
                    default:
                        System.out.println("Invalid choice. Enter a number from 1 to 6.");
                        rejected++;
                }
            }
        } finally {
            System.out.println("\nSession summary: " + added + " record(s) added, " + rejected +
                    " rejected, " + store.getCount() + " record(s) currently stored.");
            sc.close();
            System.out.println("Console input closed. Session ended.");
        }
    }

    private static void printMenu() {
        System.out.println("\n===== COLLEGE LOST AND FOUND =====");
        System.out.println("1. Report a found item");
        System.out.println("2. Report a lost item");
        System.out.println("3. Search items by ID or keyword");
        System.out.println("4. View all records");
        System.out.println("5. Find potential matches");
        System.out.println("6. Exit");
    }

    private static int readMenuChoice() {
        while (true) {
            System.out.print("Enter choice: ");
            if (!sc.hasNextLine()) return 6;
            String value = sc.nextLine().trim();
            try {
                int choice = Integer.parseInt(value);
                if (choice >= 1 && choice <= 6) return choice;
                System.out.println("Invalid choice. Enter a number from 1 to 6.");
                rejected++;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number from 1 to 6.");
                rejected++;
            }
        }
    }

    private static boolean report(boolean isFound) {
        if (store.getCount() >= RecordStore.CAPACITY) {
            System.out.println("Storage is full. No more records can be added.");
            rejected++;
            return true;
        }
        while (true) {
            try {
                System.out.println("\nEnter item details (required fields cannot be blank).");
                String id = readField("Item ID: ");
                String type = readField("Item type: ");
                String description = readField("Description: ");
                String location = readField("Location: ");
                String date = readField("Date (DD-MM-YYYY): ");
                String name = readField("Reporter name: ");
                String contact = readField("Contact (10-digit phone or email): ");
                ItemRecord item;
                if (isFound) item = new FoundItem(id, type, description, location, date, name, contact);
                else item = new LostItem(id, type, description, location, date, name, contact);
                RecordValidator.validateRecord(item);
                if (store.containsId(id)) throw new ValidationException("Duplicate item ID: " + id);
                store.add(item);
                try { store.save(); }
                catch (StorageException e) {
                    store.removeLast();
                    System.out.println(e.getMessage() + " The new record was rolled back in memory.");
                    rejected++;
                    return true;
                }
                added++;
                System.out.println("Record saved successfully.");
                if (isFound) {
                    System.out.println("Potential lost-item matches:");
                    matcher.findMatches(store, item, "LOST");
                }
                return true;
            } catch (IllegalStateException e) {
                return false;
            } catch (ValidationException e) {
                System.out.println("Invalid record: " + e.getMessage());
                rejected++;
                System.out.println("Please enter the record again.");
            }
        }
    }

    private static String readField(String prompt) throws ValidationException {
        System.out.print(prompt);
        if (!sc.hasNextLine()) throw new IllegalStateException("End of input.");
        String value = sc.nextLine().trim();
        if (value.length() == 0) throw new ValidationException("This field cannot be empty.");
        if (value.indexOf('|') >= 0 || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0)
            throw new ValidationException("Do not use | or line breaks in a field.");
        return value;
    }

    private static boolean search() {
        System.out.print("Enter exact item ID or keyword: ");
        if (!sc.hasNextLine()) return false;
        String query = sc.nextLine().trim();
        if (query.length() == 0) { System.out.println("Search text cannot be empty."); rejected++; return true; }
        boolean found = false;
        for (int i = 0; i < store.getCount(); i++) {
            ItemRecord r = store.get(i);
            if (store.matchesSearch(r, query)) {
                r.display(); found = true;
            }
        }
        if (!found) System.out.println("No matching records.");
        return true;
    }

    private static void viewAll() {
        if (store.getCount() == 0) { System.out.println("No records available."); return; }
        for (int i = 0; i < store.getCount(); i++) store.get(i).display();
    }

    private static void findAllMatches() {
        boolean anyPair = false;
        for (int i = 0; i < store.getCount(); i++) {
            ItemRecord r = store.get(i);
            if (r.getKind().equals("FOUND")) {
                System.out.println("\nMatches for found item " + r.getItemId() + ":");
                matcher.findMatches(store, r, "LOST");
                anyPair = true;
            }
        }
        if (!anyPair) System.out.println("No found reports are available to compare.");
    }
}
