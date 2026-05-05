package bg.inventory.user.repository;

import bg.inventory.user.dto.response.UserResponse;
import bg.inventory.user.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface IUserRepository extends JpaRepository<Users, Long> {

    Optional<Users> findUsersByEmail(String email);

}
