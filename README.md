# PEVIS — Pet Management App

PEVIS is an Android app for managing your pets' information, health records, and reminders, with all data synced through Firebase.

## Features

- **Pet Management** — Add pets with name, breed, weight, birthday, gender, and photo; browse all pets on the home screen; tap a pet to view its full profile.
- **Health Records** — Log vaccinations, check-ups, medications, surgeries, and more for each pet; view a full chronological history from the pet profile.
- **Reminders** — Create and manage important reminders with categories and due dates, synced in real time via Firebase Realtime Database.
- **Firebase Sync** — Pet profiles and health records are stored in Firestore; reminders use Firebase Realtime Database.

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Android Views (XML), RecyclerView, ViewPager2, Material Design |
| Pet data & records | Firebase Firestore |
| Reminders | Firebase Realtime Database |
| Build | Gradle (Kotlin DSL) |

## Firestore Data Structure

```
PET (collection)
  └── {petId}
        ├── name:     String
        ├── breed:    String
        ├── weight:   Double
        ├── birthday: String   (yyyy-M-d)
        ├── gender:   String   ("male" | "female")
        └── owner:    String

RECORDS (collection)
  └── {recordId}
        ├── petId:       String
        ├── type:        String   (e.g. "Vaccination", "Check-up")
        ├── description: String
        └── timestamp:   Long     (epoch ms)
```

Reminders live under the `reminders` node in Firebase Realtime Database.

## How to Run

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- Android SDK API 24+
- A Firebase project with **Firestore** and **Realtime Database** enabled

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-org/PEVIS.git
   cd PEVIS
   ```

2. **Add `google-services.json`**
   Download your Firebase project's config file from the [Firebase Console](https://console.firebase.google.com/) and place it at `app/google-services.json`.

3. **Open in Android Studio**
   Open the project root folder. Android Studio will detect the Gradle project automatically.

4. **Sync Gradle**
   Click **Sync Now** when prompted, or go to **File → Sync Project with Gradle Files**.

5. **Run**
   Connect an Android device (API 24+) or start an emulator, then click **Run ▶**.

## Project Structure

```
app/src/main/java/com/example/pevis/
  ├── MainActivity.kt          # Tab host (Home / Reminders)
  ├── AddPet.kt                # Add-pet form → writes to Firestore PET
  ├── Pet.kt                   # Pet data class
  ├── PetProfile.kt            # Pet profile screen
  ├── PetAdapter.kt            # RecyclerView adapter for pet cards
  ├── Record.kt                # Record data class
  ├── RecordActivity.kt        # Health records screen (list + add)
  ├── RecordAdapter.kt         # RecyclerView adapter for record items
  └── fragments/
        ├── HomeFragment.kt    # Home tab — pets from Firestore, reminders from RTDB
        ├── RemindersFragment.kt
        ├── ReminderAdapter.kt
        ├── ReminderViewModel.kt
        └── ViewPagerAdapter.kt
```
