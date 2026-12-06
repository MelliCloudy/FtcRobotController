package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.hardware.Gamepad;
import java.util.*;
public class Input {
    private Gamepad gamepad1, gamepad2;
    private boolean fieldToggle = false;
    private boolean fieldTogglePrev = false;
    public Input(Gamepad g1, Gamepad g2) {
        gamepad1 = g1;
        gamepad2 = g2;
    }
    public double moveX() {
        return gamepad1.left_stick_x;
    }
    public double moveY() {
        return -gamepad1.left_stick_y;
    }
    public double rotation() {
        return gamepad1.right_stick_x;
    }
    public boolean toggleFieldCentric() {
        if (gamepad1.x != fieldTogglePrev) {
            if (gamepad1.x) fieldToggle = !fieldToggle;
            fieldTogglePrev = gamepad1.x;
        }
        return fieldToggle;
    }
    public double slow() {
        return gamepad1.left_trigger;
    }
    public boolean reset() {
        return gamepad1.y;
    }
    public boolean intake() {
        return gamepad2.a;
    }
    public boolean outtake() {
        return gamepad2.b;
    }
    public double shooterPower() {
        return -gamepad2.left_stick_y;
    }
    public double increase_shoot() {
        return gamepad2.left_trigger;
    }
    public double servo() {
        return gamepad2.right_trigger;
    }
}