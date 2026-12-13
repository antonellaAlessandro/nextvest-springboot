package nextvest.controller;

import nextvest.dto.EvolutionPointResponse;
import nextvest.security.AccessGuard;
import nextvest.service.EvolutionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/portfolios")
public class EvolutionController {

    private final EvolutionService evolutionService;
    private final AccessGuard accessGuard;

    public EvolutionController(EvolutionService evolutionService, AccessGuard accessGuard) {
        this.evolutionService = evolutionService;
        this.accessGuard = accessGuard;
    }

    @GetMapping("/user/{userId}/evolution")
    public ResponseEntity<List<EvolutionPointResponse>> getEvolution(@PathVariable Integer userId,
                                                                     Authentication authentication) {
        accessGuard.checkOwnerOrAdmin(userId, authentication);
        return ResponseEntity.ok(evolutionService.getEvolution(userId));
    }
}
