package lostfound.storage;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import lostfound.exception.StorageException;
import lostfound.exception.ValidationException;
import lostfound.model.FoundItem;
import lostfound.model.ItemRecord;
import lostfound.model.LostItem;
import lostfound.service.RecordValidator;

public class RecordStore {
    public static final int CAPACITY = 500;
    private ItemRecord[] records = new ItemRecord[CAPACITY];
    private int count = 0;
    private String fileName;

    public RecordStore(String fileName) { this.fileName = fileName; }
    public int getCount() { return count; }
    public ItemRecord get(int index) { return records[index]; }

    public boolean containsId(String id) {
        if (id == null) return false;
        String target = id.trim();
        for (int i = 0; i < count; i++)
            if (records[i].getItemId().trim().equalsIgnoreCase(target)) return true;
        return false;
    }

    public void removeLast() {
        if (count > 0) records[--count] = null;
    }

    public boolean matchesSearch(ItemRecord r, String query) {
        if (r == null || query == null) return false;
        String trimmed = query.trim();
        if (trimmed.length() == 0) return false;
        String q = trimmed.toLowerCase();
        return r.getItemId().trim().equalsIgnoreCase(trimmed) ||
                r.getItemType().toLowerCase().contains(q) ||
                r.getDescription().toLowerCase().contains(q);
    }

    public void add(ItemRecord item) throws ValidationException {
        if (item == null) throw new ValidationException("Record cannot be null.");
        RecordValidator.validateRecord(item);
        if (containsId(item.getItemId())) throw new ValidationException("Duplicate item ID: " + item.getItemId());
        if (count == CAPACITY) throw new ValidationException("Storage is full. No more records can be added.");
        records[count++] = item;
    }

    // Minimal persistence extension: readable pipe-separated text, rewritten after each successful change.
    // No database, object serialization, collections, or external libraries are used.
    public void save() throws StorageException {
        PrintWriter out = null;
        try {
            out = new PrintWriter(new FileWriter(fileName));
            for (int i = 0; i < count; i++) {
                ItemRecord r = records[i];
                out.println(r.getKind() + "|" + r.getItemId() + "|" + r.getItemType() + "|" +
                        r.getDescription() + "|" + r.getLocation() + "|" + r.getDate() + "|" +
                        r.getReporterName() + "|" + r.getContact());
            }
            if (out.checkError()) throw new IOException("Could not write all records.");
        } catch (IOException e) {
            throw new StorageException("Could not save records: " + e.getMessage(), e);
        } finally {
            if (out != null) out.close();
        }
    }

    // Load into a temporary array first. If any row is invalid, discard the entire file, not partial data.
    public boolean load() throws StorageException {
        BufferedReader in = null;
        ItemRecord[] loaded = new ItemRecord[CAPACITY];
        int loadedCount = 0;
        try {
            in = new BufferedReader(new FileReader(fileName));
            String line;
            while ((line = in.readLine()) != null) {
                String[] f = line.split("\\|", -1);
                if (f.length != 8 || loadedCount == CAPACITY) throw new IOException("Invalid record or capacity exceeded.");
                ItemRecord item;
                if (f[0].equals("LOST")) item = new LostItem(f[1], f[2], f[3], f[4], f[5], f[6], f[7]);
                else if (f[0].equals("FOUND")) item = new FoundItem(f[1], f[2], f[3], f[4], f[5], f[6], f[7]);
                else throw new IOException("Unknown record kind.");
                try { RecordValidator.validateRecord(item); }
                catch (ValidationException e) { throw new IOException("Invalid saved record: " + e.getMessage()); }
                for (int i = 0; i < loadedCount; i++)
                    if (loaded[i].getItemId().trim().equalsIgnoreCase(item.getItemId().trim()))
                        throw new IOException("Duplicate ID in saved file.");
                loaded[loadedCount++] = item;
            }
            records = loaded;
            count = loadedCount;
            return true;
        } catch (java.io.FileNotFoundException e) {
            return false; // A first run has no data file: this is a normal empty start.
        } catch (IOException e) {
            records = new ItemRecord[CAPACITY];
            count = 0;
            throw new StorageException("Data file is missing valid structure or is corrupted. Starting empty. " + e.getMessage(), e);
        } finally {
            if (in != null) {
                try { in.close(); }
                catch (IOException e) { System.out.println("Warning: could not close data file cleanly."); }
            }
        }
    }
}
