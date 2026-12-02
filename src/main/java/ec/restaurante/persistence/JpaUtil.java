package ec.restaurante.persistence;

import jakarta.persistence.*;
import java.nio.file.*;

public final class JpaUtil {

    private static final EntityManagerFactory F = create();

    private JpaUtil() {
    }

    private static EntityManagerFactory create() {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return Persistence.createEntityManagerFactory("restaurantePU");
    }

    public static EntityManager em() {
        return F.createEntityManager();
    }
}
