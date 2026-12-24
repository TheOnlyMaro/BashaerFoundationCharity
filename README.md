# Bashaer Foundation Charity Management System

CSE336 Software Design Patterns, Phase 2

| Team member | ID |
| --- | --- |
| Marwan Ahmed Khairy Elsahy | 22P0201 |
| Mohamed Mohsen Mostafa | 22P0147 |

A desktop app for running a charity: donations and receipts, events, tickets and attendance, volunteers, beneficiaries, and messages. It is built with Java, JavaFX (FXML), and SQLite, using MVC with DAO classes.

## How to run

You need JDK 26. Maven is included through the wrapper.

- **IntelliJ:** open the folder as a Maven project and run `Main`.
- **Windows terminal:** `.\mvnw.cmd clean javafx:run`
- **Linux or macOS terminal:** `sh mvnw clean javafx:run`

To run the tests, use `test` instead of `clean javafx:run`.

The database file `bashaer.db` is created in the project folder on the first run.

## Roles

Choose a role on the login screen. Each role sees only its own tabs.

| Role | Password | Tabs |
| --- | --- | --- |
| Guest | none | Donor Portal, Event Registration |
| Volunteer | none | Volunteer Portal, Event Registration |
| Admin | `admin123` (demo) | All tabs |

## Design patterns

The `pattern` folder has one package per pattern, except Template Method and Singleton.

| Pattern | Where | Used for |
| --- | --- | --- |
| Factory | `pattern/factory/DonationFactory` | Creating monetary and in-kind donations |
| Decorator | `pattern/decorator` | Anonymous donors, covered processing fees and logistics fees |
| Strategy | `pattern/strategy` | Receipt types, and sending messages by email, SMS or social media |
| Template Method | `pattern/strategy/ReceiptTemplate` | One receipt layout with a different header and footer per type |
| Observer | `pattern/observer` | Notifying volunteers about the events they subscribe to |
| Singleton | `model/DatabaseConnection` | One shared database connection |
| Command | `pattern/command` | Updating and deleting donations, with undo for updates |
| Adapter | `pattern/adapter` | One payment interface for online payments and cheques |
| Facade | `pattern/facade/DonationFacade` | Submitting a donation and getting its receipt in one call |
| Iterator | `pattern/iterator` | Going through the in-kind donations that still need a value |
| State | `pattern/state` | Event status: upcoming, active, completed or cancelled |
| Proxy | `pattern/proxy/DonationAdminProxy` | Blocking donation management until the admin logs in |

## Folder structure

```
src/main/java/org/bashaer/bashaerfoundationcharity
  Main.java      starts the app
  controller/    screen logic
  dao/           database access
  model/         data classes and the database connection
  pattern/       design patterns
src/main/resources/org/bashaer/bashaerfoundationcharity
  views/         FXML screens
  images/        logo
src/test/java    JUnit tests
```
