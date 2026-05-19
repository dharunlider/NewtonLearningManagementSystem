package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MarkUpdateRequest {
    private String module;
    private int mark;
}
