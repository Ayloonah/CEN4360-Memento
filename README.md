# Memento
A project for Mobile Device Software Development at the University of Central Florida.
 
## What is it?
Memento is a privacy-conscious, context-aware journaling app designed to help users notice and preserve experiences they might otherwise forget. Each saved memory, called a Vignette, can hold a photo, a reflection, a mood, a location, the weather, and the date and time it happened. Vignettes can be gathered into albums in a personal Scrapbook. Everything stays on the user's device.
 
> **Your phone notices context; you decide what becomes a memory.**
 
The long-term vision is for Memento to suggest potential moments from the user's day using contextual signals such as location, weather, activity, and elevation. For this version, the team focused on the journaling experience itself: creating, editing, organizing, and storing memories. Moment Candidates are simulated with sample data so the review flow can be demonstrated without live sensor detection.
 
## Features
- Onboarding, shown only on first launch, where the user picks what Memento may track and sets their Home Zone on a map
- A main page listing all of the user's Vignettes, newest first
- Vignette creation with a title, date and time, location, weather and temperature, mood, journal entry, and an optional photo from the device's photo picker
- Editing existing Vignettes, including which albums they belong to
- A detail page for each Vignette showing everything it contains
- A personal Scrapbook of albums, each previewing the photos of its first Vignettes
- Album creation, renaming, and deletion (deleting an album keeps its Vignettes)
- Adding new or existing Vignettes to an album, and removing them from it
- Favorites for quickly revisiting meaningful Vignettes and albums
- A Settings page to change what Memento may track (location, weather, mood, activity), move the Home Zone, set the exclusion radius, and choose the reflection reminder time and frequency (daily, weekdays, weekends, or a weekly day), with every change saved immediately
- A review screen of simulated Moment Candidates that can be turned into Vignettes
- Validation with clear error messages, such as required titles and album names, duplicate album names, and temperatures outside a believable range
- Confirmation dialogs before anything is deleted, and short messages confirming each saved change
- Support for both portrait and landscape orientation, with unsaved form input kept when the screen rotates
## Data and Privacy
Memento keeps the user in control of what is stored:
- **Everything is device-local.** There is no backend server and no account. All Vignettes, albums, settings, and photos are stored only on the user's device.
- **Saving is always deliberate.** Nothing is saved automatically. A Vignette only exists once the user saves it, and it only contains the details the user chose to include.
- **Photos stay private.** Photos picked for a Vignette are copied into the app's private storage, so the app never needs broad access to the user's photo library.
## Tech Stack
- Native Android application written in Java
- A single Activity with Fragments for each screen
- Room (SQLite) for Vignettes, albums, and the links between them
- SharedPreferences for app settings and onboarding progress
- Google Maps SDK for Android for picking the Home Zone
- App-private file storage for photos, selected through the Android photo picker
## Project Structure
- `app/src/main/java/com/luanya/memento/`: the screens (Fragments), their adapters, and the `Vignette` and `Album` entities
- `app/src/main/java/com/luanya/memento/data/`: the Room database, DAOs, photo storage, and the sample data loader
- `app/src/main/java/com/luanya/memento/ui/components/`: reusable views such as the toolbar and the Vignette, album, and candidate cards
- `app/src/main/assets/`: sample data and sample photos
- `documentation/`: planning and design documentation
## Running the App
1. Open the project in Android Studio.
2. Run it on an emulator or device running Android API 37 or later. The Home Zone map needs an internet connection.
3. To start with sample Vignettes and albums for testing, set `isTest` to `true` in `MainActivity` and clear the app's storage before launching. With `isTest` set to `false`, the app starts empty, the way a new user would see it.
## Project Specifications
- Mobile application supporting both portrait and landscape orientation
- Multiple screens for distinct tasks
- User input collection with persistent data storage
- Error handling for invalid input and failed operations
- System messages that provide feedback on the user's actions
## Future Work
These parts of the original vision were planned but are not part of this version:
- Passive detection of Moment Candidates from location, weather, activity, motion, and elevation, using a rule-based Moment Score
- Requesting sensor permissions, with clear explanations of how each type of data improves the experience (the tracking choices in Settings are already saved)
- Using the Home Zone so familiar locations are not treated as new based on location alone
- Sending the scheduled reflection notifications (the reminder time and frequency can already be chosen in Settings)
- Live weather context through Open-Meteo
- Temporary handling of raw sensor data, deleted once it is no longer needed
## Potential Stretch Goals
- Social interactions
- More sophisticated novelty scoring, potentially using machine learning
- Advanced elevation and motion detection
- Smartwatch integration
- Heart-rate and workout context for memories
- Monthly and yearly Scrapbook retrospectives
- Additional album presentation and customization options
## Team
- Cameron Lowe
- Paul Bagaric
- Judhy Germain Bouchard