package com.example.Mockito.controller;


import com.example.Mockito.model.DTO.UserDTO;
import com.example.Mockito.model.User;
import com.example.Mockito.model.DTO.LoginDTO;
import com.example.Mockito.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<?> findAll(){
        return ResponseEntity.ok(this.userService.findAll());
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveUser(@Validated @RequestBody User user, BindingResult result){


        if(result.hasErrors()){

            Map<String, String> errors=new HashMap<>();

            for (FieldError error : result.getFieldErrors()){
                errors.put(error.getField(),error.getDefaultMessage());
            }

            return ResponseEntity.badRequest().body(errors);
        }

        UserDTO dto=this.userService.saveUser(user);

        if(dto==null){
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("El usuario con el ID "+user.getId()+" ya se encuentra registrado!");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    // Nuevo
    @GetMapping("/name/{name}")
    public ResponseEntity<?> findByName(@PathVariable String name){
        if(this.userService.findByName(name).isEmpty()){
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body("El nombre de usuario no se encuentra");
        }
        return ResponseEntity.ok(this.userService.findByName(name));
    }

    @GetMapping("/order")
    public ResponseEntity<?> findAllByOrderByNameAsc() {
        return ResponseEntity.ok(this.userService.findAllByOrderByNameAsc());
    }

    @GetMapping ("/{rol}")
    public ResponseEntity<?> buscarRoles (@PathVariable String rol){
        return ResponseEntity.ok(this.userService.buscarRoles(rol));
    }

    @GetMapping("/{email}/{password}")
    public ResponseEntity<?> findByEmailAndPassword(@PathVariable String email, @PathVariable String password){
        return ResponseEntity.ok(this.userService.findByEmailandPassword(email, password));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login (@RequestBody LoginDTO dtoLogin){
        User user = this.userService.findByEmailandPasswordLogin(dtoLogin.getEmail(),dtoLogin.getPassword());
        if (user == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales Incorrectas");
        }
        return ResponseEntity.ok("Bienvenido "+user.getName());
    }


    @GetMapping("/id/{id}")
    public ResponseEntity<?> findById(@PathVariable Integer id){

        User user = this.userService.findById(id);

        if(user == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Usuario no encontrado");
        }

        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id){

        User user = this.userService.findById(id);

        if(user == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Usuario no encontrado");
        }

        this.userService.deleteUser(id);

        return ResponseEntity.ok("Usuario eliminado correctamente");
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editUser(@PathVariable Integer id,
                                      @RequestBody User userEdit){

        UserDTO dto = this.userService.editUser(id, userEdit);

        if(dto == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Usuario no encontrado");
        }

        return ResponseEntity.ok(dto);
    }

}

