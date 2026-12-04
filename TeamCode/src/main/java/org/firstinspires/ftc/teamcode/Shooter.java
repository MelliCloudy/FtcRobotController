package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;

public class Shooter {
    private final double shooterPower = 0.6;
    DcMotor shooterMotor;
    Input input;

    CRServo servo;


    public Shooter(DcMotor shooterMotor, Input input) {
        this.shooterMotor = shooterMotor;
        this.input = input;
    }
    public void run() {
        shooterMotor.setPower(input.shooterPower() * shooterPower);
    }
}

// a