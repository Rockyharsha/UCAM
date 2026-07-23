import com.barco.ets.ucam.dtl.*; 
//import com.barco.ets.ucam.ui.*; 
import com.barco.ets.ucam.hypertool.*;

public class UcamActions{
    static { 
        Ucamaction act = new Ucamaction() { 
            public void action() { 
                try {
                    DrillToolManager.showDialog();
                } catch (Exception e) {
                 e.printStackTrace();
                } 
            } 
        }; 
        Ucamapp.cO.add_pb("Drill tool", 
        "Drill tool", null, act, 
        "hypertool_menu", false); 
    } 
} 