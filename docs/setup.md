# Setup

## What you need

- An Android phone with Android 7.0 (API 24) or later and classic Bluetooth.
- A microcontroller with a motion sensor (IMU), such as an Arduino or ESP32, sending data in the [expected format](how-it-works.md#data-format).
- A Bluetooth module that supports SPP, such as the HC-05, if the board doesn't have one built in.

The firmware for the sensor board is not included in this repository.

## Running the app

1. Clone the repository and open the `android` folder in Android Studio, or build it from the command line. You need the Android SDK with platform 37, and for the command line, the `ANDROID_HOME` environment variable set to the SDK's folder:

   ```bash
   git clone https://github.com/matmss/tcc_iot_monitoramento_pisada.git
   cd tcc_iot_monitoramento_pisada/android
   ./gradlew assembleDebug
   ```

2. Install the app on the phone. It appears as **HelloProcessing**.
3. Turn on Bluetooth and pair the phone with the sensor's Bluetooth module in the Android settings.
4. Open the app and allow the permission it asks for. This is Bluetooth on Android 12 and later, and location on earlier versions, where Android requires it for Bluetooth.

The app connects to a paired device named `HC-05`. If there isn't one, it tries the first paired device it finds, so rename your module or change `PREFERRED_DEVICE_NAME` in `Sketch.kt` if it picks the wrong one.

## Setting a reference position

With a keyboard connected to the phone, press `h` to use the sensor's current orientation as the zero position, and `n` to go back to the original reference.
