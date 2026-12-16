package lostfound.model;

public class LostItem extends ItemRecord {
    public LostItem(String id, String type, String description, String location,
                    String date, String name, String contact) {
        super(id, type, description, location, date, name, contact);
    }
    @Override
    public String getKind() { return "LOST"; }
}
