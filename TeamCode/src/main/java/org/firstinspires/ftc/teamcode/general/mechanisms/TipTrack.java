package org.firstinspires.ftc.teamcode.general.mechanisms;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class TipTrack {
    private Limelight3A limelight;
    public int id = 0; // Eğer tag görünmüyorsa varsayılan değer olarak -1 kalır
    public enum Alliance {
        RED,
        BLUE
    }
    public TipTrack(HardwareMap hardwareMap){
        limelight = hardwareMap.get(Limelight3A.class, "limelight"); // TODO
        limelight.start();
    }
    public void TipInfo(Alliance alliance){
        //int id = 0; // Eğer tag görünmüyorsa varsayılan değer olarak -1 kalır

        LLResult result = limelight.getLatestResult();

        if (result != null && result.isValid()) {
            for (LLResultTypes.FiducialResult fiducial : result.getFiducialResults()) {
                id = fiducial.getFiducialId(); // Görülen ilk Tag ID'sini değişkene atar
                break; // İlk ID'yi aldıktan sonra döngüden çıkabiliriz
            }
        }


    }
}
