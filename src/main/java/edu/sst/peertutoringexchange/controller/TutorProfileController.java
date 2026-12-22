package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class TutorProfileController {

    private final TutorProfileService profileService;

    public TutorProfileController(TutorProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutorProfileResponse create(@Valid @RequestBody TutorProfileCreateRequest request) {
        return profileService.create(request);
    }

    @GetMapping
    public List<TutorProfileResponse> findAll() {
        return profileService.findAll();
    }

    @GetMapping("/{id}")
    public TutorProfileResponse findById(@PathVariable Long id) {
        return profileService.findById(id);
    }

    @PutMapping("/{id}")
    public TutorProfileResponse replace(@PathVariable Long id,
                              @Valid @RequestBody TutorProfileReplaceRequest request) {
        return profileService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public TutorProfileResponse patch(@PathVariable Long id,
                            @Valid @RequestBody TutorProfilePatchRequest request) {
        return profileService.patch(id, request);
    }

    @GetMapping("/search")
    public List<TutorProfileResponse> searchByTag(@RequestParam String tag) {
        return profileService.searchByTag(tag);
    }
}
