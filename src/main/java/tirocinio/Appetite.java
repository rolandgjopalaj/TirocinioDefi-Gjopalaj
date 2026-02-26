package tirocinio;

public enum Appetite {
    AGGRESSIVE(1.125),
    MODERATE(1.425),
    DEFENSIVE(1.925);

    private final double desiredHealthFactor;

    Appetite(double desiredHF) {
        this.desiredHealthFactor = desiredHF;
    }

    public double getDesiredHealthFactor() {
        return desiredHealthFactor;
    }
}
