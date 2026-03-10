package org.firstinspires.ftc.teamcode.servoTests;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class servoExample {

    private Servo servo2;
    private Servo servo3;
    private Servo servo0;
    private CRServo servoRot1;
    private Servo servo4;



    public void init(HardwareMap hwMap) {


        servo2= hwMap.get(Servo.class, "servo_Kick2");
        servo3 = hwMap.get(Servo.class, "servo_Kick3");
        servo4 = hwMap.get(Servo.class,"servo_Kick4");
        servoRot1 = hwMap.get(CRServo.class,"servoRot_TopSpinner1");
        servo0 = hwMap.get(Servo.class,"servo_top_angle0");
    }
    //ball kicker
    public void setServo2(double position) {
        servo2.setPosition(position);
    }
    public double getServo2() {
        return servo2.getPosition();
    }
    public void setServo3(double position) {
        servo3.setPosition(position);
    }
    public double getServo3() {
        return servo3.getPosition();
    }
    //ball kick
    public void setServo0(double position) {
        servo0.setPosition(position);

    }
    public double getServo0() {
        return servo0.getPosition();
    }
    //top spinner
    public void setServoRot1(double power) {
        servoRot1.setPower(power);
    }

    //throw angle on the top
    public void setServo4(double position) {
        servo4.setPosition(position);
    }
    public double getServo4() {
        return servo4.getPosition();
    }
}
