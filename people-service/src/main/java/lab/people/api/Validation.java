package lab.people.api;

import java.util.*;

import lab.people.model.Detail;
import lab.people.model.OrganizationData;
import lab.people.model.PersonData;
import lab.people.model.PersonInput;
import lab.people.model.Type;

final class Validation {
    private final List<Detail> errors = new ArrayList<>();

    void error(String field, String message) {
        errors.add(new Detail(field, message));
    }

    private String string(String value, String field, boolean required, boolean nonempty) {
        if (value == null) {
            if (required) error(field, "Обязательное поле");
        } else if (nonempty && value.isEmpty()) {
            error(field, "Строка не должна быть пустой");
        }
        return value;
    }

    Float decimal(String value, String field, boolean required) {
        if (string(value, field, required, false) == null) return null;
        float number;
        try {
            number = Float.parseFloat(value.trim());
        } catch (NumberFormatException e) {
            number = Float.NaN;
        }
        if (Float.isFinite(number)) return number;
        error(field, "Ожидается конечное число float");
        return null;
    }

    Type type(String value, String field) {
        if (value == null) return null;
        try {
            return Type.valueOf(value.trim());
        } catch (IllegalArgumentException e) {
            error(field, "Допустимы PUBLIC, TRUST, OPEN_JOINT_STOCK_COMPANY");
            return null;
        }
    }

    void readOnly(Object value, String field) {
        if (value != null) error(field, "Поле доступно только для чтения");
    }

    void finish() {
        if (!errors.isEmpty()) throw ApiException.bad(errors);
    }

    static long id(String raw) {
        var validation = new Validation();
        Long id = validation.positiveId(raw, "id");
        validation.finish();
        return id;
    }

    Long positiveId(String raw, String field) {
        long id;
        try {
            id = Long.parseLong(raw);
        } catch (NumberFormatException e) {
            id = 0;
        }
        if (id > 0) return id;
        error(field, "Ожидается целое число int64 >= 1");
        return null;
    }

    OrganizationData mergeInput(Long firstId, Long secondId, OrganizationData data) {
        var input = organizationInput(data);
        if (firstId != null && firstId.equals(secondId)) {
            error("id2", "Для объединения нужны две разные организации");
        }
        return input;
    }

    private OrganizationData organizationInput(OrganizationData data) {
        if (data == null) {
            error("body", "Тело запроса обязательно");
            return null;
        }
        readOnly(data.id, "id");
        readOnly(data.creationDate, "creationDate");
        readOnly(data.deleted, "deleted");
        String name = string(data.name, "name", true, true);
        Long x = null;
        Integer y = null;
        if (data.coordinates == null) {
            error("coordinates", "Обязательное поле");
        } else {
            x = data.coordinates.x;
            y = data.coordinates.y;
            if (x == null) error("coordinates.x", "Обязательное поле");
            if (y == null) error("coordinates.y", "Обязательное поле");
            if (x != null && x > 775) error("coordinates.x", "Должно быть <= 775");
        }
        Float turnover = decimal(data.annualTurnover, "annualTurnover", true);
        if (turnover != null && turnover <= 0) error("annualTurnover", "Должно быть > 0");
        String fullName = string(data.fullName, "fullName", true, false);
        Type type = type(data.type, "type");
        String street = null, zipCode = null;
        if (data.postalAddress == null) {
            error("postalAddress", "Обязательное поле");
        } else {
            street = string(data.postalAddress.street, "postalAddress.street", true, true);
            zipCode = string(data.postalAddress.zipCode, "postalAddress.zipCode", true, false);
        }
        if (!errors.isEmpty()) return null;
        return new OrganizationData(name, x, y, turnover, fullName, type, street, zipCode);
    }

    PersonInput personInput(PersonData data) {
        if (data == null) {
            error("body", "Тело запроса обязательно");
            return null;
        }
        readOnly(data.id, "id");
        readOnly(data.deleted, "deleted");
        readOnly(data.organizations, "organizations");
        String name = string(data.name, "name", true, true);
        var ids = new LinkedHashSet<Long>();
        if (data.organizationIds != null) {
            for (int i = 0; i < data.organizationIds.size(); i++) {
                String field = "organizationIds[" + i + "]";
                Long id = data.organizationIds.get(i);
                if (id == null) error(field, "Обязательное поле");
                else if (id < 1) error(field, "ID должен быть >= 1");
                else ids.add(id);
            }
        }
        return new PersonInput(name, List.copyOf(ids));
    }
}
