import com.barco.ets.ucam.dtl.*; 
import com.barco.ets.ucam.ui.*; 
import com.barco.ets.ucam.hypertool.*;

public class UcamActions {
    static { 
        Ucamaction act = new Ucamaction() { 
            public void action() { 
                checklistMain fr= new checklistMain(Uiobj.getFrame());
            } 
        }; 
        Ucamapp.cO.add_pb("checklistMain", 
        "checklistMain", null, act, 
        "hypertool_menu", false); 
    } 
} 