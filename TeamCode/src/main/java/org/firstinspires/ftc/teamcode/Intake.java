package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;

public class Intake {
    private final double intakePower = -0.7;
    DcMotor intakeMotor;
    Input input;

    CRServo servo;



    public Intake(DcMotor intakeMotor, CRServo servo, Input input) {
        this.intakeMotor = intakeMotor;
        this.input = input;
        this.servo = servo;
    }
    public void run() {
        if (input.intake()) {
            servo.setPower(1.0);
            intakeMotor.setPower(intakePower);
        } else if (input.outtake()){
            servo.setPower(-1.0);
            intakeMotor.setPower(-intakePower);
        } else {
            servo.setPower(-input.servo());
            intakeMotor.setPower(0);
        }
    }
}

// a