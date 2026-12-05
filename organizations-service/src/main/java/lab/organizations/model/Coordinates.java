package lab.organizations.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlTransient;

@XmlAccessorType(XmlAccessType.FIELD)
public class Coordinates {
    @NotNull(message = "Обязательное поле")
    @Max(value = 775, message = "Должно быть <= 775")
    public Long x;

    @NotNull(message = "Обязательное поле")
    @XmlTransient
    public Integer y;

    public Coordinates() {
    }

    public Coordinates(long x, int y) {
        this.x = x;
        this.y = y;
    }

    @XmlElement(name = "y")
    private Long getXmlY() {
        return y == null ? null : y.longValue();
    }

    private void setXmlY(Long value) {
        y = value == null ? null : Math.toIntExact(value);
    }
}
