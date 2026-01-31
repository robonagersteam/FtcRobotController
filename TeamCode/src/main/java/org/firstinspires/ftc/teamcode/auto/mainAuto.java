package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanics.ballIntake;
import org.firstinspires.ftc.teamcode.mechanics.ballLancer;
import org.firstinspires.ftc.teamcode.movement.OmniWheelsTest;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

@Autonomous(name = "mainAuto")
@Disabled
public class mainAuto extends OpMode {

    OmniWheelsTest drive = new OmniWheelsTest();
    ballLancer Lancer = new ballLancer();
    servoExample bench = new servoExample();
    ballIntake Intake = new ballIntake();
    double forward, strafe, rotate;
    int state;

    private ElapsedTime runtime = new ElapsedTime();

    @Override
    public void init() {
        drive.init(hardwareMap);
        bench.init(hardwareMap);
        Lancer.init(hardwareMap);
        Intake.init(hardwareMap);

        state = 0;
        telemetry.addData("Status", "Ready to run");
        telemetry.update();
    }

    @Override
    public void start() {
        runtime.reset();
    }

    @Override
    public void loop() {
        switch (state) {
            case 0: // State 0: Move forward
                forward = 0; // Set power to move forward
                strafe = 0.3;
                rotate = 0;
                // Check if 2 seconds have passed
                if (runtime.seconds() >= 0.2) {
                    runtime.reset(); // Reset the timer for the next state
                    state = 1;     // Move to the next state (turn)
                }
                break;
            case 1: // State 1: Turn right
                forward = 0.5;
                strafe = 0;
                rotate = 0; // Set power to turn
                // Check if 1 second has passed
                if (runtime.seconds() >= 2.0) {
                    runtime.reset(); // Reset the timer
                    state = 2;     // Move to the final state (stop)
                }
                break;
            case 2: // State 2: Stop
                forward = 0;
                strafe = 0;
                rotate = 0.5;
                if (runtime.seconds() >= 0.5) {
                    runtime.reset();
                    state = 3;
                }
                break;
                case 3:
                    forward = 0;
                    strafe = 0;
                    rotate = 0;
                    Lancer.setLauncherPower(1);
                    wait(1);
                    bench.setServo0(0.3);

                    if (runtime.seconds() >= 0.5) {
                        runtime.reset();
                        state = 4;
                    }
                    break;
            default:
                forward = 0;
                strafe = 0;
                rotate = 0;
        }

        // Apply the calculated power to the drive motors in every loop
        drive.driveFieldRelative(forward, strafe, rotate);

        // Provide telemetry on the robot's status
        telemetry.addData("State", state);
        telemetry.addData("Timer (s)", "%.1f", runtime.seconds());
        telemetry.update();
    }
}
