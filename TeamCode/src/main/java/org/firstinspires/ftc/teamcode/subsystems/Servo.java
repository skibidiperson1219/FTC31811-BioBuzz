package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

public class Servo {
    private com.qualcomm.robotcore.hardware.Servo collector;

    public void init(HardwareMap hwMap){
        collector = hwMap.get(com.qualcomm.robotcore.hardware.Servo.class, "collector");
        }
    public void setServoCollect(double angle) {
        collector.setPosition(angle);

    }

}

