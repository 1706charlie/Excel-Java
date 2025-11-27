package excel.model.interpreter;

public class Value {
    private final Double doubleValue;
    private final Boolean booleanValue;
    private final String stringValue;

    // Constructeur pour un double
    public Value(double doubleValue) {
        this.doubleValue = doubleValue;
        this.booleanValue = null;
        this.stringValue = null;
    }

    // Constructeur pour un boolean
    public Value(boolean booleanValue) {
        this.doubleValue = null;
        this.booleanValue = booleanValue;
        this.stringValue = null;
    }

    // Constructeur pour une String
    public Value(String stringValue) {
        if (stringValue == null || stringValue.isBlank()) {
            throw new IllegalArgumentException("La chaîne de caractères ne peut pas être null ou vide.");
        }
        this.doubleValue = null;
        this.booleanValue = null;
        this.stringValue = stringValue;
    }

    // Vérifie si c'est un boolean
    public boolean isBoolean() {
        return booleanValue != null;
    }

    // Vérifie si c'est un double
    public boolean isDouble() {
        return doubleValue != null;
    }

    // Vérifie si c'est une String
    public boolean isString() {
        return stringValue != null;
    }

    public Double getDoubleValue() {
        if (isDouble()) {
            return doubleValue;
        }
        throw new IllegalStateException("Cette valeur ne contient pas de double.");
    }

    public Boolean getBooleanValue() {
        if (isBoolean()) {
            return booleanValue;
        }
        throw new IllegalStateException("Cette valeur ne contient pas de boolean.");
    }

    public String getStringValue() {
        if (isString()) {
            return stringValue;
        }
        throw new IllegalStateException("Cette valeur ne contient pas de chaîne de caractères.");
    }

    @Override
    public String toString() {
        if (isDouble()) {
            double value = doubleValue;
            if (Math.abs(value - Math.round(value)) <= 0.001) {
                return String.valueOf((int) Math.round(value));
            } else {
                return String.format("%.2f", value);
            }
        } else if (isBoolean()) {
            return booleanValue.toString();
        } else if (isString()) {
            return stringValue;
        }
        return "null";
    }
}
