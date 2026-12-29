/*
 * Visualize a cube which assumes the orientation described in a quaternion
 * coming from an IMU sensor board.
 *
 * Copyright (C) 2011 Fabio Varesano - http://www.varesano.net/
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the version 3 GNU General Public License as
 * published by the Free Software Foundation.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 * Edited by Antonio Hermida Vazquez, Aug 2013.
 * Modified in 2026: translated to Kotlin, adapted to run on Android, and
 * changed to read data over Bluetooth instead of a serial port.
 */
package com.example.silvio.helloprocessing

import android.Manifest
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.os.Build
import android.util.Log
import processing.core.PApplet
import processing.core.PConstants
import processing.core.PFont
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.concurrent.thread

/**
 * Visualizes the orientation described by a quaternion streamed from an
 * IMU-equipped IoT sensor board (e.g. an Arduino/ESP32 running a FreeIMU
 * sketch) over a classic Bluetooth SPP connection to a paired module such
 * as an HC-05.
 *
 * Ported from Fabio Varesano's desktop FreeIMU_quaternion Processing
 * example (adapted by Antonio Hermida Vazquez, 2013): the original relied
 * on a desktop COM-port `Serial` object, which doesn't exist on Android,
 * so it is replaced here with an Android `BluetoothSocket` reader.
 */
class Sketch : PApplet() {

    companion object {
        private const val TAG = "Sketch"
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
        private const val PREFERRED_DEVICE_NAME = "HC-05"
        private const val VIEW_SIZE_X = 800
        private const val VIEW_SIZE_Y = 600
    }

    private val q = floatArrayOf(1f, 0f, 0f, 0f)
    private var hq: FloatArray? = null
    private val euler = FloatArray(3) // psi, theta, phi

    private var font: PFont? = null

    private var bluetoothSocket: BluetoothSocket? = null
    private var reader: BufferedReader? = null
    private val incomingLines = ConcurrentLinkedQueue<String>()
    @Volatile private var connecting = false

    override fun settings() {
        size(VIEW_SIZE_X, VIEW_SIZE_Y, PConstants.P3D)
    }

    override fun setup() {
        fill(255f)
        stroke(44f, 48f, 32f)

        // The bundled Processing core has no .vlw font file to load, so build one
        // from a system font instead.
        font = createFont("SansSerif", 20f)

        val permission = bluetoothPermission()
        if (hasPermission(permission)) {
            connectBluetooth()
        } else {
            requestPermission(permission, "bluetoothPermissionCallback")
        }
    }

    private fun bluetoothPermission(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Manifest.permission.BLUETOOTH_CONNECT
        else Manifest.permission.ACCESS_FINE_LOCATION

    /** Callback invoked by Processing once the user answers the permission prompt. */
    fun bluetoothPermissionCallback(granted: Boolean) {
        if (granted) {
            connectBluetooth()
        } else {
            Log.w(TAG, "Bluetooth permission denied; cannot stream IMU data")
        }
    }

    private fun connectBluetooth() {
        if (connecting || bluetoothSocket != null) return
        connecting = true
        thread(name = "bluetooth-connect") {
            try {
                val manager = activity.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
                val adapter = manager.adapter
                if (adapter == null || !adapter.isEnabled) {
                    Log.w(TAG, "Bluetooth is unavailable or disabled")
                    return@thread
                }

                @Suppress("MissingPermission")
                val bondedDevices = adapter.bondedDevices
                val device = bondedDevices.firstOrNull { it.name == PREFERRED_DEVICE_NAME }
                    ?: bondedDevices.firstOrNull()
                if (device == null) {
                    Log.w(TAG, "No paired Bluetooth device found; pair the IMU module first")
                    return@thread
                }

                @Suppress("MissingPermission")
                val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
                @Suppress("MissingPermission")
                socket.connect()
                bluetoothSocket = socket
                reader = BufferedReader(InputStreamReader(socket.inputStream))
                Log.i(TAG, "Connected to ${device.name}")
                listenForLines()
            } catch (e: IOException) {
                Log.e(TAG, "Failed to connect to IMU over Bluetooth", e)
                closeBluetooth()
            } finally {
                connecting = false
            }
        }
    }

    private fun listenForLines() {
        val activeReader = reader ?: return
        try {
            while (bluetoothSocket?.isConnected == true) {
                val line = activeReader.readLine() ?: break
                incomingLines.add(line)
                // Keep only the freshest lines if draw() falls behind the input stream.
                while (incomingLines.size > 4) incomingLines.poll()
            }
        } catch (e: IOException) {
            Log.e(TAG, "Lost connection to IMU", e)
        } finally {
            closeBluetooth()
        }
    }

    private fun closeBluetooth() {
        try {
            reader?.close()
        } catch (e: IOException) {
            // Already closing; nothing to act on.
        }
        try {
            bluetoothSocket?.close()
        } catch (e: IOException) {
            // Already closing; nothing to act on.
        }
        reader = null
        bluetoothSocket = null
    }

    private fun decodeFloat(inString: String): Float {
        if (inString.length != 8) return 0f
        val bytes = ByteArray(4) { i -> unhex(inString.substring(i * 2, i * 2 + 2)).toByte() }
        val bits = (bytes[3].toInt() shl 24) or
            ((bytes[2].toInt() and 0xff) shl 16) or
            ((bytes[1].toInt() and 0xff) shl 8) or
            (bytes[0].toInt() and 0xff)
        return Float.fromBits(bits)
    }

    /** q1,q2,q3,q4 arrive as one comma-separated, hex-encoded line per frame. */
    private fun readQ() {
        val line = incomingLines.poll() ?: return
        val parts = split(line, ",")
        if (parts.size >= 4) {
            q[0] = decodeFloat(parts[0])
            q[1] = decodeFloat(parts[1])
            q[2] = decodeFloat(parts[2])
            q[3] = decodeFloat(parts[3])
        }
    }

    // Cube faces, adapted from Dave Bollinger's Texture Cube: the original textured
    // each face with board photos that aren't bundled with this project, so plain
    // fills stand in for the textures instead.

    private fun topBoard() {
        beginShape(PConstants.QUADS)
        fill(200f, 40f, 40f)
        vertex(-20f, -1f, -15f)
        vertex(20f, -1f, -15f)
        vertex(20f, -1f, 15f)
        vertex(-20f, -1f, 15f)
        endShape()
    }

    private fun bottomBoard() {
        beginShape(PConstants.QUADS)
        fill(40f, 200f, 40f)
        vertex(-20f, 1f, 15f)
        vertex(20f, 1f, 15f)
        vertex(20f, 1f, -15f)
        vertex(-20f, 1f, -15f)
        endShape()
    }

    private fun sideBoardA() {
        beginShape(PConstants.QUADS)
        fill(40f, 40f, 200f)
        // +Z "front" face
        vertex(-20f, -1f, 15f)
        vertex(20f, -1f, 15f)
        vertex(20f, 1f, 15f)
        vertex(-20f, 1f, 15f)
        // -Z "back" face
        vertex(20f, -1f, -15f)
        vertex(-20f, -1f, -15f)
        vertex(-20f, 1f, -15f)
        vertex(20f, 1f, -15f)
        endShape()
    }

    private fun sideBoardB() {
        beginShape(PConstants.QUADS)
        fill(200f, 200f, 40f)
        // +X "right" face
        vertex(20f, -1f, 15f)
        vertex(20f, -1f, -15f)
        vertex(20f, 1f, -15f)
        vertex(20f, 1f, 15f)
        // -X "left" face
        vertex(-20f, -1f, -15f)
        vertex(-20f, -1f, 15f)
        vertex(-20f, 1f, 15f)
        vertex(-20f, 1f, -15f)
        endShape()
    }

    private fun drawCube() {
        pushMatrix()
        translate(VIEW_SIZE_X / 2f, VIEW_SIZE_Y / 2f + 50f, 0f)
        scale(10f)

        // https://www.varesano.net/blog/fabio/ahrs-sensor-fusion-orientation-filter-3d-graphical-rotating-cube
        rotateZ(-euler[2])
        rotateX(-euler[1])
        rotateY(-euler[0])

        topBoard()
        bottomBoard()
        sideBoardA()
        sideBoardB()

        popMatrix()
    }

    override fun draw() {
        background(0)

        readQ()

        val home = hq
        if (home != null) {
            quaternionToEuler(quatProd(home, q), euler)
            text("Disable home position by pressing \"n\"", 20f, VIEW_SIZE_Y - 30f)
        } else {
            quaternionToEuler(q, euler)
            text("Point the IMU's X axis to your screen then press \"h\"", 20f, VIEW_SIZE_Y - 30f)
        }

        textFont(font, 20f)
        textAlign(PConstants.LEFT, PConstants.TOP)
        text("Q:\n${q[0]}\n${q[1]}\n${q[2]}\n${q[3]}", 20f, 20f)
        text(
            "Euler Angles:\nYaw (psi)   : ${degrees(euler[0])}\n" +
                "Pitch (theta): ${degrees(euler[1])}\n" +
                "Roll (phi)   : ${degrees(euler[2])}",
            200f, 20f
        )

        drawCube()
    }

    override fun keyPressed() {
        when (key) {
            'h' -> {
                println("pressed h")
                // hq becomes the conjugate of the current reading, so future frames
                // are expressed relative to this "home" orientation.
                hq = quatConjugate(q)
            }
            'n' -> {
                println("pressed n")
                hq = null
            }
        }
    }

    // See Sebastian O.H. Madgwick's report, "An efficient orientation filter for
    // inertial and inertial/magnetic sensor arrays", Chapter 2: Quaternion representation.
    private fun quaternionToEuler(q: FloatArray, euler: FloatArray) {
        euler[0] = atan2(2 * q[1] * q[2] - 2 * q[0] * q[3], 2 * q[0] * q[0] + 2 * q[1] * q[1] - 1) // psi
        euler[1] = -asin(2 * q[1] * q[3] + 2 * q[0] * q[2]) // theta
        euler[2] = atan2(2 * q[2] * q[3] - 2 * q[0] * q[1], 2 * q[0] * q[0] + 2 * q[3] * q[3] - 1) // phi
    }

    private fun quatProd(a: FloatArray, b: FloatArray): FloatArray = floatArrayOf(
        a[0] * b[0] - a[1] * b[1] - a[2] * b[2] - a[3] * b[3],
        a[0] * b[1] + a[1] * b[0] + a[2] * b[3] - a[3] * b[2],
        a[0] * b[2] - a[1] * b[3] + a[2] * b[0] + a[3] * b[1],
        a[0] * b[3] + a[1] * b[2] - a[2] * b[1] + a[3] * b[0]
    )

    private fun quatConjugate(quat: FloatArray): FloatArray =
        floatArrayOf(quat[0], -quat[1], -quat[2], -quat[3])

    override fun onDestroy() {
        closeBluetooth()
        super.onDestroy()
    }
}
