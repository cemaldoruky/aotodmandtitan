package com.doruk.aotmod.titan;

public enum TitanType {
    NONE("none", "İnsan", 20.0, 0.0, 0.0),
    ATTACK("attack", "Saldırı Devi (Attack Titan)", 100.0, 12.0, 10.0),
    COLOSSAL("colossal", "Devasa Dev (Colossal Titan)", 200.0, 18.0, 16.0),
    ARMORED("armored", "Zırhlı Dev (Armored Titan)", 140.0, 10.0, 20.0),
    FEMALE("female", "Dişi Dev (Female Titan)", 90.0, 10.0, 8.0),
    WAR_HAMMER("war_hammer", "Savaş Çekici Devi (War Hammer Titan)", 110.0, 14.0, 14.0),
    BEAST("beast", "Canavar Dev (Beast Titan)", 110.0, 11.0, 8.0),
    JAW("jaw", "Çene Devi (Jaw Titan)", 75.0, 13.0, 6.0),
    CART("cart", "Taşıyıcı Dev (Cart Titan)", 80.0, 7.0, 8.0),
    FOUNDING("founding", "Kurucu Dev (Founding Titan)", 220.0, 16.0, 16.0);

    public final String id;
    public final String displayName;
    public final double maxHealth;
    public final double attackDamage;
    public final double armor;

    TitanType(String id, String displayName, double maxHealth, double attackDamage, double armor) {
        this.id = id;
        this.displayName = displayName;
        this.maxHealth = maxHealth;
        this.attackDamage = attackDamage;
        this.armor = armor;
    }

    public static TitanType fromId(String id) {
        for (TitanType type : values()) {
            if (type.id.equals(id)) return type;
        }
        return NONE;
    }
}
