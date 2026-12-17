package rgb.lamp.pet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import rgb.lamp.pet.model.LampModeEntity;

import java.util.List;

public interface LampModeRepository extends JpaRepository<LampModeEntity, Long> {

    @Query("SELECT DISTINCT m FROM LampModeEntity m LEFT JOIN FETCH m.lampEntityList l ORDER BY m.id ASC, l.id ASC")
    List<LampModeEntity> findAllForWithLamps();
}
