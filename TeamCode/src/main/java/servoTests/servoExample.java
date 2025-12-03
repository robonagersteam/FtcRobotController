package servoTests;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class servoExample {

    private CRServo servoRot0;
    private CRServo servoRot1;


    public void init(HardwareMap hwMap) {

        servoRot0 = hwMap.get(CRServo.class, "servo_rot_zero");
        servoRot1 = hwMap.get(CRServo.class, "servo_rot_one");
    }

    public void setServoRot0(double power) {
        servoRot0.setPower(power);
    }

    public void setServoRot1(double power) {
        servoRot1.setPower(power);
    }
}
