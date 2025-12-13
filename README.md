# Vehicle Maintenance Tracker

Android app for COP 4655 - tracks vehicle maintenance and automotive contacts.

## Setup

1. Open Android Studio
2. File → Open → select `MaintenanceTracker` folder
3. Wait for Gradle sync
4. Run on emulator or device (API 24+)

## Features

- **Garage**: Add/edit/delete vehicles, view details, update mileage
- **Maintenance**: Log maintenance records with date, issue, cost, notes
## Currently Non-Functional
- **Contacts**: Store mechanics, dealers, junk yards with full contact info
- **Export**: Share maintenance records as CSV

## Project Structure

```
app/src/main/java/com/example/maintenancetracker/
├── AppDatabase.kt      # Room database + entities + DAOs
├── MaintenanceApp.kt   # Application class
├── MainActivity.kt     # Main menu
├── GarageActivity.kt   # Vehicle list
├── AddVehicleActivity.kt
├── VehicleDetailActivity.kt
├── AddMaintenanceActivity.kt
├── ContactsActivity.kt # Contact categories
├── ContactListActivity.kt
├── AddContactActivity.kt
└── ContactDetailActivity.kt
```

## Technologies

- Kotlin
- Room Database
- Material Design
- Coroutines

## Author

Dustin - COP 4655
