# Task - Stay Organized and Productive

A simple, elegant Android task management app built with Java and Material Design. Keep track of your daily tasks with a clean, intuitive interface.

## Features

✨ **Simple Task Management**
- Add new tasks with one tap
- Delete completed tasks with the checkmark button
- View all your tasks in a clean, organized list
- Sound effects for add and done actions

🎨 **Customizable Theme System**
- Full-screen theme customizer with 8 color fields
- Customize: Title background, app background, text colors, boxes, SVG icons, and status bar
- Enter hex color codes directly (without #)
- Reset to defaults option
- All color changes persist across app restarts

🎨 **Modern Design**
- Beautiful gradient header with customizable colors
- Dark theme optimized for easy viewing
- Crisp SVG icons for all actions
- Smooth animations when deleting tasks

💾 **Persistent Storage**
- Tasks are automatically saved to your device
- Theme colors persist even after closing the app
- Your data stays private on your device
- SharedPreferences for secure local storage

## Screenshots

![Task App Screenshot](TaskScreenshot.jpg)

![Task App Theme Customizer](screenshot2.jpeg)

## Download

You can download the release APK and install it directly on your Android device:

1. Download `Task.apk` from the releases
2. Transfer the file to your Android device
3. Open the file and tap "Install"
4. Grant the necessary permissions
5. Launch the app and start managing your tasks!

## Installation from APK

- Minimum Android Version: Android 7.0 (API 24)
- Target Android Version: Android 14 (API 34)
- File Size: ~5.7 MB

## How to Use

1. **Add a Task:** Type in the text field "What needs to be done?" and tap the plus button
2. **Delete a Task:** Tap the checkmark icon on any task to remove it
3. **View Tasks:** All your tasks appear in the list below the input field
4. **Customize Theme:** Tap the settings icon (⚙️) in the top-right corner to open the full-screen theme customizer
   - Enter 6-digit hex color codes (without #) for each customizable element
   - Click **Save** to apply changes
   - Click **Reset** to restore default colors
   - Use the back arrow to close without saving

## Tech Stack

- **Language:** Java
- **Build System:** Gradle
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 34 (Android 14)
- **Libraries:**
  - AndroidX AppCompat
  - Material Design Components

## Architecture

- Programmatic UI layout (no XML layouts)
- Custom ArrayAdapter for task rendering
- SharedPreferences for data persistence
- Material Design color palette

## Project Structure

```
app/src/main/
├── java/com/example/task/
│   ├── MainActivity.java (Main app activity)
│   ├── ThemeManager.java (Theme color management)
│   └── ThemeDialog.java (Full-screen theme customizer)
├── res/
│   ├── drawable/
│   │   ├── add96.xml (SVG add button icon)
│   │   ├── done96.xml (SVG checkmark icon)
│   │   ├── back96.xml (SVG back arrow icon)
│   │   ├── setting96.xml (SVG settings icon)
│   │   └── theme96.xml (SVG theme icon)
│   ├── raw/
│   │   ├── add.wav (Add button sound)
│   │   └── done.wav (Done button sound)
│   ├── mipmap/
│   │   └── icon.png (app icon)
│   └── values/
│       ├── colors.xml
│       └── styles.xml
```

## Building from Source

Clone the repository and build with Gradle:

```bash
git clone https://github.com/oritsu7/Task.git
cd Task
./gradlew assembleRelease
```

The signed release APK will be located at:
```
app/build/outputs/apk/release/Task.apk
```

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Author

Created with ❤️ by Ansh Vardhan Yadav
---

**Get organized. Stay productive. Use Task.**