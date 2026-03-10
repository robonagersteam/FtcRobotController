package org.firstinspires.ftc.teamcode.movement;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;


public class OmniWheelsTest {

    private DcMotor frontLeftMotor, backLeftMotor, frontRightMotor, backRightMotor;

    public IMU imu;

    public void init(HardwareMap hwMap) {
        //set up
        frontLeftMotor = hwMap.get(DcMotor.class, "front_left_drive");
        backLeftMotor = hwMap.get(DcMotor.class, "back_left_drive");
        frontRightMotor = hwMap.get(DcMotor.class, "front_right_drive");
        backRightMotor = hwMap.get(DcMotor.class, "back_right_drive");

        //set direction of each motor
        frontLeftMotor.setDirection(DcMotor.Direction.REVERSE);
        backLeftMotor.setDirection(DcMotor.Direction.REVERSE);

        //set encoder - Changed to RUN_WITHOUT_ENCODER to not rely on them
        frontLeftMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeftMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRightMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRightMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        imu = hwMap.get(IMU.class, "imu");

        //setting up contror hub orientationeer
        RevHubOrientationOnRobot Revorientation = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                RevHubOrientationOnRobot.UsbFacingDirection.UP);

        imu.initialize(new IMU.Parameters(Revorientation));
    }

    //Math for omni wheels
    public void drive(double forward, double strafe, double rotate) {
        double frontLeftPower = forward + strafe + rotate;
        double backLeftPower = forward - strafe + rotate;
        double frontRightPower = forward - strafe - rotate;
        double backRightPower = forward + strafe - rotate;

        //This are the max values
        double maxPower = 1.0;
        double maxSpeed = 1.0; //You can control the speed with this one

        //cheks who has highest power
        maxPower = Math.max(maxPower, Math.abs(frontLeftPower));
        maxPower = Math.max(maxPower, Math.abs(backLeftPower));
        maxPower = Math.max(maxPower, Math.abs(frontRightPower));
        maxPower = Math.max(maxPower, Math.abs(backRightPower));

        //For the maxSpeed
        frontLeftMotor.setPower(maxSpeed * (frontLeftPower / maxPower));
        backLeftMotor.setPower(maxSpeed * (backLeftPower / maxPower));
        frontRightMotor.setPower(maxSpeed * (frontRightPower / maxPower));
        backRightMotor.setPower(maxSpeed * (backRightPower / maxPower));

    }

    //this is so the robot is oriented with the field and not itself
    //it will make it a lot easier for the drivers
    public void driveFieldRelative(double axial, double lateral, double yaw) {
        double botHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        driveFieldRelative(axial, lateral, yaw, botHeading);
    }

    public void driveFieldRelative(double axial, double lateral, double yaw, double botHeadingRadians) {
        // Rotate the movement direction counter to the bot's rotation
        double rotX = lateral * Math.cos(-botHeadingRadians) - axial * Math.sin(-botHeadingRadians);
        double rotY = lateral * Math.sin(-botHeadingRadians) + axial * Math.cos(-botHeadingRadians);

        rotX = rotX * 1.1;  // Counteract imperfect strafing

        // Combine the joystick requests for each axis-motion to determine each wheel's power.
        double frontLeftPower = rotY + rotX + yaw;
        double frontRightPower = rotY - rotX - yaw;
        double backLeftPower = rotY - rotX + yaw;
        double backRightPower = rotY + rotX - yaw;

        // Normalize the values so no wheel power exceeds 100%
        double max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
        max = Math.max(max, Math.abs(backLeftPower));
        max = Math.max(max, Math.abs(backRightPower));

        if (max > 1.0) {
            frontLeftPower /= max;
            frontRightPower /= max;
            backLeftPower /= max;
            backRightPower /= max;
        }

        frontLeftMotor.setPower(frontLeftPower);
        frontRightMotor.setPower(frontRightPower);
        backLeftMotor.setPower(backLeftPower);
        backRightMotor.setPower(backRightPower);
    }

    public void resetYaw() {
        imu.resetYaw();
    }
}
