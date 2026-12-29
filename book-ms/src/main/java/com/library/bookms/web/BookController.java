package com.library.bookms.web;

import com.library.bookms.dto.BookRequestDTO;
import com.library.bookms.dto.BookResponseDTO;
import com.library.bookms.service.BookServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Books", description = "Opérations CRUD de gestion des livres")
public class BookController {

    private final BookServiceInterface bookService;

    public BookController(BookServiceInterface bookService) {
        this.bookService = bookService;
    }

    @Operation(
            summary = "Lister tous les livres",
            description = "Récupère la liste complète des livres enregistrés dans la bibliothèque."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des livres récupérée avec succès")
    })
    @GetMapping("/books")
    public List<BookResponseDTO> getAllBooks() {
        return bookService.getAllBooks();
    }

    @Operation(
            summary = "Récupérer un livre par son ID",
            description = "Retourne les informations détaillées du livre correspondant à l'identifiant fourni."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Livre trouvé"),
            @ApiResponse(responseCode = "404", description = "Livre introuvable")
    })
    @GetMapping("/books/{id}")
    public ResponseEntity<BookResponseDTO> getBookById(
            @Parameter(description = "Identifiant du livre", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @Operation(
            summary = "Ajouter un nouveau livre",
            description = "Crée un nouveau livre à partir des données fournies dans le corps JSON."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Livre créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou corps JSON manquant")
    })
    @PostMapping("/books")
    public ResponseEntity<BookResponseDTO> createBook(@RequestBody BookRequestDTO requestDTO) {
        BookResponseDTO createdBook = bookService.createBook(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdBook);
    }

    @Operation(
            summary = "Modifier un livre existant",
            description = "Met à jour les informations d'un livre identifié par son ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Livre mis à jour avec succès"),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou corps JSON manquant"),
            @ApiResponse(responseCode = "404", description = "Livre introuvable")
    })
    @PutMapping("/books/{id}")
    public ResponseEntity<BookResponseDTO> updateBook(
            @Parameter(description = "Identifiant du livre à modifier", example = "1")
            @PathVariable Long id,
            @RequestBody BookRequestDTO requestDTO) {
        return ResponseEntity.ok(bookService.updateBook(id, requestDTO));
    }

    @Operation(
            summary = "Supprimer un livre",
            description = "Supprime définitivement un livre identifié par son ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Livre supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Livre introuvable")
    })
    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "Identifiant du livre à supprimer", example = "1")
            @PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

}
