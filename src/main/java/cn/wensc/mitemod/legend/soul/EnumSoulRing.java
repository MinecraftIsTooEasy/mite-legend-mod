package cn.wensc.mitemod.legend.soul;

public enum EnumSoulRing {
    HundredRing("soulring.HundredRing", 100, 255,255,0),
    ThousandRing("soulring.ThousandRing",1000, 255,0,255),
    MillionRing("soulring.MillionRing",10000, 0,255,0),
    FiveMillionRing("soulring.FiveMillionRing",50000, 0 ,50 ,255),
    TenMillionRing("soulring.TenMillionRing",100000, 32, 178 ,170),
    FiftyMillionRing("soulring.FiftyMillionRing",500000, 72, 61, 139),
    MillionsRing("soulring.MillionsRing",1000000, 255, 0, 0),
    TenmillionsRing("soulring.TenmillionsRing",10000000, 255, 0, 0);

    public String name;
    public int year;
    public int r;
    public int g;
    public int b;

    private EnumSoulRing(String name,int year, int r,int g, int b){
        this.name = name;
        this.year = year;
        this.r = r;
        this.g = g;
        this.b = b;
    }

    /** 新环境调用方需要的越界钳制查表；枚举本体与 OLD 完全一致 */
    public static EnumSoulRing get(int index) {
        return values()[Math.max(0, Math.min(values().length - 1, index))];
    }
}
