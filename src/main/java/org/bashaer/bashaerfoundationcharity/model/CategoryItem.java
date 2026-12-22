package org.bashaer.bashaerfoundationcharity.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class CategoryItem {
    private final IntegerProperty id;
    private final StringProperty name;
    private final StringProperty description;

    public CategoryItem(int id, String name, String description) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.description = new SimpleStringProperty(description);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public StringProperty nameProperty() { return name; }

    public String getDescription() { return description.get(); }
    public StringProperty descriptionProperty() { return description; }

    // Default categories are used by the whole system and must never be deleted
    public boolean isProtected() { return "Any/All".equals(getName()) || "Other".equals(getName()); }
}