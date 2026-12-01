# LuxeVista

A comprehensive Android hotel management application built with Java and Firebase, designed for both guests and administrators to manage hotel operations seamlessly.

## Overview

LuxeVista is a full-featured hotel management system that provides:
- Guest booking and reservation management
- Room, service, and attraction browsing
- Admin dashboard for hotel operations
- Real-time analytics and reporting
- Firebase integration for authentication and data storage

## Features

### Guest Features
- **User Authentication**: Secure login and registration system
- **Room Booking**: Browse and book available hotel rooms
- **Services**: Access hotel services (spa, dining, etc.)
- **Attractions**: Discover local attractions and activities
- **Booking Management**: View and manage personal bookings
- **Profile Management**: Update user profile and preferences

### Admin Features
- **Dashboard**: Comprehensive admin panel for hotel management
- **Room Management**: Add, edit, and manage hotel rooms
- **Service Management**: Manage hotel services and amenities
- **Attraction Management**: Curate local attractions for guests
- **Booking Administration**: View and manage all guest bookings
- **Guest Management**: Monitor and manage guest information
- **Analytics**: View booking statistics and trends
- **Reports**: Generate detailed operational reports

## Tech Stack

- **Language**: Java 11
- **Platform**: Android (Min SDK 33, Target SDK 35)
- **Build System**: Gradle 8.9.1
- **Backend**: Firebase
  - Firebase Authentication
  - Cloud Firestore (all app data)
- **Image Loading**: Glide 4.16.0
- **Image uploads**: Cloudinary 2.3.1 (unsigned upload preset)

## Project Structure

```
app/src/main/java/com/example/luxevista/
├── *Activity.java       # Screens: login/register, guest detail screens, admin screens
├── BookingRepository    # Transactional booking create/status changes
├── RoleRouter           # Sends a signed-in user to the admin or guest home
├── CloudinaryUploader   # Unsigned image upload
├── ImageBinder          # Uploaded image, then bundled drawable, then placeholder
├── FirebaseManager      # Auth and Firestore access
├── fragments/           # Guest tabs: Home, Bookings, Attractions, Services, Profile
├── adapters/            # RecyclerView adapters
└── models/              # Room, Service, Attraction, Booking, BookingStatus, BookingSummary
firestore.rules          # Firestore security rules
.github/workflows/       # CI: assembleDebug + unit tests
```

## Prerequisites

- Android Studio Arctic Fox or later
- JDK 11 or higher
- Android SDK 33 or higher
- Firebase account and project setup
- Google Services configuration file

## Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd luxevista
   ```

2. **Firebase Configuration**
   - Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
   - Add an Android app to your Firebase project
   - Download `google-services.json` and place it in the `app/` directory
   - Enable Firebase Authentication (email/password) and Cloud Firestore

3. **Cloudinary Setup** (Optional)
   - Create a Cloudinary account, then add an **unsigned upload preset** (Settings > Upload). Limit it to image formats, a maximum file size and a fixed folder.
   - Add these to `local.properties` (it is git-ignored):
     ```properties
     cloudinary.cloud_name=your_cloud_name
     cloudinary.upload_preset=your_unsigned_preset
     ```
   - Never put the Cloudinary API key or secret in the app. Anything compiled into the APK can be extracted.

4. **Build the project**
   ```bash
   ./gradlew build
   ```

5. **Run the app**
   - Open the project in Android Studio
   - Connect an Android device or start an emulator
   - Click Run or use `./gradlew installDebug`

## Security rules and admin accounts

- `firestore.rules` holds the Firestore rules. Deploy them with `firebase deploy --only firestore:rules`.
- Roles come from `users/{uid}.role`. The app always registers new users as `Guest`, and the rules stop anyone changing their own role.
- Rules are tested against the Firebase emulator: `cd firestore-tests && npm ci && npm test` (needs Node and Java). CI runs the same tests.
- Bookings are only accepted at the room or service price stored in Firestore.
- To create an admin, open the user's document in the Firebase console and set `role` to exactly `Admin`.

## Configuration

### Firebase Setup
Ensure your `google-services.json` is properly configured with:
- Email/password sign-in enabled
- Firestore database created, with `firestore.rules` deployed

### Permissions
The app requires the following permissions:
- `INTERNET` - For network operations and Firebase connectivity

## Building

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Run tests
./gradlew test
```

## Version Information

- **Version Code**: 1
- **Version Name**: 1.0
- **Application ID**: com.example.luxevista

## Dependencies

Key dependencies include:
- AndroidX AppCompat, Material Design, ConstraintLayout
- Firebase BOM 33.12.0 (Auth, Firestore)
- Glide for image loading
- Cloudinary for cloud image management

See `app/build.gradle` for complete dependency list.

## License

MNSBaanu


