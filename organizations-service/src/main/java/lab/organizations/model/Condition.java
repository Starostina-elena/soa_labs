package lab.organizations.model;

public final class Condition {
    public final String field;
    public final String operation;
    public final Object value;

    public Condition(String field, String operation, Object value) {
        this.field = field;
        this.operation = operation;
        this.value = value;
    }
}
