package rgb.lamp.pet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rgb.lamp.pet.model.LampEntity;

public interface LampRepository extends JpaRepository<LampEntity, Long> {
}
