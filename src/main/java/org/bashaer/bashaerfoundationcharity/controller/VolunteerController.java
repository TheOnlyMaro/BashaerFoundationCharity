package org.bashaer.bashaerfoundationcharity.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.bashaer.bashaerfoundationcharity.dao.CategoryDao;
import org.bashaer.bashaerfoundationcharity.dao.EventDao;
import org.bashaer.bashaerfoundationcharity.model.CategoryItem;
import org.bashaer.bashaerfoundationcharity.pattern.observer.EventSubject;
import org.bashaer.bashaerfoundationcharity.pattern.observer.EventSubjectManager;
import org.bashaer.bashaerfoundationcharity.pattern.observer.VolunteerObserver;

import java.util.HashMap;
import java.util.Map;

public class VolunteerController {
    @FXML private TextField volunteerNameField;
    @FXML private ComboBox<String> subscribeCategoryCombo;
    @FXML private ComboBox<EventDao.EventRecord> subscribeEventCombo;
    @FXML private TextArea notificationArea;

    private final Map<String, VolunteerObserver> observers = new HashMap<>(); // one per volunteer name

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
        int selected = subscribeEventCombo.getSelectionModel().getSelectedIndex();
        subscribeEventCombo.getItems().setAll(EventDao.getAllEvents());
        subscribeEventCombo.getSelectionModel().select(selected); // same event with its current status
    }

    public void loadCategories() {
        subscribeCategoryCombo.getItems().setAll(CategoryDao.getAllCategories().stream().map(CategoryItem::getName).toList());
    }

    @FXML
    protected void handleSubscribe() {
        String name = volunteerNameField.getText();
        String category = subscribeCategoryCombo.getValue();

        if (name == null || name.trim().isEmpty() || category == null) {
            notificationArea.appendText("System Error: Enter name and select a category.\n");
            return;
        }

        EventSubject subject = EventSubjectManager.getSubject(category);
        subject.addObserver(getObserver(name));

        notificationArea.appendText("Successfully subscribed to category: " + category + "\n");
    }

    @FXML
    protected void handleSubscribeEvent() {
        loadEvents();
        String name = volunteerNameField.getText();
        EventDao.EventRecord event = subscribeEventCombo.getValue();

        if (name == null || name.trim().isEmpty() || event == null) {
            notificationArea.appendText("System Error: Enter name and select an event.\n");
            return;
        }

        EventSubjectManager.getEventSubject(event.getId()).addObserver(getObserver(name));

        notificationArea.appendText("Successfully subscribed to event: " + event.getTitle()
                + " (current status: " + event.getStatus() + ")\n");
    }

    @FXML
    protected void handleUnsubscribe() {
        String category = subscribeCategoryCombo.getValue();
        if (category == null) {
            notificationArea.appendText("System Error: Select a category.\n");
            return;
        }
        unsubscribe(EventSubjectManager.getSubject(category), "category: " + category);
    }

    @FXML
    protected void handleUnsubscribeEvent() {
        EventDao.EventRecord event = subscribeEventCombo.getValue();
        if (event == null) {
            notificationArea.appendText("System Error: Select an event.\n");
            return;
        }
        unsubscribe(EventSubjectManager.getEventSubject(event.getId()), "event: " + event.getTitle());
    }

    // Called when this window is closed, so its volunteers stop getting alerts
    public void unsubscribeAll() {
        observers.values().forEach(EventSubjectManager::unsubscribeFromAll);
    }

    private void unsubscribe(EventSubject subject, String target) {
        int before = subject.countObservers();
        subject.deleteObserver(observers.get(volunteerNameField.getText().trim()));
        boolean removed = subject.countObservers() < before;
        notificationArea.appendText((removed ? "Unsubscribed from " : "System Error: This name is not subscribed to ") + target + "\n");
    }

    private VolunteerObserver getObserver(String name) {
        return observers.computeIfAbsent(name.trim(), n -> {
            VolunteerObserver observer = new VolunteerObserver(n);
            observer.setUiCallback(msg -> notificationArea.appendText(msg + "\n"));
            return observer;
        });
    }
}