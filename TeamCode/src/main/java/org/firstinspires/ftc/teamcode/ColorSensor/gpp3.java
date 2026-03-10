package org.firstinspires.ftc.teamcode.ColorSensor;

import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

public class gpp3 {
    colorTest colorSensors = new colorTest();
    servoExample bench = new servoExample();

    public enum State {
        IDLE_3,
        BALL1_STEP1_3,
        BALL1_STEP2_3,
        BALL1_STEP3_3,
        BALL1_STEP4_3,
        BALL1_STEP5_3,
        BALL2_STEP1_3,
        BALL2_STEP2_3,
        BALL2_STEP3_3,
        BALL2_STEP4_3,
        BALL2_STEP5_3,
        BALL3_STEP1_3,
        BALL3_STEP2_3,
        BALL3_STEP3_3,
        BALL3_STEP4_3,
        BALL3_STEP5_3
    }

    public State currentState = State.IDLE_3;

    public void init(HardwareMap hwMap) {
        bench.init(hwMap);
        colorSensors.init(hwMap);
    }

    public void loop() {
        switch (currentState) {
            case IDLE_3:
                if (colorSensors.isBall1Green()) {
                    currentState = State.BALL1_STEP1_3;
                } else if (colorSensors.isBall2Green()) {
                    currentState = State.BALL2_STEP1_3;
                } else if (colorSensors.isBall3Green()) {
                    currentState = State.BALL3_STEP1_3;
                }
                break;

            // Ball 1 Sequence
            case BALL1_STEP1_3:
                bench.setServo2(0.8);
                if (bench.getServo2() >= 0.7) {
                    currentState = State.BALL1_STEP2_3;
                }
                break;
            case BALL1_STEP2_3:
                bench.setServo2(0);
                if (bench.getServo2() <= 0.2) {
                    currentState = State.BALL1_STEP3_3;
                }
                break;
            case BALL1_STEP3_3:
                bench.setServo3(0.2);
                if (bench.getServo3() <= 0.3) {
                    currentState = State.BALL1_STEP4_3;
                }
                break;
            case BALL1_STEP4_3:
                bench.setServo3(0.8);
                if (bench.getServo3() >= 0.7) {
                    currentState = State.BALL1_STEP5_3;
                }
                break;
            case BALL1_STEP5_3:
                bench.setServo4(0.2);
                if (bench.getServo4() <= 0.2) {
                    bench.setServo4(0.8);
                    currentState = State.IDLE_3;
                }
                break;

            // Ball 2 Sequence
            case BALL2_STEP1_3:
                bench.setServo3(0.2);
                if (bench.getServo3() <= 0.3) {
                    currentState = State.BALL2_STEP2_3;
                }
                break;
            case BALL2_STEP2_3:
                bench.setServo3(0.8);
                if (bench.getServo3() >= 0.7) {
                    currentState = State.BALL2_STEP3_3;
                }
                break;
            case BALL2_STEP3_3:
                bench.setServo2(0.8);
                if (bench.getServo2() >= 0.7) {
                    currentState = State.BALL2_STEP4_3;
                }
                break;
            case BALL2_STEP4_3:
                bench.setServo2(0);
                if (bench.getServo2() <= 0.2) {
                    currentState = State.BALL2_STEP5_3;
                }
                break;
            case BALL2_STEP5_3:
                bench.setServo4(0.2);
                if (bench.getServo4() <= 0.3) {
                    bench.setServo4(0.8);
                    currentState = State.IDLE_3;
                }
                break;

            // Ball 3 Sequence
            case BALL3_STEP1_3:
                bench.setServo2(0.8);
                if (bench.getServo2() >= 0.7) {
                    currentState = State.BALL3_STEP2_3;
                }
                break;
            case BALL3_STEP2_3:
                bench.setServo2(0);
                if (bench.getServo2() <= 0.2) {
                    currentState = State.BALL3_STEP3_3;
                }
                break;
            case BALL3_STEP3_3:
                bench.setServo3(0.2);
                if (bench.getServo3() <= 0.3) {
                    currentState = State.BALL3_STEP4_3;
                }
                break;
            case BALL3_STEP4_3:
                bench.setServo3(0.8);
                if (bench.getServo3() >= 0.7) {
                    currentState = State.BALL3_STEP5_3;
                }
                break;
            case BALL3_STEP5_3:
                bench.setServo4(0.2);
                if (bench.getServo4() <= 0.3) {
                    bench.setServo4(0.8);
                    currentState = State.IDLE_3;
                }
                break;
        }
    }
}
