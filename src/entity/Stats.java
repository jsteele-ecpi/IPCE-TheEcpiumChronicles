package entity;

public class Stats {

    private int hp; // integrity (hit points)
    private int mp; // processing/compute (mana)
    private int ep; // energy (bttery reserve)
    private int stb; // stability (poise?)
    private int arm; // armor - damage mitigation
    private int lat; // latency - processing delay/casting speed
    private int ports; // connectivity capacity max mana?
    private int stor; // available data capacity
    private float corr; // corruption - digital impairment
    private double temp; // thermal temperature

    public Stats() {
        hp = 100; mp = 100; ep = 100;
        stb = 100; arm = 0; lat = 10; ports = 1;
        corr = 0; stor = 10; temp = 35.0;
    }

    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }

    public int getMp() { return mp; }
    public void setMp(int mp) { this.mp = mp; }

    public int getEp() { return ep; }
    public void setEp(int ep) { this.ep = ep; }

    public double getTemp() { return temp; }
    public void setTemp(double temp) { this.temp = temp; }

    public int getStb() { return stb; }
    public void setStb(int stb) { this.stb = stb; }

    public int getArm() { return arm; }
    public void setArm(int arm) { this.arm = arm; }

    public int getLat() { return lat; }
    public void setLat(int lat) { this.lat = lat; }

    public int getPorts() { return ports; }
    public void setPorts(int ports) { this.ports = ports; }

    public float getCorr() { return corr; }
    public void setCorr(float corr) { this.corr = corr; }

    public int getStor() { return stor; }
    public void setStor(int stor) { this.stor = stor; }
}

