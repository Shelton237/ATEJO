package cm.eureka.warvictimsservice.enums;

public enum RecordType {
    VICTIME_DE_GUERRE("Victime de Guerre"),
    ANCIEN_COMBATTANT("Ancien Combattant"),
    MORT_EN_OPERATIONS("Mort en Opérations");

    private final String label;

    RecordType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static RecordType fromString(String value) {
        try {
            return RecordType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid RecordType: " + value);
        }
    }
}