package co.analisys.biblioteca.controller;

import co.analisys.biblioteca.model.LibroId;
import co.analisys.biblioteca.model.Prestamo;
import co.analisys.biblioteca.model.PrestamoId;
import co.analisys.biblioteca.model.UsuarioId;
import co.analisys.biblioteca.service.CirculacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/circulacion")
@Tag(name = "Circulación de Libros", description = "API para gestión de préstamos y devoluciones de libros")
public class CirculacionController {
    @Autowired
    private CirculacionService circulacionService;

    @PostMapping("/prestar")
    @PreAuthorize("hasAnyRole('ROLE_LIBRARIAN', 'ROLE_ADMIN')")
    @Operation(summary = "Prestar libro", description = "Registra el préstamo de un libro a un usuario específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Libro prestado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Libro no disponible o usuario no válido"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol LIBRARIAN o ADMIN")
    })
    public void prestarLibro(
            @Parameter(description = "ID único del usuario") @RequestParam String usuarioId, 
            @Parameter(description = "ID único del libro") @RequestParam String libroId) {
        circulacionService.prestarLibro(new UsuarioId(usuarioId), new LibroId(libroId));
    }

    @PostMapping("/devolver")
    @PreAuthorize("hasAnyRole('ROLE_LIBRARIAN', 'ROLE_ADMIN', 'ROLE_USER')")
    @Operation(summary = "Devolver libro", description = "Registra la devolución de un libro prestado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Libro devuelto exitosamente"),
        @ApiResponse(responseCode = "400", description = "Préstamo no válido o ya devuelto"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol válido")
    })
    public void devolverLibro(@Parameter(description = "ID único del préstamo") @RequestParam String prestamoId) {
        circulacionService.devolverLibro(new PrestamoId(prestamoId));
    }

    @GetMapping("/prestamos")
    @PreAuthorize("hasAnyRole('ROLE_LIBRARIAN', 'ROLE_ADMIN')")
    @Operation(summary = "Obtener todos los préstamos", description = "Recupera la lista completa de todos los préstamos activos")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de préstamos recuperada exitosamente"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol LIBRARIAN o ADMIN")
    })
    public List<Prestamo> obtenerTodosPrestamos() {
        return circulacionService.obtenerTodosPrestamos();
    }
}
