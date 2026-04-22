package org.kreyzon.stripe.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionDto {
    private String sessionId;
    private String paid;
    private Long amount;
    private String name;

}
