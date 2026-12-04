package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

// 1.24(+ ~0.16)m
public class Shooter {
    private final double shooterPower = 0.61;
    DcMotorEx shooterMotor;
    Input input;

    CRServo servo;


    public Shooter(DcMotorEx shooterMotor, Input input) {
        this.shooterMotor = shooterMotor;
        this.input = input;
    }
    public void run() {
        shooterMotor.setPower(input.shooterPower() * shooterPower);
    }
}