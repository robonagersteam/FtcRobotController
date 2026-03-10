package org.firstinspires.ftc.teamcode.ColorSensor;

import com.qualcomm.robotcore.hardware.HardwareMap;

public class ballCount {
    private colorTest colorSensors = new colorTest();
    private int greenCount = 0;
    private int purpleCount = 0;

    public void init(HardwareMap hwMap) {
        colorSensors.init(hwMap);
    }

    /**
     * Updates the counts based on current sensor readings.
     * Note: This counts how many balls are currently detected.
     */
    public void updateCount() {
        int tempGreen = 0;
        int tempPurple = 0;

        // Sensor 1
        if (colorSensors.isBall1Green()) tempGreen++;
        else if (colorSensors.isBall1Purple()) tempPurple++;

        // Sensor 2
        if (colorSensors.isBall2Green()) tempGreen++;
        else if (colorSensors.isBall2Purple()) tempPurple++;

        // Sensor 3
        if (colorSensors.isBall3Green()) tempGreen++;
        else if (colorSensors.isBall3Purple()) tempPurple++;

        greenCount = tempGreen;
        purpleCount = tempPurple;
    }

    public int getGreenCount() {
        return greenCount;
    }

    public int getPurpleCount() {
        return purpleCount;
    }

    public int getTotalCount() {
        return greenCount + purpleCount;
    }

    public void resetColor() {
        greenCount = 0;
        purpleCount = 0;
    }
}
