package co.analisys.biblioteca.controller;

import co.analisys.biblioteca.model.Email;
import co.analisys.biblioteca.model.Usuario;
import co.analisys.biblioteca.model.UsuarioId;
import co.analisys.biblioteca.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Gestión de Usuarios", description = "API para gestión de usuarios de la biblioteca")
public class UsuarioController {
    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_LIBRARIAN')")
    @Operation(summary = "Obtener usuario por ID", description = "Recupera la información de un usuario específico por su identificador único")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuario encontrado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol ADMIN o LIBRARIAN")
    })
    public Usuario obtenerUsuario(@Parameter(description = "ID único del usuario") @PathVariable String id) {
        return usuarioService.obtenerUsuario(new UsuarioId(id));
    }

    @PutMapping("/{id}/email")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Cambiar email del usuario", description = "Actualiza la dirección de email de un usuario específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Email actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Email no válido"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol ADMIN")
    })
    public void cambiarEmail(
            @Parameter(description = "ID único del usuario") @PathVariable String id, 
            @Parameter(description = "Nueva dirección de email") @RequestBody String nuevoEmail) {
        usuarioService.cambiarEmailUsuario(new UsuarioId(id), new Email(nuevoEmail));
    }
}
