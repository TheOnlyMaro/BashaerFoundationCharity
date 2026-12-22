package org.bashaer.bashaerfoundationcharity.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.bashaer.bashaerfoundationcharity.dao.CategoryDao;
import org.bashaer.bashaerfoundationcharity.dao.EventDao;
import org.bashaer.bashaerfoundationcharity.model.CategoryItem;
import org.bashaer.bashaerfoundationcharity.pattern.observer.EventSubject;
import org.bashaer.bashaerfoundationcharity.pattern.observer.EventSubjectManager;
import org.bashaer.bashaerfoundationcharity.pattern.observer.VolunteerObserver;

public class VolunteerController {
    @FXML private TextField volunteerNameField;
    @FXML private ComboBox<String> subscribeCategoryCombo;
    @FXML private ComboBox<EventDao.EventRecord> subscribeEventCombo;
    @FXML private TextArea notificationArea;

    private VolunteerObserver observer;

    @FXML
    public void initialize() {
        loadCategories();
        loadEvents();
    }

    @FXML
    protected void handleSubscribeCategoryClick(){
        loadCategories();
    }

    @FXML
    protected void handleSubscribeEventClick() {
        loadEvents();
    }

    private void loadEvents() {
        subscribeEventCombo.getItems().setAll(EventDao.getAllEvents());
    }

    public void loadCategories() {
        subscribeCategoryCombo.getItems().clear();
        for (CategoryItem item : CategoryDao.getAllCategories()) {
            subscribeCategoryCombo.getItems().add(item.getName());
        }
    }

    @FXML
    protected void handleSubscribe() {
        String name = volunteerNameField.getText();
        String category = subscribeCategoryCombo.getValue();

        if (name == null || name.trim().isEmpty() || category == null) {
            notificationArea.appendText("System Error: Enter name and select a category.\n");
            return;
        }

        createObserverIfNeeded(name);

        EventSubject subject = EventSubjectManager.getSubject(category);
        subject.addObserver(observer);

        notificationArea.appendText("Successfully subscribed to category: " + category + "\n");
    }

    @FXML
    protected void handleSubscribeEvent() {
        String name = volunteerNameField.getText();
        EventDao.EventRecord event = subscribeEventCombo.getValue();

        if (name == null || name.trim().isEmpty() || event == null) {
            notificationArea.appendText("System Error: Enter name and select an event.\n");
            return;
        }

        createObserverIfNeeded(name);
        EventSubjectManager.getEventSubject(event.getId()).addObserver(observer);

        notificationArea.appendText("Successfully subscribed to event: " + event.getTitle()
                + " (current status: " + event.getStatus() + ")\n");
    }

    private void createObserverIfNeeded(String name) {
        if (observer == null) {
            observer = new VolunteerObserver(name);
            observer.setUiCallback(msg -> notificationArea.appendText(msg + "\n"));
        }
    }
}