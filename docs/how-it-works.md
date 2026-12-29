# How it works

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

## Data format

Each line has four comma-separated values, `q0,q1,q2,q3`. Each value is a 32-bit float written as 8 hex characters, least significant byte first. For example, this is the sensor at rest in its reference position (1, 0, 0, 0):

```
0000803F,00000000,00000000,00000000
```

This is the format used by the FreeIMU library's quaternion example.
