package co.analisys.biblioteca.controller;

import co.analisys.biblioteca.model.Libro;
import co.analisys.biblioteca.model.LibroId;
import co.analisys.biblioteca.service.CatalogoService;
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
@RequestMapping("/libros")
@Tag(name = "Catálogo de Libros", description = "API para gestión del catálogo de libros de la biblioteca")
public class CatalogoController {
    private final CatalogoService catalogoService;

    @Autowired
    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_LIBRARIAN')")
    @Operation(summary = "Obtener libro por ID", description = "Recupera un libro específico de la biblioteca por su identificador único")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Libro encontrado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol LIBRARIAN")
    })
    public Libro obtenerLibro(@Parameter(description = "ID único del libro") @PathVariable String id) {
        return catalogoService.obtenerLibro(new LibroId(id));
    }

    @GetMapping("/{id}/disponible")
    @PreAuthorize("hasRole('ROLE_LIBRARIAN')")
    @Operation(summary = "Verificar disponibilidad del libro", description = "Verifica si un libro específico está disponible para préstamo")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estado de disponibilidad verificado"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol LIBRARIAN")
    })
    public boolean isLibroDisponible(@Parameter(description = "ID único del libro") @PathVariable String id) {
        Libro libro = catalogoService.obtenerLibro(new LibroId(id));
        return libro != null && libro.isDisponible();
    }

    @PutMapping("/{id}/disponibilidad")
    @PreAuthorize("hasRole('ROLE_LIBRARIAN')")
    @Operation(summary = "Actualizar disponibilidad del libro", description = "Actualiza el estado de disponibilidad de un libro específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Disponibilidad actualizada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol LIBRARIAN")
    })
    public void actualizarDisponibilidad(
            @Parameter(description = "ID único del libro") @PathVariable String id, 
            @Parameter(description = "Estado de disponibilidad (true = disponible, false = no disponible)") @RequestBody boolean disponible) {
        catalogoService.actualizarDisponibilidad(new LibroId(id), disponible);
    }

    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('ROLE_LIBRARIAN', 'ROLE_ADMIN', 'ROLE_USER')")
    @Operation(summary = "Buscar libros", description = "Busca libros en el catálogo según un criterio específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Búsqueda realizada exitosamente"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol válido")
    })
    public List<Libro> buscarLibros(@Parameter(description = "Criterio de búsqueda (título, autor, ISBN, etc.)") @RequestParam String criterio) {
        return catalogoService.buscarLibros(criterio);
    }
}
