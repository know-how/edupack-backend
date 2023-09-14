package com.edupack.Leave.context.Models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.commons.jpa.Stages;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
@Getter
@Setter
public class HumanResourceLeaveApprovalStage extends Stages {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
