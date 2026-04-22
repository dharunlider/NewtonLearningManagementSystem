package org.kreyzon.stripe.entity.Intake;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Entity
public class IntakeDetailsDay {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String day; // e.g., "Sunday", "Saturday"

    @ElementCollection
    @CollectionTable( name = "intake_details_day_sessions",joinColumns = @JoinColumn(name = "intake_details_day_id"))
    @MapKeyColumn(name = "session_name")
    @Column(name = "session_details")
    private Map<String,IntakeDetailsSession > sessions = new HashMap<>();

}
