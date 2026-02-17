package com.example.audiobooks.controller;

import com.example.audiobooks.dto.AudiobookDto;
import com.example.audiobooks.dto.DataTablesResponse;
import com.example.audiobooks.service.AudiobookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/audiobooks")
@CrossOrigin(origins = "*")
public class AudiobookController {

    private final AudiobookService service;

    public AudiobookController(AudiobookService service) {
        this.service = service;
    }

    /**
     * GET /api/audiobooks
     * Returns all books ordered by: pinned DESC, readOrder ASC.
     * DataTables calls this on load and after create/delete.
     */
    @GetMapping
    public DataTablesResponse getAll() {
        return new DataTablesResponse(service.findAll());
    }

    /**
     * POST /api/audiobooks
     * Unified DataTables Editor endpoint.
     * Dispatches on the "action" request parameter:
     *   create  — insert new row
     *   edit    — update fields (also used by RowReorder for bulk readOrder updates)
     *   remove  — delete rows
     */
    @PostMapping
    public ResponseEntity<DataTablesResponse> handleEditorAction(
            @RequestParam String action,
            @RequestParam Map<String, String> params) {

        try {
            List<AudiobookDto> result = switch (action) {
                case "create" -> service.create(params);
                case "edit"   -> service.edit(params);
                case "remove" -> { service.delete(params); yield List.of(); }
                default       -> throw new IllegalArgumentException("Unknown action: " + action);
            };
            return ResponseEntity.ok(new DataTablesResponse(result));
        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(new DataTablesResponse("Error: " + ex.getMessage()));
        }
    }

    /**
     * POST /api/audiobooks/reorder
     * Called by RowReorder drag-and-drop.
     * Body: data[{id}][readOrder]=N for each affected row.
     * Uses JDBC batch update for performance.
     */
    @PostMapping("/reorder")
    public ResponseEntity<DataTablesResponse> reorder(
            @RequestParam Map<String, String> params) {
        try {
            List<AudiobookDto> updated = service.reorder(params);
            return ResponseEntity.ok(new DataTablesResponse(updated));
        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(new DataTablesResponse("Reorder failed: " + ex.getMessage()));
        }
    }

    /**
     * POST /api/audiobooks/pin
     * Pins or unpins a list of IDs, moving them to the top (or back).
     * Body: { "ids": [1,2,3], "pinned": true }
     */
    @PostMapping("/pin")
    public ResponseEntity<DataTablesResponse> pin(
            @RequestBody PinRequest request) {
        try {
            List<AudiobookDto> updated = service.setPinned(request.getIds(), request.isPinned());
            return ResponseEntity.ok(new DataTablesResponse(updated));
        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(new DataTablesResponse("Pin failed: " + ex.getMessage()));
        }
    }

    // ── Inner DTO for pin request ─────────────────────────────────────────

    public static class PinRequest {
        private List<Long> ids;
        private boolean pinned;

        public List<Long> getIds() { return ids; }
        public void setIds(List<Long> ids) { this.ids = ids; }

        public boolean isPinned() { return pinned; }
        public void setPinned(boolean pinned) { this.pinned = pinned; }
    }
}
