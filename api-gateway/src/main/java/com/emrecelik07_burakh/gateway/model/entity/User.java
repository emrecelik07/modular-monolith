package com.emrecelik07_burakh.gateway.model.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    private UUID id;

}
