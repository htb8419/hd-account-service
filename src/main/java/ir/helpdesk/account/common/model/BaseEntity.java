package ir.helpdesk.account.common.model;


import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Data
@MappedSuperclass
public abstract class BaseEntity<T extends Number> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private T id;
    @Column(unique = true, nullable = false, updatable = false, columnDefinition = "UUID")
    @UuidGenerator
    private UUID uid;
}