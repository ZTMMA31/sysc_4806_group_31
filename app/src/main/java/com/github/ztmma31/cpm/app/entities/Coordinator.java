package com.github.ztmma31.cpm.app.entities;

import com.github.ztmma31.cpm.app.UserType;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
@Entity
public class Coordinator extends User {

    @Override
    public UserType getUserType() {
        return UserType.COORDINATOR;
    }
}
