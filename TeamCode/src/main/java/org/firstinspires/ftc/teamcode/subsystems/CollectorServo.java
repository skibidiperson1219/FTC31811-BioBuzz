
package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "Collector Servo")
public class CollectorServo extends OpMode {

    private Servo collector;

    @Override
    public void init() {
        collector = hardwareMap.get(Servo.class, "collector");
    }

    @Override
    public void loop() {
        if (gamepad1.a) {
            collector.setPosition(0.2);
        }

        if (gamepad1.b) {
            collector.setPosition(0.6);
        }
    }
}
