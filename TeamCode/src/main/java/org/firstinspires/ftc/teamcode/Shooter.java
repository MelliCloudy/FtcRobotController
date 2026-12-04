package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
// 1.24(+ ~0.16)m
public class Shooter {
    private final double shooterPower = 0.61;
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