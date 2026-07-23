package com.barco.ets.ucam.hypertool;

public class Ucamv6 {
    public static Job ucam_job = new Job();
    
    public static class Job {
        public String name() { return "DummyJob"; }
        public Udrilayer getlayerbyname(String name) { return new Udrilayer(); }
        public void setactive(String s, int i) {}
    }
}