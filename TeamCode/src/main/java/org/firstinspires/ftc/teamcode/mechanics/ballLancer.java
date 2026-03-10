package org.firstinspires.ftc.teamcode.mechanics;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class ballLancer {
    public DcMotorEx ballLauncher;

    public void init(HardwareMap hwMap) {
        ballLauncher = hwMap.get(DcMotorEx.class, "ballLauncher");
        // Using RUN_USING_ENCODER is required for getVelocity() to work properly with internal PID
        ballLauncher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    public void setLauncherPower(double power) {
        if (ballLauncher != null) {
            ballLauncher.setPower(power);
        }
    }
}
