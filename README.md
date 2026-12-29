# Footstep Monitoring with IoT (TCC)

An Android app that shows, in real time and in 3D, the orientation of a motion sensor placed in a shoe. The sensor board sends its readings to the phone over Bluetooth.

This is the final project (TCC) for a program in Embedded Systems and IoT: *monitoramento de pisada segundo sensores inseridos em calçado* (footstep monitoring using sensors placed in footwear).

## Purpose

The way a foot tilts and turns during a step is hard to see with the naked eye. The project's goal is to capture that movement with a small sensor inside the shoe and make it visible on a phone, without cameras or lab equipment.

This repository contains the Android app, which covers the receiving and display side of that goal:

- Receives orientation data from the sensor board over Bluetooth.
- Converts it into yaw, pitch and roll angles.
- Draws a 3D block that moves the same way as the sensor.

It is a live viewer and a base for further work. It doesn't yet detect steps, classify the type of footstep or save any data.

## How it works

```mermaid
flowchart LR
    A[Motion sensor in the shoe] --> B[Microcontroller]
    B --> C[Bluetooth module, e.g. HC-05]
    C -->|Quaternions as text| D[Android app]
    D --> E[Angles and 3D view]
```

1. The board combines the sensor readings into a **quaternion**, four numbers that describe an orientation in 3D.
2. It sends one quaternion per line over classic Bluetooth, using the Serial Port Profile (SPP).
3. The app reads the lines on a background thread. If drawing falls behind, it drops the oldest ones so the view stays current.
4. Each quaternion is converted to angles, which are shown on screen and used to rotate the 3D block.

### Data format

Each line has four comma-separated values, `q0,q1,q2,q3`. Each value is a 32-bit float written as 8 hex characters, least significant byte first. For example, this is the sensor at rest in its reference position (1, 0, 0, 0):

```
0000803F,00000000,00000000,00000000
```

This is the format used by the FreeIMU library's quaternion example.

## What you need

- An Android phone with Android 7.0 (API 24) or later and classic Bluetooth.
- A microcontroller with a motion sensor (IMU), such as an Arduino or ESP32, sending data in the format above.
- A Bluetooth module that supports SPP, such as the HC-05, if the board doesn't have one built in.

The firmware for the sensor board is not included in this repository.

## Running the app

1. Clone the repository and open it in Android Studio, or build it from the command line. You need the Android SDK with platform 37, and for the command line, the `ANDROID_HOME` environment variable set to the SDK's folder:

   ```bash
   git clone https://github.com/matmss/tcc_iot_monitoramento_pisada.git
   cd tcc_iot_monitoramento_pisada
   ./gradlew assembleDebug
   ```

2. Install the app on the phone. It appears as **HelloProcessing**.
3. Turn on Bluetooth and pair the phone with the sensor's Bluetooth module in the Android settings.
4. Open the app and allow the permission it asks for. This is Bluetooth on Android 12 and later, and location on earlier versions, where Android requires it for Bluetooth.

The app connects to a paired device named `HC-05`. If there isn't one, it tries the first paired device it finds, so rename your module or change `PREFERRED_DEVICE_NAME` in `Sketch.kt` if it picks the wrong one.

### Setting a reference position

With a keyboard connected to the phone, press `h` to use the sensor's current orientation as the zero position, and `n` to go back to the original reference.

## Project structure

| Path | Contents |
|---|---|
| `app/src/main/java/com/example/silvio/helloprocessing/Sketch.kt` | Bluetooth connection, data decoding, angle calculation and 3D drawing |
| `app/src/main/java/com/example/silvio/helloprocessing/MainActivity.kt` | Hosts the sketch and passes on permission results |
| `app/libs/processing-core.jar` | Processing for Android, used for the 3D graphics |

The app is written in Kotlin. It was started in 2019 in Java and moved to Kotlin and current Android tools in 2026.

## Known limitations

- The app shows orientation only. It doesn't measure foot pressure, count steps or analyze gait.
- Nothing is recorded, so a session can't be reviewed later.
- It reads one sensor at a time, so it can't show both feet.
- Connection problems are written to the Android log but not shown on screen. The app tries to connect once, so reopen it to try again.
- Setting the reference position needs a keyboard, because there is no on-screen button for it.
- There are no automated tests for the app's own logic.

## Credits

- The 3D viewer is adapted from the FreeIMU quaternion example by [Fabio Varesano](https://www.varesano.net/blog/fabio/ahrs-sensor-fusion-orientation-filter-3d-graphical-rotating-cube), as edited by Antonio Hermida Vazquez in 2013. The original is licensed under GPL version 3.
- The block's shape comes from Dave Bollinger's Texture Cube example for Processing.
- The angle formulas follow Sebastian Madgwick's report *An efficient orientation filter for inertial and inertial/magnetic sensor arrays*.

## License

This project is licensed under the GNU General Public License, version 3 only. See [LICENSE](LICENSE) for the full text. You can use, change and share it, but if you distribute it or a modified version, you must make the source available under the same license. It comes with no warranty.

The 3D viewer is a modified version of code that is Copyright (C) 2011 Fabio Varesano. It was changed in 2026 to run in Kotlin on Android and to read data over Bluetooth instead of a serial port.

The Processing library in `app/libs/processing-core.jar` has its own license, the GNU Lesser General Public License (LGPL).
