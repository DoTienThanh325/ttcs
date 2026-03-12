package com.management.employee.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.management.employee.Entity.ContractEntity;
import com.management.employee.Repository.Custom.ContractRepositoryCustom;

public interface ContractRepository extends JpaRepository<ContractEntity, Integer>, ContractRepositoryCustom {

}
