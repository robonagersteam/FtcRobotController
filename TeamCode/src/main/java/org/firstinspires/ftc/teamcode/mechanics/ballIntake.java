package org.firstinspires.ftc.teamcode.mechanics;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class ballIntake {

public DcMotor ballIntake;

public void init(HardwareMap hwMap) {
ballIntake = hwMap.get(DcMotor.class, "ballIntake");

ballIntake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
}
}
