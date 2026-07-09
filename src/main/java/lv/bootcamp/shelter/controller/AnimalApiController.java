package lv.bootcamp.shelter.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lv.bootcamp.shelter.dto.AnimalCreateRequest;
import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.service.AnimalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for shelter animal endpoints.
 * Returns JSON — does not render HTML pages.
 */
@Tag(
        name = "Animals",
        description = "Browse, create, and adopt shelter animals")
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/animals")
public class AnimalApiController {

    private final AnimalService animalService;

    @Operation(
            summary = "List all animals",
            description = "Returns all shelter animals sorted by ID.")
    @ApiResponse(
            responseCode = "200",
            description = "Animals returned successfully")
    @GetMapping
    public List<AnimalResponse> findAll() {
        return animalService.findAll();
    }

    @Operation(
            summary = "Find an animal by ID",
            description = "Returns one shelter animal with the requested ID.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Animal found"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Animal not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<AnimalResponse> findById(@Parameter(description = "ID of the animal", example = "1")
                                                   @PathVariable Long id) {
        return animalService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Lists adopted animals. Restricted to ROLE_ADMIN — see SecurityConfig.
     * Read-only, so it's a good endpoint for testing role-based JWT authorization:
     * calling it repeatedly (e.g. with/without a token, or with a ROLE_USER token)
     * has no side effects, unlike {@code POST /api/animals}.
     */
    @Operation(
            summary = "List adopted animals",
            description = "Returns all adopted animals. Requires the ADMIN role.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Adopted animals returned successfully"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required"),
            @ApiResponse(
                    responseCode = "403",
                    description = "ADMIN role required")
    })
    @GetMapping("/adopted")
    public List<AnimalResponse> findAdopted() {
        return animalService.findAdopted();
    }

    /**
     * Creates a new animal. Restricted to ROLE_ADMIN — see SecurityConfig.
     */
    @Operation(
            summary = "Create a new animal",
            description = "Creates an available shelter animal. Requires the ADMIN role.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Animal created successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Request validation failed"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required"),
            @ApiResponse(
                    responseCode = "403",
                    description = "ADMIN role required")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnimalResponse create(@RequestBody @Valid AnimalCreateRequest request) {
        return animalService.create(request);
    }

    /**
     * Adopts an animal as the currently logged-in user. Restricted to ROLE_USER
     * (not ROLE_ADMIN) — see SecurityConfig.
     */
    @Operation(
            summary = "Adopt an animal",
            description = "Adopts an available animal as the authenticated user. Requires the USER role.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Animal adopted successfully"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required"),
            @ApiResponse(
                    responseCode = "403",
                    description = "USER role required"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Animal not found"),
            @ApiResponse(
                    responseCode = "409",
                    description = "Animal is already adopted")
    })
    @PostMapping("/{id}/adopt")
    public ResponseEntity<AnimalResponse> adopt(@Parameter(description = "ID of the animal to adopt", example = "1") @PathVariable Long id, Authentication authentication) {
        return animalService.adopt(id, authentication.getName())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleAlreadyAdopted(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }
}
