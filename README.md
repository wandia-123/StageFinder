# StageFinder – Matatu Stage Finder for DeKUT

StageFinder is an Android application developed using Java and Google Maps SDK. It helps users locate matatu stages around Dedan Kimathi University of Technology (DeKUT), view nearby campus locations and identify the nearest matatu stage using their current location.

## Features

- **Matatu Stage Locations:** Displays five matatu stages on Google Maps.
- **Location Access:** Requests permission to access the user's current location.
- **Nearest Stage Finder:** Calculates the distance to the nearest matatu stage and highlights it on the map.
- **Distance Display:** Shows the distance to the nearest stage and the university library.
- **Place Search:** Allows users to search for places by name using Geocoder.
- **Map Types:** Supports Normal, Satellite, Hybrid and Terrain map views.
- **Route Information:** Displays route information in the stage marker details.

## Technologies Used

- Java
- Android Studio
- Google Maps SDK
- Fused Location Provider API
- Android Geocoder
- XML
- Gradle

## Project Structure

```text
StageFinder/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/stagefinder/
│           │   ├── MainActivity.java
│           │   └── Stage.java
│           │
│           ├── res/
│           │   └── layout/
│           │       └── activity_main.xml
│           │
│           └── AndroidManifest.xml
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Requirements

To run this project, you need:

- Android Studio
- Android SDK
- Java development environment
- Google Maps API key
- An Android device or emulator

## Installation and Setup

1. Clone the repository:

```bash
git clone https://github.com/wandia-123/StageFinder.git
```

2. Open the project in Android Studio.

3. Configure your Google Maps API key in your local project configuration. The project uses the `MAPS_API_KEY` property.

4. Ensure the Google Maps SDK is enabled for your API key in Google Cloud Console.

5. Allow location permissions when prompted by the application.

6. Build and run the application on an Android device or emulator.

**Note:** Do not upload your actual Google Maps API key or `local.properties` file to GitHub.

## How to Use

1. Launch StageFinder.
2. Grant location permission to enable location-based features.
3. View the available matatu stages on the map.
4. Select a stage marker to view its name and route information.
5. Check the nearest stage and its distance from your current location.
6. Use the search bar to find a place.
7. Use the map type button to switch between the four available map views.

## Developer

Developed as an Android Maps and Locations practical project for learning and applying Android development concepts using Java and Google Maps SDK.

## Repository

[StageFinder – GitHub](https://github.com/wandia-123/StageFinder)
