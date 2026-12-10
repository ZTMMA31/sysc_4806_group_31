package com.github.ztmma31.cpm.app.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Program {
    AERO_ENG("Aerospace Engineering"),
    ARCH_ENG("Architectural Conservation and Sustainability Engineering"),
    BIOMED_ELEC_ENG("Biomedical and Electrical Engineering"),
    BIOMED_MECH_ENG("Biomedical and Mechanical Engineering"),
    CIVIL_ENG("Civil Engineering"),
    COM_ENG("Communications Engineering"),
    COMPSYS_ENG("Computer Systems Engineering"),
    ELEC_ENG("Electrical Engineering"),
    ENG_PHYS("Engineering Physics"),
    ENVIRO_ENG("Environmental Engineering"),
    MECH_ENG("Mechanical Engineering"),
    MECHATRONICS_ENG("Mechatronics Engineering"),
    SOFT_ENG("Software Engineering"),
    SUSTAINABLE_ENERGY_ENG("Sustainable and Renewable Energy Engineering");

    private final String displayName;

    /// Returns the name used in JSON web requests and in the database.
    /// The enum name must not change.
    public String getInternalName() {
        return this.name();
    }
}
