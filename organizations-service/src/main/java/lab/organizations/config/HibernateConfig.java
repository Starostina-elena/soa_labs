package lab.organizations.config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public final class HibernateConfig {
    private HibernateConfig() {
    }

    public static SessionFactory create(Class<?>... entities) {
        var config = new Configuration()
                .setProperty("hibernate.connection.driver_class", env("DB_DRIVER"))
                .setProperty("hibernate.connection.url", env("DB_URL"))
                .setProperty("hibernate.connection.username", env("DB_USER"))
                .setProperty("hibernate.hbm2ddl.auto", env("HIBERNATE_DDL_AUTO"))
                .setProperty("hibernate.connection.pool_size", env("DB_POOL_SIZE"))
                .setProperty("hibernate.connection.isolation", env("DB_ISOLATION"));

        for (Class<?> entity : entities) {
            config.addAnnotatedClass(entity);
        }
        return config.buildSessionFactory();
    }

    private static String env(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Не задана переменная окружения " + name);
        }
        return value;
    }
}
