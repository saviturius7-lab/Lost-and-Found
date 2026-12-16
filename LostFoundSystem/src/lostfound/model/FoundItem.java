package lostfound.model;

public class FoundItem extends ItemRecord {
    public FoundItem(String id, String type, String description, String location,
                     String date, String name, String contact) {
        super(id, type, description, location, date, name, contact);
    }
    @Override
    public String getKind() { return "FOUND"; }
}
