package org.firstinspires.ftc.teamcode.mechanics;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class topSpinner {
    public DcMotor topSpinnerMotor;
    
    // REV Core Hex Motor has 288 ticks per revolution
    private final double TICKS_PER_REVOLUTION = 288.0; 
    private final double LIMIT_TICKS = TICKS_PER_REVOLUTION / 2.0; // 180 degrees

    public void init(HardwareMap hwMap) {
        topSpinnerMotor = hwMap.get(DcMotor.class, "topSpinnerMotor");
        // Reset encoder to 0 at the current physical position
        topSpinnerMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        topSpinnerMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        topSpinnerMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    /**
     * Sets power to the motor while enforcing a +/- 180 degree limit from the starting position.
     * @param power The power to set (-1.0 to 1.0)
     */
    public void setPowerWithLimits(double power) {
        if (topSpinnerMotor == null) return;

        double currentPos = topSpinnerMotor.getCurrentPosition();

        if (power > 0 && currentPos >= LIMIT_TICKS) {
            // Prevent moving further positive
            topSpinnerMotor.setPower(0);
        } else if (power < 0 && currentPos <= -LIMIT_TICKS) {
            // Prevent moving further negative
            topSpinnerMotor.setPower(0);
        } else {
            topSpinnerMotor.setPower(power);
        }
    }
}
