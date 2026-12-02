# Helping Hand

A JavaFX desktop app that helps nonprofits recruit, organize, and manage volunteers.

Pages: Home, Volunteers (roster with lookup), Opportunities (lookup, confirmed volunteers), Calendar (opportunities by date), Recruiting (shareable application link; approve applicants into Volunteers).

The application form is served by the app at `http://<this computer>:8080/apply` while the app is open, so it works for people on the same network. Pending applications are saved to `~/.helpinghand/applicants.txt`.

## Run

Requires JDK 21 and Maven.

```bash
mvn javafx:run
```
