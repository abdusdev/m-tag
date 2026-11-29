package com.aio.plate.controller;

import com.aio.plate.service.TollService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
        return TollResponse.from(tolls.scan(request.tagId()));
    }

    public record ScanRequest(@NotBlank(message = "Tag ID is required") String tagId) {}
}
