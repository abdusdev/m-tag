package com.aio.plate.controller;

import com.aio.plate.model.Owner;
import com.aio.plate.service.TollService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/toll")
public class TollController {

    private final TollService tolls;

    public TollController(TollService tolls) {
        this.tolls = tolls;
    }

    /** Open to the toll booth device, so it asks for no login. */
    @PostMapping("/scan")
    public TollResponse scan(@Valid @RequestBody ScanRequest request) {
        return TollResponse.from(tolls.scan(request.tagId(), request.plazaId()));
    }

    /** The plazas a toll booth can be. */
    @GetMapping("/plazas")
    public List<PlazaResponse> plazas() {
        return tolls.plazas().stream()
                .map(plaza ->
                        new PlazaResponse(plaza.getId(), plaza.getName(), plaza.getLocation()))
                .toList();
    }

    @GetMapping("/history")
    public List<TollResponse> history(Owner owner) {
        return tolls.history(owner).stream().map(TollResponse::from).toList();
    }

    public record ScanRequest(
            @NotBlank(message = "Tag ID is required") String tagId,
            @NotNull(message = "Toll plaza is required") Long plazaId) {}

    public record PlazaResponse(Long id, String name, String location) {}
}
