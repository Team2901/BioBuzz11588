package org.firstinspires.ftc.teamcode.autonomous.StateMachine;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.hardware.Hardware;

import java.util.ArrayList;

@Autonomous(name = "AlliancePartnerStateMachineAuto")
public class AlliancePartnerStateMachineAuto extends OpMode {
    /*
    Robotics Alliance Partner
    1. Start next to the loading zone.
    2. Advance forward and turn 90 degrees
    3. Shoot 4 preloaded balls into the hive
    4. Go to the flower and take pollen
    5. Shoot the additional pollen
    6. Park back in the loading zone.
     */

    private final static Pose2D START_POSE = new Pose2D(DistanceUnit.INCH, -63.0, -11.0, AngleUnit.DEGREES,-180);
    private final static Pose2D FAR_SHOOTING_POSE = new Pose2D(DistanceUnit.INCH, -63.00, -11.0, AngleUnit.DEGREES, 180);

    private final static Pose2D AVOID_CONTACT_POSE = new Pose2D(DistanceUnit.INCH, -37.50, -10.52, AngleUnit.DEGREES, 180);
    private final static Pose2D FAR_FLOWER_POSE = new Pose2D(DistanceUnit.INCH, -57.48, -24.30, AngleUnit.DEGREES, 180);
    private final static Pose2D PARKING_POSE = new Pose2D(DistanceUnit.INCH, -48.89, -58.07, AngleUnit.DEGREES, 180);
    private final static boolean INTAKE_ON = true;
    private final static boolean INTAKE_OFF = false;

    private boolean isDebugging = false;
    public Hardware robot = new Hardware();
    StateMachine stateMachine;

    @Override
    public void start() {
        stateMachine.start();
    }

    @Override
    public void init_loop() {
        super.init_loop();
        telemetry.addData("isDebugging", isDebugging);
        telemetry.addLine("Press Y to debug.");
        telemetry.addLine("Press A to skip debug.");
        if (gamepad1.yWasPressed()) {
            isDebugging = true;
        }
        if (gamepad1.aWasPressed()) {
            isDebugging = false;
        }
    }

    @Override
    public void init() {
        robot.init(hardwareMap, telemetry);
        robot.pinpoint.setPosition(START_POSE);
        MoveToState moveToShootingLocation = new MoveToState(robot, gamepad1, telemetry, FAR_SHOOTING_POSE, "GardenPose", INTAKE_ON);
        ShootBallsState shootBalls = new ShootBallsState(robot, gamepad1, telemetry);
        MoveToState moveToStateAvoidContactPose = new MoveToState(robot, gamepad1, telemetry, AVOID_CONTACT_POSE, "Avoid contact", INTAKE_ON);
        MoveToState moveToFarFlower = new MoveToState(robot, gamepad1, telemetry, FAR_FLOWER_POSE, "Far flower", INTAKE_ON);
        MoveToState moveToParkingZone = new MoveToState(robot, gamepad1, telemetry, PARKING_POSE, "Parking zone ", INTAKE_OFF);

        ArrayList<State> listOfStates = new ArrayList<State>();
        listOfStates.add(moveToShootingLocation);
        listOfStates.add(shootBalls);
        listOfStates.add(moveToStateAvoidContactPose);
        listOfStates.add(moveToFarFlower);
        listOfStates.add(shootBalls);
        listOfStates.add(moveToParkingZone);
        stateMachine = new StateMachine(listOfStates);
    }

    @Override
    public void loop() {
        telemetry.addData("Current State", stateMachine.getState());
        if (isDebugging){
            telemetry.addLine("Press B to continue");
        }
        robot.pinpoint.update();
        robot.turret.update(robot.pinpoint.getPosition());
        boolean canContinue = gamepad1.bWasPressed() || !isDebugging;
        stateMachine.update(canContinue);
        robot.genValues();
    }
}