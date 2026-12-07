package entity;

public class Stats {

    private int hp;
    private int mp;
    private int ep;
    private double temp;
    private int stb;
    private int arm;
    private int lat;

    public Stats() {
        hp = 100;
        mp = 100;
        ep = 100;
        temp = 35.0;
        stb = 100;
        arm = 0;
        lat = 10;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public int getMp() {
        return mp;
    }

    public void setMp(int mp) {
        this.mp = mp;
    }

    public int getEp() {
        return ep;
    }

    public void setEp(int ep) {
        this.ep = ep;
    }

    public double getTemp() {
        return temp;
    }

    public void setTemp(double temp) {
        this.temp = temp;
    }

    public int getStb() {
        return stb;
    }

    public void setStb(int stb) {
        this.stb = stb;
    }

    public int getArm() {
        return arm;
    }

    public void setArm(int arm) {
        this.arm = arm;
    }

    public int getLat() {
        return lat;
    }

    public void setLat(int lat) {
        this.lat = lat;
    }
}

