package lab.people.model;

import java.util.List;

public final class PersonInput {
    public final String name;
    public final List<Long> organizationIds;

    public PersonInput(String name, List<Long> organizationIds) {
        this.name = name;
        this.organizationIds = List.copyOf(organizationIds);
    }
}
