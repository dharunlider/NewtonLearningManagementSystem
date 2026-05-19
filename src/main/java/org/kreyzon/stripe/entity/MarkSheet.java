package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Embeddable;

@Embeddable
@Getter
@Setter
public class MarkSheet {
    private String module;
    private int mark;
    private String moduleNameCode;

    public MarkSheet() {}

    public MarkSheet(String module, String moduleNameCode, int mark) {
        this.module = module;
        this.moduleNameCode = moduleNameCode;
        this.mark = mark;
    }
}
