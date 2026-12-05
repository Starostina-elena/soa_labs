package lab.organizations.model;

public final class Input {
    public final String name;
    public final long x;
    public final long y;
    public final float annualTurnover;
    public final String fullName;
    public final Type type;
    public final String street;
    public final String zipCode;

    public Input(String name, long x, long y, float annualTurnover, String fullName, Type type, String street, String zipCode) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.annualTurnover = annualTurnover;
        this.fullName = fullName;
        this.type = type;
        this.street = street;
        this.zipCode = zipCode;
    }
}
