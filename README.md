# Wearable Device for Walking Monitoring (TCC)

A wearable prototype that uses motion sensors on the shoes to monitor how a person walks. This repository contains the project's Android app, which shows a sensor's orientation in real time and in 3D, together with the proposal and the paper.

This is the final project (TCC) of a specialization program in Embedded Systems and Internet of Things at Universidade Positivo, presented in November 2019 under the title *Dispositivo Vestível para Monitoramento de Caminhada*.

- **Authors:** Matheus Mendes da Silva Santos and Silvio Pereira Guedes
- **Advisor:** Felipe Przysiada

## Purpose

The foot is the body's first contact with the ground, so the way a person steps affects how the whole body absorbs impact. Health professionals use this information to assess posture and recommend footwear, and runners use it to improve technique and reduce the risk of injury.

The project's goal is a simple device, worn on the shoe, that records a person's walking or running with little effort on their part. It provides the foot's position, angle and acceleration for a physiotherapist or physical education professional to interpret.

## The solution

The prototype described in the paper has two identical sets, one for each foot, attached to the top of the shoe or to the ankle:

| Part | Role |
|---|---|
| ESP32 (NodeMCU) | Reads the sensor, processes the data and sends it over Bluetooth |
| MPU6050 | Measures acceleration and rotation on three axes each |
| 3.7 V battery | Powers the set |
| TP4056 | Charges the battery |

It works in four steps:

1. **Calibrate:** with the device in place, the current position is set as zero.
2. **Capture:** the sensor data from each foot is combined into a quaternion, which describes its orientation in 3D.
3. **Send:** the data goes over Bluetooth to a program built with Processing.
4. **Show:** the program draws both legs as a stick figure that follows the person's movement, and calculates the walking measurements.

In a short simulated walk in a controlled environment, the prototype measured the number of steps, the duration of each step, the cadence and the distance covered.

## What is in this repository

The two-leg program and the ESP32 firmware used in the paper are not included. The Android app covers the receiving and display part for one sensor:

| Feature | Prototype in the paper | This Android app |
|---|---|---|
| Receives orientation over Bluetooth | Yes | Yes |
| Shows quaternion and angles (yaw, pitch, roll) | Yes | Yes |
| 3D view of the sensor | Yes | Yes |
| Sets a zero position | Yes | Yes, with a keyboard |
| Number of sensors | Two, one per foot | One |
| Shows acceleration and rotation values | Yes | No |
| Stick figure of the legs | Yes | No |
| Step count, step duration, cadence and distance | Yes | No |

## Documentation

- [Paper](docs/Dispositivo%20Vest%C3%ADvel%20para%20Monitoramento%20de%20Caminhada.pdf) (PDF, in Portuguese): theory, prototype, experiments and results.
- [Project proposal](docs/Proposta%20-%20T%C3%AAnis.docx) (Word, in Portuguese): the problem, goals and planned solution. Some of the plans changed during development.
- [How it works](docs/how-it-works.md): the path from sensor to screen in the Android app, and the data format it expects.
- [Setup](docs/setup.md): the hardware you need, and how to build, install and connect the app.

## Project structure

| Path | Contents |
|---|---|
| `docs/` | Proposal, paper and technical documentation |
| `android/` | Source code of the Android app. Open this folder in Android Studio |

The main files of the app are:

| Path | Contents |
|---|---|
| `android/app/src/main/java/com/example/silvio/helloprocessing/Sketch.kt` | Bluetooth connection, data decoding, angle calculation and 3D drawing |
| `android/app/src/main/java/com/example/silvio/helloprocessing/MainActivity.kt` | Hosts the sketch and passes on permission results |
| `android/app/libs/processing-core.jar` | Processing for Android, used for the 3D graphics |

The app is written in Kotlin. It was started in 2019 in Java and moved to Kotlin and current Android tools in 2026.

## Known limitations of the app

- It shows orientation only. It doesn't count steps, measure foot pressure or identify the type of footstep.
- It reads one sensor at a time, so it can't show both feet.
- Nothing is recorded, so a session can't be reviewed later.
- Connection problems are written to the Android log but not shown on screen. The app tries to connect once, so reopen it to try again.
- Setting the reference position needs a keyboard, because there is no on-screen button for it.
- There are no automated tests for the app's own logic.

## Future work

The paper suggests two next steps:

- Use the third axis (z) to identify the type of footstep.
- Calculate walking speed from the change in angle and the duration of each movement.

For the app, the natural next step is to bring in the features of the paper's prototype: a second sensor, the stick figure and the step measurements.

## Credits

- The 3D viewer is adapted from the FreeIMU quaternion example by [Fabio Varesano](https://www.varesano.net/blog/fabio/ahrs-sensor-fusion-orientation-filter-3d-graphical-rotating-cube), as edited by Antonio Hermida Vazquez in 2013. The original is licensed under GPL version 3.
- The block's shape comes from Dave Bollinger's Texture Cube example for Processing.
- The angle formulas follow Sebastian Madgwick's report *An efficient orientation filter for inertial and inertial/magnetic sensor arrays*.

## License

This project is licensed under the GNU General Public License, version 3 only. See [LICENSE](LICENSE) for the full text. You can use, change and share it, but if you distribute it or a modified version, you must make the source available under the same license. It comes with no warranty.

The 3D viewer is a modified version of code that is Copyright (C) 2011 Fabio Varesano. It was changed in 2026 to run in Kotlin on Android and to read data over Bluetooth instead of a serial port.

The Processing library in `android/app/libs/processing-core.jar` has its own license, the GNU Lesser General Public License (LGPL).
