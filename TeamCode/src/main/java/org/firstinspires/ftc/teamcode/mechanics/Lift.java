package org.firstinspires.ftc.teamcode.mechanics;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Lift {
    public DcMotor liftMotor;

    public void init(HardwareMap hwMap) {
        liftMotor = hwMap.get(DcMotor.class, "liftMotor");

        // Use RUN_WITHOUT_ENCODER by default to ensure it runs even if no encoder is connected
        liftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        // Set to BRAKE to help hold position
        liftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void setLiftPower(double power) {
        if (liftMotor != null) {
            liftMotor.setPower(power);
        }
    }
}
