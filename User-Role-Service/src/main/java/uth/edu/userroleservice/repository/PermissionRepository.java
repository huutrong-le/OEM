package uth.edu.userroleservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uth.edu.userroleservice.model.Permission;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Integer> {
    // ...
}
