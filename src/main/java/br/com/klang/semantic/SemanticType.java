
package br.com.klang.semantic;

public enum SemanticType {

    INTEGER,
    REAL,
    CHAR,
    STRING,
    BOOLEAN,
    UNKNOWN,
    INCOMPATIBLE;

    public static SemanticType fromName(String name) {

        if (name == null) {
            return UNKNOWN;
        }

        try {
            return SemanticType.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }

    public boolean compativelCom(SemanticType origem) {

        if (this == INCOMPATIBLE || origem == INCOMPATIBLE) {
            return false;
        }

        if (this == UNKNOWN || origem == UNKNOWN) {
            return true;
        }

        if (this == origem) {
            return true;
        }

        // INTEGER pode ser convertido para REAL.
        return this == REAL && origem == INTEGER;
    }
}
