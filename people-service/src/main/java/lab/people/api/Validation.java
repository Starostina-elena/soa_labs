package lab.people.api;

import java.util.*;

import lab.people.model.Detail;
import lab.people.model.OrganizationData;
import lab.people.model.PersonData;
import lab.people.model.PersonInput;
import lab.people.model.Type;
import org.springframework.validation.BindingResult;

final class Validation {
    private final List<Detail> errors = new ArrayList<>();

    void error(String field, String message) {
        errors.add(new Detail(field, message));
    }

    void addErrors(BindingResult result) {
        for (var field : result.getFieldErrors()) {
            error(field.getField(), field.getDefaultMessage());
        }
    }

    Float decimal(String value, String field) {
        if (value == null) return null;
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
        Float turnover = decimal(data.annualTurnover, "annualTurnover");
        if (turnover != null && turnover <= 0) error("annualTurnover", "Должно быть > 0");
        Type type = type(data.type, "type");
        if (!errors.isEmpty()) return null;

        var coordinates = data.coordinates;
        var address = data.postalAddress;
        return new OrganizationData(data.name, coordinates.x, coordinates.y, turnover, data.fullName, type, address.street, address.zipCode);
    }

    PersonInput personInput(PersonData data) {
        if (data == null) {
            error("body", "Тело запроса обязательно");
            return null;
        }
        if (!errors.isEmpty()) return null;
        var ids = data.organizationIds == null ? List.<Long>of() : data.organizationIds.stream().distinct().toList();
        return new PersonInput(data.name, ids);
    }
}
