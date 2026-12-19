package rgb.lamp.pet.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import rgb.lamp.pet.model.LampEntity;
import rgb.lamp.pet.model.LampModeEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.tuple;


@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class LampModeRepositoryTest {

    @ServiceConnection()
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private LampModeRepository lampModeRepository;

    @BeforeEach
    void setUp(){

        LampEntity lamp1 = new LampEntity();
        lamp1.setRed(200);
        lamp1.setGreen(50);
        lamp1.setBlue(100);
        lamp1.setFadeMs(5000L);

        LampEntity lamp2 = new LampEntity();
        lamp2.setRed(100);
        lamp2.setGreen(150);
        lamp2.setBlue(10);
        lamp2.setFadeMs(500L);

        LampModeEntity modeEntity = new LampModeEntity();
        modeEntity.getLampEntityList().add(lamp1);
        modeEntity.getLampEntityList().add(lamp2);

        lamp1.setLampModeEntity(modeEntity);
        lamp2.setLampModeEntity(modeEntity);

        lampModeRepository.save(modeEntity);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("тест сохранения findAllForWithLamps ")
    void ifFindAllForWithLamps_thenSuccessful(){

        List<LampModeEntity> testList = lampModeRepository.findAllForWithLamps();

        assertThat(testList).hasSize(1);

        List<LampEntity> lampEntityList = testList.getFirst().getLampEntityList();

        assertThat(lampEntityList)
                .hasSize(2)
                .extracting(LampEntity::getRed, LampEntity::getGreen, LampEntity::getBlue)
                .containsExactly(
                        tuple(200, 50, 100),
                        tuple(100, 150, 10)
                );
    }

}