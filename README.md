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

## Documentation

- [How it works](docs/how-it-works.md): the path from sensor to screen, and the data format the app expects.
- [Setup](docs/setup.md): the hardware you need, and how to build, install and connect the app.

## Project structure

| Path | Contents |
|---|---|
| `docs/` | Project documentation |
| `android/` | Source code of the Android app. Open this folder in Android Studio |

The main files of the app are:

| Path | Contents |
|---|---|
| `android/app/src/main/java/com/example/silvio/helloprocessing/Sketch.kt` | Bluetooth connection, data decoding, angle calculation and 3D drawing |
| `android/app/src/main/java/com/example/silvio/helloprocessing/MainActivity.kt` | Hosts the sketch and passes on permission results |
| `android/app/libs/processing-core.jar` | Processing for Android, used for the 3D graphics |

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

The Processing library in `android/app/libs/processing-core.jar` has its own license, the GNU Lesser General Public License (LGPL).
