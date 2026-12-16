package lostfound.model;

// Common parent: the fields and display style follow the Student class in the lab manual.
public abstract class ItemRecord {
    protected String itemId, itemType, description, location, date, reporterName, contact;

    public ItemRecord(String itemId, String itemType, String description, String location,
                      String date, String reporterName, String contact) {
        this.itemId = itemId;
        this.itemType = itemType;
        this.description = description;
        this.location = location;
        this.date = date;
        this.reporterName = reporterName;
        this.contact = contact;
    }

    public String getItemId() { return itemId; }
    public String getItemType() { return itemType; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public String getReporterName() { return reporterName; }
    public String getContact() { return contact; }
    public abstract String getKind();

    public void display() {
        System.out.println("ID: " + itemId + " | " + getKind() + " | Type: " + itemType);
        System.out.println("Description: " + description);
        System.out.println("Location: " + location + " | Date: " + date);
        System.out.println("Reporter: " + reporterName + " | Contact: " + contact);
        System.out.println("--------------------------------------------------");
    }
}
