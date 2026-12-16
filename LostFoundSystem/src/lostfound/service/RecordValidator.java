package lostfound.service;

import lostfound.exception.ValidationException;
import lostfound.model.ItemRecord;

public class RecordValidator {
    public static void validateFields(String id, String type, String description, String location,
                                      String date, String name, String contact) throws ValidationException {
        String[] values = {id, type, description, location, date, name, contact};
        String[] labels = {"Item ID", "Item type", "Description", "Location", "Date", "Reporter name", "Contact"};
        for (int i = 0; i < values.length; i++) {
            if (values[i] == null || values[i].trim().length() == 0)
                throw new ValidationException(labels[i] + " cannot be empty.");
            // The simple text-file format uses | as a field separator and one record per line.
            if (values[i].indexOf('|') >= 0 || values[i].indexOf('\n') >= 0 || values[i].indexOf('\r') >= 0)
                throw new ValidationException(labels[i] + " cannot contain | or a line break.");
        }
        if (!validDate(date.trim()))
            throw new ValidationException("Date must use DD-MM-YYYY format.");
        if (!validContact(contact.trim()))
            throw new ValidationException("Contact must be a 10-digit phone number or a valid email address.");
    }

    private static boolean validDate(String date) {
        if (date.length() != 10 || date.charAt(2) != '-' || date.charAt(5) != '-') return false;
        for (int i = 0; i < date.length(); i++) {
            if (i != 2 && i != 5 && !Character.isDigit(date.charAt(i))) return false;
        }
        int day = Integer.parseInt(date.substring(0, 2));
        int month = Integer.parseInt(date.substring(3, 5));
        int year = Integer.parseInt(date.substring(6, 10));
        return day >= 1 && day <= 31 && month >= 1 && month <= 12 && year >= 2000 && year <= 2100;
    }

    private static boolean validContact(String value) {
        if (value.length() == 10) {
            boolean allDigits = true;
            for (int i = 0; i < value.length(); i++) {
                if (!Character.isDigit(value.charAt(i))) {
                    allDigits = false;
                    break;
                }
            }
            if (allDigits) return true;
        }
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i))) return false;
        }
        int at = value.indexOf('@');
        if (at <= 0 || value.indexOf('@', at + 1) >= 0) return false;
        int dot = value.lastIndexOf('.');
        return dot > at + 1 && dot < value.length() - 1 && !value.contains("..");
    }

    public static void validateRecord(ItemRecord item) throws ValidationException {
        if (item == null) throw new ValidationException("Record cannot be null.");
        validateFields(item.getItemId(), item.getItemType(), item.getDescription(), item.getLocation(),
                item.getDate(), item.getReporterName(), item.getContact());
    }
}
