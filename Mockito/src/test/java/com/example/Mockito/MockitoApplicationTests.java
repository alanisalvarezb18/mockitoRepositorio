package com.example.Mockito;


import com.example.Mockito.model.DTO.UserDTO;
import com.example.Mockito.model.User;
import com.example.Mockito.repository.UserRepository;
import com.example.Mockito.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

class UserServiceTest {

    // Se crea un objeto simulado (mock) del repositorio, Mockito reemplaza el comportamiento real del repositorio, evitando el acceso a una base de datos durante las pruebas.
    @Mock
    private UserRepository userRepository;


    // Se crea una instancia real del servicio y se le inyecta, automáticamente el repositorio simulado.
    @InjectMocks
    private UserService userService;

    // Objeto que será utilizado como dato de prueba.
    private User user;

    // Metodo que se ejecuta antes de cada prueba. Permite inicializar datos comunes y evitar repetir codigo.
    @BeforeEach
    void setUp() {

        // Creación de un usuario de prueba.
        user = new User(
                1,
                "Valeria",
                "ValeeeRiA@gmail.com",
                "123",
                "Admin"
        );

    }


    // Escenario ecitoso
    // Verifica que el usuario se guarde correctamente cuando no existe previamente.
    @Test

    void saveUserCorrectamente() {

        // Simula que el repositorio busca el usuario  y no encuentra registros.
        when(userRepository.findById(1))
                .thenReturn(Optional.empty());

        // Simula el comportamiento del guardado.
        when(userRepository.save(user))
                .thenReturn(user);

        // Se ejecuta el metodo del servicio.
        UserDTO resultado = userService.saveUser(user);

        // Se valida que el resultado no sea nulo.
        assertNotNull(resultado);

        // Se verifica que el nombre coincida.
        assertEquals("Valeria", resultado.getName());

        // Se comprueba que el repositorio fue consultado.
        verify(userRepository)
                .findById(1);

        // Se verifica que el metodo save fue ejecutado.
        verify(userRepository)
                .save(user);

    }

    //Escenario de error
    @Test

    void saveUserYaExiste() {

        // Simula que el usuario ya está registrado.
        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        // Se ejecuta el servicio.
        UserDTO resultado = userService.saveUser(user);

        // Se espera que el resultado sea nulo indicando que no se realizó el guardado.
        assertNull(resultado);

        // Se verifica que sí se realizó la búsqueda.
        verify(userRepository)
                .findById(1);

        // Se verifica que nunca se llamó al metodo save.
        verify(userRepository, never())
                .save(any(User.class));

    }

    // ESCENARIO EXITOSO
    @Test

    void findAllCorrectamente() {

        // Lista simulada de usuarios.
        List<User> usuarios = List.of(

                user,

                new User(
                        2,
                        "Alanis",
                        "alanis@gmail.com",
                        "23444",
                        "Cliente"
                )

        );

        // Simulación del metodo findAll().
        when(userRepository.findAll())
                .thenReturn(usuarios);

        // Ejecución del servicio.
        List<UserDTO> resultado = userService.findAll();

        // Validación de cantidad esperada.
        assertEquals(2, resultado.size());

        // Verificación de llamada al repositorio.
        verify(userRepository)
                .findAll();

    }

    // Escenario exitoso
    // Verifica que el servicio invoque correctamente la eliminación del usuario.
    @Test

    void deleteUserCorrectamente() {

        // Se ejecuta la eliminación.
        userService.deleteUser(1);

        // Se verifica que el repositorio recibió la solicitud de eliminación.
        verify(userRepository)
                .deleteById(1);

    }

    // Escenario de error
// Verifica el comportamiento del servicio cuando ocurre una excepción al intentar guardar.

    @Test

    void saveUserErrorRepositorio() {

        // Simula que el usuario no existe previamente.
        when(userRepository.findById(1))
                .thenReturn(Optional.empty());

        // Simula un error durante el guardado del usuario, permite provocar excepciones sin depender de una base de datos real.
        when(userRepository.save(user))
                .thenThrow(new RuntimeException("Error al guardar"));

        // Se verifica que el servicio lance la excepción esperada.
        assertThrows(
                RuntimeException.class,
                () -> userService.saveUser(user)
        );

        // Se comprueba que el metodo save sí fue invocado.
        verify(userRepository)
                .save(user);

    }


}