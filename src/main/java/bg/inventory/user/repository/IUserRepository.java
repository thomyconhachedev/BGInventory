package bg.inventory.user.repository;

import bg.inventory.user.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface IUserRepository extends JpaRepository<Users, Long> {
    Users getUsersById(Long id);

}
