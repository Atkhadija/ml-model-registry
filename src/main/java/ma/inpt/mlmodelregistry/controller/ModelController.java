
package ma.inpt.mlmodelregistry.controller;

import ma.inpt.mlmodelregistry.dto.*;
import ma.inpt.mlmodelregistry.service.ModelService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/models")
@Validated
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    @GetMapping
    public ResponseEntity<ListResponse<ModelPreviewDTO>> getAllModels(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit) {

        return ResponseEntity.ok(
                modelService.getAllModels(page, limit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModelDTO> getModelById(
            @PathVariable String id) {

        return ResponseEntity.ok(
                modelService.getModelById(id));
    }

    @GetMapping("/owner/{userId}")
    public ResponseEntity<ListResponse<ModelPreviewDTO>> getModelsByUser(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit) {

        return ResponseEntity.ok(
                modelService.getModelsByUser(userId, page, limit));
    }

    @GetMapping("/tag/{tag}")
    public ResponseEntity<ListResponse<ModelPreviewDTO>> getModelsByTag(
            @PathVariable String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit) {

        return ResponseEntity.ok(
                modelService.getModelsByTag(tag, page, limit));
    }

    @PostMapping
    public ResponseEntity<ModelDTO> createModel(
            @Valid @RequestBody ModelCreateDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(modelService.createModel(dto));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ModelDTO> updateModel(
            @PathVariable String id,
            @Valid @RequestBody ModelUpdateDTO dto) {

        return ResponseEntity.ok(
                modelService.updateModel(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModel(
            @PathVariable String id) {

        modelService.deleteModel(id);

        return ResponseEntity.noContent().build();
    }
}
