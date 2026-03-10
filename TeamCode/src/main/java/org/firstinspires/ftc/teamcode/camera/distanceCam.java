package org.firstinspires.ftc.teamcode.camera;

import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class distanceCam {

    public DistanceSensor rangeSensor;

    public void init(HardwareMap hwMap) {
        // For REV 2m Distance Sensor, use the generic DistanceSensor interface.
        // Make sure the name "sensor_range" matches your configuration.
        rangeSensor = hwMap.get(DistanceSensor.class, "sensor_range");
    }

    public double getDistance() {
        if (rangeSensor != null) {
            return rangeSensor.getDistance(DistanceUnit.CM);
        }
        return 0;
    }
}
