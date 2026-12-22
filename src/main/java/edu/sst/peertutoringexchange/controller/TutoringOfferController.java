package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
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
@RequestMapping("/api/listings")
public class TutoringOfferController {

    private final TutoringOfferService offerService;

    public TutoringOfferController(TutoringOfferService offerService) {
        this.offerService = offerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutoringOfferResponse create(@Valid @RequestBody TutoringOfferCreateRequest request) {
        return offerService.create(request);
    }

    @GetMapping
    public List<TutoringOfferResponse> findAll() {
        return offerService.findAll();
    }

    @GetMapping("/{id}")
    public TutoringOfferResponse findById(@PathVariable Long id) {
        return offerService.findById(id);
    }

    @PutMapping("/{id}")
    public TutoringOfferResponse replace(@PathVariable Long id,
                              @Valid @RequestBody TutoringOfferReplaceRequest request) {
        return offerService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public TutoringOfferResponse patch(@PathVariable Long id,
                            @Valid @RequestBody TutoringOfferPatchRequest request) {
        return offerService.patch(id, request);
    }

    @GetMapping("/search")
    public List<TutoringOfferResponse> searchByTag(@RequestParam String tag) {
        return offerService.searchByTag(tag);
    }

    @GetMapping("/by-owner/{ownerId}")
    public List<TutoringOfferResponse> findByOwnerId(@PathVariable Long ownerId) {
        return offerService.findByOwnerId(ownerId);
    }
}
