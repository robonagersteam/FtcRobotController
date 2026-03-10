package org.firstinspires.ftc.teamcode.ColorSensor;

import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

public class pgp2 {
    colorTest colorSensors = new colorTest();
    servoExample bench = new servoExample();

    public enum State {
        IDLE_2,
        BALL1_STEP1_2,
        BALL1_STEP2_2,
        BALL1_STEP3_2,
        BALL1_STEP4_2,
        BALL1_STEP5_2,
        BALL2_STEP1_2,
        BALL2_STEP2_2,
        BALL2_STEP3_2,
        BALL2_STEP4_2,
        BALL2_STEP5_2,
        BALL3_STEP1_2,
        BALL3_STEP2_2,
        BALL3_STEP3_2,
        BALL3_STEP4_2,
        BALL3_STEP5_2
    }

    public State currentState = State.IDLE_2;

    public void init(HardwareMap hwMap) {
        bench.init(hwMap);
        colorSensors.init(hwMap);
    }

    public void loop() {
        switch (currentState) {
            case IDLE_2:
                if (colorSensors.isBall1Green()) {
                    currentState = State.BALL1_STEP1_2;
                } else if (colorSensors.isBall2Green()) {
                    currentState = State.BALL2_STEP1_2;
                } else if (colorSensors.isBall3Green()) {
                    currentState = State.BALL3_STEP1_2;
                }
                break;

            // Ball 1 Sequence
            case BALL1_STEP1_2:
                bench.setServo4(0.2);
                if (bench.getServo4() <= 0.3) {
                    currentState = State.BALL1_STEP2_2;
                }
                break;
            case BALL1_STEP2_2:
                bench.setServo4(0.8);
                if (bench.getServo4() >= 0.7) {
                    currentState = State.BALL1_STEP3_2;
                }
                break;
            case BALL1_STEP3_2:
                bench.setServo2(0.8);
                if (bench.getServo2() >= 0.7) {
                    currentState = State.BALL1_STEP4_2;
                }
                break;
            case BALL1_STEP4_2:
                bench.setServo2(0.2);
                if (bench.getServo2() <= 0.3) {
                    currentState = State.BALL1_STEP5_2;
                }
                break;
            case BALL1_STEP5_2:
                bench.setServo3(0.2);
                if (bench.getServo3() <= 0.3) {
                    bench.setServo3(0.8);
                    currentState = State.IDLE_2;
                }
                break;

            // Ball 2 Sequence
            case BALL2_STEP1_2:
                bench.setServo4(0.2);
                if (bench.getServo4() <= 0.4) {
                    currentState = State.BALL2_STEP2_2;
                }
                break;
            case BALL2_STEP2_2:
                bench.setServo4(0.8);
                if (bench.getServo4() >= 0.7) {
                    currentState = State.BALL2_STEP3_2;
                }
                break;
            case BALL2_STEP3_2:
                bench.setServo3(0.2);
                if (bench.getServo3() <= 0.3) {
                    currentState = State.BALL2_STEP4_2;
                }
                break;
            case BALL2_STEP4_2:
                bench.setServo3(0.8);
                if (bench.getServo3() >= 0.7) {
                    currentState = State.BALL2_STEP5_2;
                }
                break;
            case BALL2_STEP5_2:
                bench.setServo2(0.8);
                if (bench.getServo2() >= 0.7) {
                    bench.setServo2(0);
                    currentState = State.IDLE_2;
                }
                break;

            // Ball 3 Sequence
            case BALL3_STEP1_2:
                bench.setServo2(0.8);
                if (bench.getServo2() >= 0.7) {
                    currentState = State.BALL3_STEP2_2;
                }
                break;
            case BALL3_STEP2_2:
                bench.setServo2(0.0);
                if (bench.getServo2() <= 0.2) {
                    currentState = State.BALL3_STEP3_2;
                }
                break;
            case BALL3_STEP3_2:
                bench.setServo4(0.2);
                if (bench.getServo4() <= 0.3) {
                    currentState = State.BALL3_STEP4_2;
                }
                break;
            case BALL3_STEP4_2:
                bench.setServo4(0.8);
                if (bench.getServo4() >= 0.7) {
                    currentState = State.BALL3_STEP5_2;
                }
                break;
            case BALL3_STEP5_2:
                bench.setServo3(0.2);
                if (bench.getServo3() <= 0.3) {
                    bench.setServo3(0.8);
                    currentState = State.IDLE_2;
                }
                break;
        }
    }
}
