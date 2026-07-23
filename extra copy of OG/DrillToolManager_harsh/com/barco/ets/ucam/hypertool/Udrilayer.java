package com.barco.ets.ucam.hypertool;

public class Udrilayer {
    public String name() { return "DUMMY_LAYER"; }
    public void setactive(boolean b) {}
    public void ape_clean() {}
    public Uape firstape() { return new Ucirape(); }
    public int numapes() { return 0; } // 0 prevents infinite loops in our dummy test
    public void setplane(int p) {}
    public void select_all(String s) {}
}