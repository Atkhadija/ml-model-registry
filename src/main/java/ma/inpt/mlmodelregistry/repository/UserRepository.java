package ma.inpt.mlmodelregistry.repository;

import ma.inpt.mlmodelregistry.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository
        extends JpaRepository<User, String> {

    boolean existsByEmail(String email);
}