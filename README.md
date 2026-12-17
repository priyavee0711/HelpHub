# HelpHub

HelpHub connects **organisations**, **donors** and **volunteers** to fulfil community needs.
Organisations publish needs; donors record money or physical contributions; volunteers register to help.
The highlight is the **Need Fulfilment Tracker**, which shows real progress for every need.

* Language: **Java only** (backend and logic). Frontend: **HTML + CSS** (Thymeleaf templates, no JavaScript).
* Framework: **Spring Boot 3** (Spring MVC + Thymeleaf + Spring Data JPA)
* Database: **H2** (a file database, nothing to install). MySQL is also supported (see below).

> HelpHub only **records** contributions. There is no payment gateway; money donations are pledges
> that the organisation confirms as received.

## 1. What you need

* JDK 17 or newer (`java -version`)
* Maven 3.8+ (`mvn -version`), or an IDE such as IntelliJ IDEA / Eclipse / VS Code that can open a Maven project
* Internet on the first build (Maven downloads the libraries)

## 2. Run it

```bash
cd helphub
mvn spring-boot:run
```

Open <http://localhost:8080>.

In an IDE: open the folder as a Maven project and run `HelpHubApplication`.
To build a single jar: `mvn clean package`, then `java -jar target/helphub-1.0.0.jar`.

The database is created automatically in a `data/` folder next to the project on the first run.
Delete that folder to start again from scratch.

## 3. Demo accounts (SAMPLE DATA)

On the first run HelpHub adds clearly labelled sample data (a purple **Sample data** badge appears on it).
Everything you create yourself through the website is **not** marked as sample data.

| Role         | Email                    | Password   |
|--------------|--------------------------|------------|
| Organisation | org@helphub.test         | Demo@123   |
| Organisation | org2@helphub.test        | Demo@123   |
| Donor        | donor@helphub.test       | Demo@123   |
| Donor        | donor2@helphub.test      | Demo@123   |
| Volunteer    | volunteer@helphub.test   | Demo@123   |

To start without sample data set `helphub.seed-sample-data=false` in
`src/main/resources/application.properties` (before the first run).

## 4. How it works

**Accounts and roles** - register as Organisation, Donor or Volunteer. Passwords are salted and hashed (PBKDF2).
Pages check your login and role on the server, and records are checked for ownership.

**Community Needs Board** (`/needs`) - search/filter needs and open one for details.
Organisations create, edit and delete **their own** needs. A need can ask for money, physical items,
volunteers, or any mix (a target of 0 means "not requested").

**Contributing**
* Donors give money (a whole number of rupees) or items (item name + quantity). Records start as **Pledged**.
* Volunteers register for a need; the record starts as **Registered**.
* The organisation marks pledges **Received** and volunteers **Confirmed** (dashboard or need page).
  Donors and volunteers can cancel their own pending records.

**Need Fulfilment Tracker** - calculated from the database every time a page loads:

| Kind       | Counted as received      | Shown as pending          |
|------------|--------------------------|---------------------------|
| Money      | status RECEIVED          | status PLEDGED            |
| Items      | status RECEIVED (qty)    | status PLEDGED            |
| Volunteers | status CONFIRMED         | status REGISTERED         |

Cancelled records are never counted. For each kind you see Required, Received, Pending and Remaining.
The three kinds are never merged into one percentage. A need is "Fulfilled" only when every kind it asked for has reached its target by *received* records.
The tracker maths lives in `service/NeedProgress.java`.

**Dashboards** - one page, different content per role:
Organisations manage needs and confirm contributions; donors see their contributions and open needs;
volunteers see their registrations and volunteer opportunities.

## 5. Project layout

```
pom.xml                          Maven build + dependencies
sql/schema.sql                   Table design (for MySQL setup / reference)
src/main/java/com/helphub/
  HelpHubApplication.java        Starts the app
  model/                         Database entities (User, Need, MoneyDonation, ItemDonation, VolunteerRegistration, enums)
  repository/                    Database queries (Spring Data JPA)
  service/                       TrackerService, NeedProgress (tracker maths), PasswordUtil
  web/                           Controllers (pages + forms), login check (AuthInterceptor, Auth)
  config/SampleDataLoader.java   Demo data
src/main/resources/
  application.properties         Settings (port, database, sample data)
  templates/                     HTML pages (Thymeleaf)
  static/css/style.css           Warm Peach & Cream theme
```

## 6. Using MySQL instead of H2

1. Create a database: `CREATE DATABASE helphub;` and run `sql/schema.sql` in it.
2. In `application.properties` replace the datasource lines with:
   ```
   spring.datasource.url=jdbc:mysql://localhost:3306/helphub
   spring.datasource.username=YOUR_USER
   spring.datasource.password=YOUR_PASSWORD
   spring.jpa.hibernate.ddl-auto=none
   ```
3. Run the app as before.

## 7. Viewing the database

While the app runs, open <http://localhost:8080/h2-console>
(JDBC URL `jdbc:h2:file:./data/helphub`, user `sa`, empty password).
Switch it off in real use with `spring.h2.console.enabled=false`.

## 8. Known limits (kept simple on purpose)

* No payment processing and no email notifications.
* There is no CSRF token on forms and no password reset - fine for a class project, add Spring Security before real use.
* Item contributions count by quantity whatever name the donor typed; the organisation decides when marking them received.
