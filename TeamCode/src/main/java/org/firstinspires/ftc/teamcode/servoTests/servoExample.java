package org.firstinspires.ftc.teamcode.servoTests;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class servoExample {

    private CRServo servoRot2;
    private CRServo servoRot3;
    private Servo servo0;
    private CRServo servoRot1;
    private Servo servo4;

    private  CRServo servoRot5;


    public void init(HardwareMap hwMap) {


        servoRot2= hwMap.get(CRServo.class, "servo_rot_two");
        servoRot3 = hwMap.get(CRServo.class, "servo_rot_three");
        servo0 = hwMap.get(Servo.class,"servo_zero");
        servoRot1 = hwMap.get(CRServo.class,"servo_rot_one");
        servo4 = hwMap.get(Servo.class,"servo_four");
    }
    // ball spinner
    public void setServoRot2(double power) {
        servoRot2.setPower(power);
    }
    public void setServoRot3(double power) {
        servoRot3.setPower(power);
    }



    //ball kicker
    public void setServo0(double position) {
        servo0.setPosition(position);

    }
    //top spinner
    public void setServoRot1(double power) {
        servoRot1.setPower(power);
    }

    //throw angle on the top
    public void setServo4(double position) {
        servo4.setPosition(position);
    }
}
