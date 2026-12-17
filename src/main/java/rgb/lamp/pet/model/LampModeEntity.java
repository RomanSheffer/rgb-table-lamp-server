package rgb.lamp.pet.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "lamp_modes")
public class LampModeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mode_id")
    private Long id;

    @OneToMany(mappedBy = "lampModeEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LampEntity> lampEntityList = new ArrayList<>();



}
