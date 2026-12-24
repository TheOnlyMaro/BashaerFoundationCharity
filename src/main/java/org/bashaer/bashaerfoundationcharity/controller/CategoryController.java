package org.bashaer.bashaerfoundationcharity.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.bashaer.bashaerfoundationcharity.dao.CategoryDao;
import org.bashaer.bashaerfoundationcharity.model.CategoryItem;

public class CategoryController {
    @FXML private TableView<CategoryItem> categoryTable;
    @FXML private TableColumn<CategoryItem, Integer> colId;
    @FXML private TableColumn<CategoryItem, String> colName;
    @FXML private TableColumn<CategoryItem, String> colDesc;
    @FXML private TextField nameField;
    @FXML private TextField descField;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        // Map table columns to CategoryItem properties
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Delete is only clickable when a non-protected category is selected
        deleteButton.setDisable(true);
        updateButton.setDisable(true);
        categoryTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            deleteButton.setDisable(newVal == null || newVal.isProtected());
            updateButton.setDisable(newVal == null);
            descField.setText(newVal == null ? "" : newVal.getDescription());
        });

        loadTableData();
    }

    private void loadTableData() {
        categoryTable.setItems(CategoryDao.getAllCategories());
    }

    @FXML
    protected void handleAdd() {
        String name = nameField.getText();
        String desc = descField.getText();

        if (name != null && !name.trim().isEmpty()) {
            boolean added = CategoryDao.addCategory(name.trim(), desc);
            statusLabel.setText(added ? "Category added." : "Error: This category already exists.");
            nameField.clear();
            descField.clear();
            loadTableData(); // Refresh table
        } else {
            statusLabel.setText("Error: Enter a category name.");
        }
    }

    @FXML
    protected void handleUpdate() {
        CategoryItem selected = categoryTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            CategoryDao.updateDescription(selected.getId(), descField.getText());
            loadTableData(); // Refresh table
            statusLabel.setText("Description of " + selected.getName() + " updated.");
        }
    }

    @FXML
    protected void handleDelete() {
        CategoryItem selected = categoryTable.getSelectionModel().getSelectedItem();
        if (selected != null && !selected.isProtected()) {
            boolean deleted = CategoryDao.deleteCategory(selected.getId());
            statusLabel.setText(deleted ? "Category deleted." : "Error: This category is used by a donation or an event.");
            loadTableData(); // Refresh table
        }
    }
}