package lab.people.model;

import java.util.List;

public final class Person {
    public final long id;
    public final String name;
    public final List<Long> organizationIds;

    public Person(long id, String name, List<Long> organizationIds) {
        this.id = id;
        this.name = name;
        this.organizationIds = List.copyOf(organizationIds);
    }
}
