package com.org.wf.api.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "task_dependencies")
public class TaskDependencyEntity {

    @EmbeddedId
    TaskDependencyId id;
}
