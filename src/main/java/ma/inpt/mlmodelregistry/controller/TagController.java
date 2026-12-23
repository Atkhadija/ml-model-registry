
package ma.inpt.mlmodelregistry.controller;

import ma.inpt.mlmodelregistry.service.ModelService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final ModelService modelService;

    public TagController(ModelService modelService) {
        this.modelService = modelService;
    }

    @GetMapping
    public ResponseEntity<List<String>> getAllTags() {

        return ResponseEntity.ok(modelService.getAllTags());
    }
}
