
package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.CollectorServo;

@TeleOp(name = "MainTele")
public class MainTele extends OpMode {

    private CollectorServo collector = new CollectorServo();

    @Override
    public void init() {
        collector.init(hardwareMap);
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
