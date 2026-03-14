package org.firstinspires.ftc.teamcode.ColorSensor;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.servoTests.servoExample;

public class pgp2 {
    colorTest colorSensors;
    servoExample bench;
    private ElapsedTime timer = new ElapsedTime();

    public pgp2(servoExample sharedBench, colorTest sharedSensors) {
        this.bench = sharedBench;
        this.colorSensors = sharedSensors;
    }


    public enum State {
        IDLE_2,
        SCANNING_2,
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


    public void update() {
        switch (currentState) {
            case IDLE_2:
                // Nothing happens here
                break;

            case SCANNING_2:
                if (colorSensors.isBall1Green()) {
                    currentState = State.BALL1_STEP1_2;
                    timer.reset();
                } else if (colorSensors.isBall2Green()) {
                    currentState = State.BALL2_STEP1_2;
                    timer.reset();
                } else if (!colorSensors.isBall1Green() && !colorSensors.isBall2Green()) {
                    currentState = State.BALL3_STEP1_2;
                    timer.reset();
                }
                break;

            // Ball 1 Sequence
            case BALL1_STEP1_2:
                if ((timer.milliseconds() % 300) < 100) {
                    bench.setServo4(0.1); 
                } else {
                    bench.setServo4(0.3);  
                }
                if (timer.seconds() >= 1.0) {
                    currentState = State.BALL1_STEP2_2;
                    timer.reset();
                }
                break;

            case BALL1_STEP2_2:
                bench.setServo4(0.8);
                if (timer.seconds() >= 0.4) {
                    currentState = State.BALL1_STEP3_2;
                    timer.reset();
                }
                break;
            case BALL1_STEP3_2:
                bench.setServo2(0.8);
                if (timer.seconds() >= 0.5) {
                    currentState = State.BALL1_STEP4_2;
                    timer.reset();
                }
                break;
            case BALL1_STEP4_2:
                bench.setServo2(0.2);
                if (timer.seconds() >= 0.4) {
                    currentState = State.BALL1_STEP5_2;
                    timer.reset();
                }
                break;
            case BALL1_STEP5_2:
                bench.setServo3(0.2);
                if (timer.seconds() >= 0.5) {
                    bench.setServo3(0.8);
                    currentState = State.IDLE_2;
                }
                break;

            // Ball 2 Sequence
            case BALL2_STEP1_2:
                if ((timer.milliseconds() % 300) < 100) {
                    bench.setServo4(0.1); 
                } else {
                    bench.setServo4(0.3);  
                }
                if (timer.seconds() >= 1.0) {
                    currentState = State.BALL2_STEP2_2;
                    timer.reset();
                }
                break;

            case BALL2_STEP2_2:
                bench.setServo4(0.8);
                if (timer.seconds() >= 0.4) {
                    currentState = State.BALL2_STEP3_2;
                    timer.reset();
                }
                break;
            case BALL2_STEP3_2:
                bench.setServo3(0.2);
                if (timer.seconds() >= 0.5) {
                    currentState = State.BALL2_STEP4_2;
                    timer.reset();
                }
                break;
            case BALL2_STEP4_2:
                bench.setServo3(0.8);
                if (timer.seconds() >= 0.4) {
                    currentState = State.BALL2_STEP5_2;
                    timer.reset();
                }
                break;
            case BALL2_STEP5_2:
                bench.setServo2(0.8);
                if (timer.seconds() >= 0.5) {
                    bench.setServo2(0);
                    currentState = State.IDLE_2;
                }
                break;

            // Ball 3 Sequence
            case BALL3_STEP1_2:
                if ((timer.milliseconds() % 300) < 100) {
                    bench.setServo2(0.85); 
                } else {
                    bench.setServo2(0.75);  
                }
                if (timer.seconds() >= 1.0) {
                    currentState = State.BALL3_STEP2_2;
                    timer.reset();
                }
                break;

            case BALL3_STEP2_2:
                bench.setServo2(0.0);
                if (timer.seconds() >= 0.4) {
                    currentState = State.BALL3_STEP3_2;
                    timer.reset();
                }
                break;
            case BALL3_STEP3_2:
                bench.setServo4(0.2);
                if (timer.seconds() >= 0.5) {
                    currentState = State.BALL3_STEP4_2;
                    timer.reset();
                }
                break;
            case BALL3_STEP4_2:
                bench.setServo4(0.8);
                if (timer.seconds() >= 0.4) {
                    currentState = State.BALL3_STEP5_2;
                    timer.reset();
                }
                break;
            case BALL3_STEP5_2:
                bench.setServo3(0.2);
                if (timer.seconds() >= 0.5) {
                    bench.setServo3(0.8);
                    currentState = State.IDLE_2;
                }
                break;
        }
    }
}
