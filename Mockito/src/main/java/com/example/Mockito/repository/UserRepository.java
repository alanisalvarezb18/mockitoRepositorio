package com.example.Mockito.repository;

import com.example.Mockito.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    List<User> findByName (String name);

    List<User> findAllByOrderByNameAsc();

    User findByEmailAndPassword(String email, String password);
    //
    @Query("SELECT u FROM User u WHERE u.rol = :rol")
    List<User> buscarRoles(@Param("rol") String rol);

    @Query("SELECT u FROM User u WHERE u.email =:email AND u.password=:password")
    User verificarCredenciales(@Param("email") String email, @Param ("password") String password);

}