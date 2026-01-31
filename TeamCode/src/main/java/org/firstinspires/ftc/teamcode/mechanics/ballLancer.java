package org.firstinspires.ftc.teamcode.mechanics;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class ballLancer {
    public DcMotor ballLauncher;

    public void init(HardwareMap hwMap) {
        ballLauncher = hwMap.get(DcMotor.class, "ballLauncher");
        ballLauncher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    public void setLauncherPower(double power) {
        if (ballLauncher != null) {
            ballLauncher.setPower(power);
        }
    }
}
