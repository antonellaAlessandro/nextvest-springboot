package nextvest.controller;

import nextvest.model.Instrument;
import nextvest.service.AdminInstrumentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Solo para administradores (SecurityConfig ya exige ROLE_ADMIN en /api/admin/**).
@RestController
@RequestMapping("/api/admin/instruments")
public class AdminInstrumentController {

    private final AdminInstrumentService adminInstrumentService;

    public AdminInstrumentController(AdminInstrumentService adminInstrumentService) {
        this.adminInstrumentService = adminInstrumentService;
    }

    /** Todos los instrumentos, activos e inactivos. */
    @GetMapping
    public ResponseEntity<List<Instrument>> list() {
        return ResponseEntity.ok(adminInstrumentService.listAll());
    }

    @PostMapping
    public ResponseEntity<Instrument> create(@RequestBody Instrument instrument) {
        return ResponseEntity.ok(adminInstrumentService.create(instrument));
    }

    /** Activa o desactiva un instrumento (si está inactivo no aparece en el mercado). */
    @PutMapping("/{id}/toggle")
    public ResponseEntity<Void> toggle(@PathVariable Integer id) {
        adminInstrumentService.toggle(id);
        return ResponseEntity.ok().build();
    }
}
