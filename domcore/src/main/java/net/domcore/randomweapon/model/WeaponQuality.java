/*
 * Decompiled with CFR 0.152.
 */
package net.domcore.randomweapon.model;

public enum WeaponQuality {
    C("C", "&a"),
    B("B", "&9"),
    A("A", "&e"),
    S("S", "&6"),
    SS("SS", "&c"),
    SSS("SSS", "&5");

    private final String displayName;
    private final String legacyColorCode;

    private WeaponQuality(String string2, String string3) {
        this.displayName = string2;
        this.legacyColorCode = string3;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public String getLegacyColorCode() {
        return this.legacyColorCode;
    }
}

