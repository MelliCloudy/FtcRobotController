package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class Shooter {
    private final double shooterspeed = 133;
    DcMotorEx shooterMotor;
    Input input;
    Telemetry telemetry;
    CRServo servo;

    public Shooter(DcMotorEx shooterMotor, Input input, Telemetry telemetry) {
        this.shooterMotor = shooterMotor;
        this.input = input;
        this.telemetry = telemetry;
        shooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(100, 0, 0, 12.0));
    }

    public Shooter(DcMotorEx shooterMotor, Input input) {
        this.shooterMotor = shooterMotor;
        this.input = input;
        shooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(100, 0, 0, 12.0));
    }

    public void run() {
        double rawStick = input.shooterPower();

        double targetAngularRate = 0.0;
        if (Math.abs(rawStick) > 0.1) {
            targetAngularRate = Math.signum(rawStick) * shooterspeed * (1 + input.increase_shoot() * 0.5);
        }

        shooterMotor.setVelocity(targetAngularRate, AngleUnit.DEGREES);

        if (telemetry != null) {
            telemetry.addData("Raw Stick Y", rawStick);
            telemetry.addData("target angularRate", targetAngularRate);
            telemetry.addData("deg/s", shooterMotor.getVelocity(AngleUnit.DEGREES));
        }
    }
}