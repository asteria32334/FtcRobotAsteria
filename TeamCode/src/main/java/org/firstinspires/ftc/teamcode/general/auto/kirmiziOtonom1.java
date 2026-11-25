package org.firstinspires.ftc.teamcode.general.auto;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.general.mechanisms.Flywheel;
import org.firstinspires.ftc.teamcode.general.mechanisms.IntakeAndTransfer;
import org.firstinspires.ftc.teamcode.general.mechanisms.LiftAndGrip;
import org.firstinspires.ftc.teamcode.general.mechanisms.Odometry;
import org.firstinspires.ftc.teamcode.general.mechanisms.OpModeStorage;
import org.firstinspires.ftc.teamcode.general.mechanisms.TipTrack;
import org.firstinspires.ftc.teamcode.general.mechanisms.Turret;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import com.pedropathing.paths.Path;

import com.pedropathing.ivy.Scheduler;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.groups.Groups.sequential;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.util.ElapsedTime;


@Autonomous
public class kirmiziOtonom1 extends OpMode {
    private TipTrack tipTrack;
    private Turret turret; // turret i mekanizmalardan çekme satırı
    private Odometry odometry; // odometri yi mekanizmalardan çekme satırı
    private IntakeAndTransfer intakeAndTransfer; // intake ve transfer i mekanizmalardan çekme satırı
    private Flywheel updateFlywheel; // flywheel ı mekanizmalardan çekme satırı
    private LiftAndGrip liftAndGrip;
    private ElapsedTime pathTimer = new ElapsedTime();
    private boolean onTaraf, arkaTaraf; // 0-70 ve 70 üzeri kısıma atıldı mı takibi

    private int currentIndex = 0; // Şu an seçili olan satırın indeksi
    private boolean isConfirmed = false; // Seçimin onaylanıp onaylanmadığı

    // Tuşların bas-çek durumunu takip etmek için kilit mekanizmaları
    private boolean lastDpadUp = false;
    private boolean lastDpadDown = false;
    private boolean lastDpadRight = false;

    /* Otonom Durumları (State Machine)
    private enum AutoState {
        SCORE,
        CHECK_TAG_AND_MOVE,
        SCORE_ACTION,
        INTAKE_ACTION,
        PARK,
        IDLE
    } */
    // private AutoState currentAutoState = AutoState.SCORE;
    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees(); // add this
    // our poses TODO: KONUM ATANACAK!!!!!!!!!
    // TODO -- 1. OTONOM DURUMU İÇİN --
    private final Pose startPoseAudience1_1 = p.of(54.8, 8.0, 90);
    private final Pose intake1_2 = p.of(13.3, 46.4, 180);
    private final Pose intakeAndShoot1_3 = p.of(46.9, 128.8, 90);
    private final Pose park1_4 = p.of(14.5, 122.5, 90);

    // TODO -- 2. OTONOM DURUMU İÇİN --
    private final Pose startPoseBack2_1 = p.of(62.7, 133.4, 270);
    private final Pose shoot2_2 = p.of(61.5, 8.5, 90);
    private final Pose intake2_3 = p.of(13.3, 46.4, 180);
    private final Pose intakeAndShoot2_4 = p.of(46.9, 128.8, 90);
    private final Pose park2_5 = p.of(14.5, 122.5, 90);

    // TODO: BU KOD İLE BAŞLANGIÇ ATANACAK!!!! ---- follower.setPose(startPose);

    // TODO -- KONUM YOLLARI (1. YOL) --
    private Path SeyircidenSolFlower1() {
        return line(startPoseAudience1_1, intake1_2).linear(startPoseAudience1_1, intake1_2);
    }
    private Path solFlowerArkaFlower1() {
        return line(intake1_2, intakeAndShoot1_3).linear(intake1_2, intakeAndShoot1_3);
    }
    private Path park1() {
        return line(intakeAndShoot1_3, park1_4).linear(intakeAndShoot1_3, park1_4);
    }
    // TODO -- KONUM YOLLARI (2. YOL) --
    /*
    private Path baslangicAtis2() {
        return line(startPoseBack2_1, shoot2_2).linear(startPoseBack2_1, shoot2_2);
    }
    private Path atisIntake2() {
        return line(shoot2_2, intake2_3).linear(shoot2_2, intake2_3);
    }
    private Path intakeFirlatma2() {
        return line(intake2_3, intakeAndShoot2_4).linear(intake2_3, intakeAndShoot2_4);
    }
    private Path firlatmaPark2() {
        return line(intakeAndShoot2_4, park2_5).linear(intakeAndShoot2_4, park2_5);
    } */
    // TODO -- HAREKETLER 1. DURUM --
    /* private Command hareket() {

        return sequential(
                waitMs(2500), // flywheel hızlanmasını bekleme süresi

                waitMs(2500), // atış süresi

                follow(follower, SeyircidenSolFlower1()), // atıştan flower intake konumuna geçiş
                waitMs(4000), // intakeleme süresi
                follow(follower, solFlowerArkaFlower1()), // flower intake den intake ve fırlatma konumuna geçiş

                waitMs(10000), // fırlatma ve intakeleme aynı anda
                follow(follower, park1()) // atış yaparak fırlatma konumuna geçiş
        );
    } */
    /* private Command hareket1_2() {
        return sequential(
                follow(follower, solFlowerArkaFlower1())
        );
    }
    private Command hareket1_3() {
        return sequential(
                follow(follower, park1())
        );
    } */
    /* TODO -- HAREKETLER 2. DURUM --
    private Command hareket2_1() {
        return sequential(
                follow(follower, baslangicAtis2())
        );
    }
    private Command hareket2_2() {
        return sequential(
                follow(follower, atisIntake2())
        );
    }
    private Command hareket2_3() {
        return sequential(
                follow(follower, intakeFirlatma2())
        );
    }
    private Command hareket2_4() {
        return sequential(
                follow(follower, firlatmaPark2())
        );
    } */

    @Override
    public void init(){
        follower = Constants.create(hardwareMap);
        follower.setPose(startPoseAudience1_1);
        // Scheduler.reset();
        follower.update();

        tipTrack = new TipTrack(hardwareMap);
        turret = new Turret(hardwareMap); // TURRET motor verileri verme
        odometry = new Odometry(hardwareMap); // odometri verileri verme
        //intake ve transfer çağırımı
        intakeAndTransfer = new IntakeAndTransfer(hardwareMap); // intake ve transfer motor verileri verme
        updateFlywheel = new Flywheel(hardwareMap); // FLYWHEEL motor verileri verme
        liftAndGrip = new LiftAndGrip(hardwareMap);

    }

    @Override
    public void start(){
        // schedule(hareket());

        pathTimer.reset();

    }

    // odometry.setStartingPose(7.87, 7.65, 0.0);
    // intakeAndTransfer.intakeAndTransfer(forward > 0 || gamepad1.left_trigger > 0, gamepad1.right_bumper, gamepad1.left_bumper);
    // updateFlywheel.updateFlywheel(robotX, robotY, Flywheel.Alliance.RED);
    // updateFlywheel.stop();
    // turret.updateAim(robotX, robotY, robotHeading, Turret.Alliance.RED, gamepad1.aWasReleased());
    // turret.emergencyStop();
    //

    boolean SeyircidenSolFlower1 = false;
    boolean solFlowerArkaFlower1 = false;
    boolean park1 = false;
    @Override
    public void loop(){
        Pose robotPose = follower.pose(); // returns a Pose object
        double robotX = robotPose.x();
        double robotY = robotPose.y();
        double robotHeading = Math.toDegrees(robotPose.heading());

        tipTrack.TipInfo(TipTrack.Alliance.RED);
        odometry.update();

        if (tipTrack.id == 35){ // 0-70 arası pota

        }

        updateFlywheel.updateFlywheel(robotX, robotY, Flywheel.Alliance.RED);

        if (pathTimer.seconds() <= 2.5) { // flywheel hızlanma süresi beklmesi
            intakeAndTransfer.intakeAndTransfer(false,false,false);
        }
        else if (pathTimer.seconds() > 2.5 && pathTimer.seconds() <= 5.0) { // fırlatma eylemi
            intakeAndTransfer.intakeAndTransfer(true,true,false);
        }
        else if (pathTimer.seconds() > 5 && pathTimer.seconds() <= 13.0){
            // fırlattıktan sonra ilk fower intakelemeye geçiş ve intakeledikten sonra diğer tarafta flower a intake pozisyonuna geçiş
            intakeAndTransfer.intakeAndTransfer(true,false,true);

            if (!SeyircidenSolFlower1){

                follower.follow(SeyircidenSolFlower1());
                SeyircidenSolFlower1 = true;
            }
            if (pathTimer.seconds() > 10 && SeyircidenSolFlower1 && !solFlowerArkaFlower1) {
                follower.follow(solFlowerArkaFlower1());
                solFlowerArkaFlower1 = true;
            }
        }
        else if (pathTimer.seconds() > 13 && pathTimer.seconds() <= 24.0){ // flower dan alarak fırlatmak ve sonrasında park a giderken fırlatmaya devam etme
            intakeAndTransfer.intakeAndTransfer(true,true,true);
            if (pathTimer.seconds() > 17 && SeyircidenSolFlower1 && solFlowerArkaFlower1 && !park1){
                follower.follow(park1());
                park1 = true;
            }
        }
        else {
            intakeAndTransfer.intakeAndTransfer(false, false, false);
            updateFlywheel.stop();
        }



        if (pathTimer.seconds() < 28.0){
            turret.updateAim(robotX, robotY, robotHeading, Turret.Alliance.RED, false);
        }
        else {
            turret.turretHeadingReset(true);
            updateFlywheel.stop();
        }

        follower.update();
        // Scheduler.execute();
    }

    @Override
    public void stop() {
        OpModeStorage.autonomousEndPose = follower.pose(); //saves your position in that file
        updateFlywheel.stop();
    }
}
