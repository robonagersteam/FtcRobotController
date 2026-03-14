package org.firstinspires.ftc.teamcode.ColorSensor;

import android.graphics.Color;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.SwitchableLight;

public class colorTest {
    public NormalizedColorSensor colorSensor1;
    public NormalizedColorSensor colorSensor2;
    public NormalizedColorSensor colorSensor3;
    private final float gain = 2;
    public NormalizedRGBA colors1;
    public NormalizedRGBA colors2;
    public NormalizedRGBA colors3;

    public void init(HardwareMap hwMap) {
        colorSensor1 = hwMap.get(NormalizedColorSensor.class, "color_sensor1");
        colorSensor2 = hwMap.get(NormalizedColorSensor.class, "color_sensor2");
        colorSensor3 = hwMap.get(NormalizedColorSensor.class, "color_sensor3");

        colorSensor1.setGain(gain);
        colorSensor2.setGain(gain);
        colorSensor3.setGain(gain);

        if (colorSensor1 instanceof SwitchableLight) ((SwitchableLight) colorSensor1).enableLight(true);
        if (colorSensor2 instanceof SwitchableLight) ((SwitchableLight) colorSensor2).enableLight(true);
        if (colorSensor3 instanceof SwitchableLight) ((SwitchableLight) colorSensor3).enableLight(true);
    }

    public boolean isBall1Green() { return isBallGreen(colorSensor1); }
    public boolean isBall2Green() { return isBallGreen(colorSensor2); }
    public boolean isBall3Green() { return isBallGreen(colorSensor3); }

    public boolean isBall1Purple() { return isBallPurple(colorSensor1); }
    public boolean isBall2Purple() { return isBallPurple(colorSensor2); }
    public boolean isBall3Purple() { return isBallPurple(colorSensor3); }

    private boolean isBallGreen(NormalizedColorSensor sensor) {
        if (sensor == null) return false;
        NormalizedRGBA colors = sensor.getNormalizedColors();
        float[] hsv = new float[3];
        Color.colorToHSV(colors.toColor(), hsv);
        float hue = hsv[0];
        float saturation = hsv[1];
        float value = hsv[2];

        return (saturation > 0.2 && value > 0.05 && hue > 90 && hue < 150);
    }

    private boolean isBallPurple(NormalizedColorSensor sensor) {
        if (sensor == null) return false;
        NormalizedRGBA colors = sensor.getNormalizedColors();
        float[] hsv = new float[3];
        Color.colorToHSV(colors.toColor(), hsv);
        float hue = hsv[0];
        float saturation = hsv[1];
        float value = hsv[2];

        // Purple hue is typically between 200 and 300
        return (saturation > 0.2 && value > 0.05 && hue > 180 && hue < 300);

    }
    public void update() {
        if (colorSensor1 != null) colors1 = colorSensor1.getNormalizedColors();
        if (colorSensor2 != null) colors2 = colorSensor2.getNormalizedColors();
        if (colorSensor3 != null) colors3 = colorSensor3.getNormalizedColors();
    }
}
