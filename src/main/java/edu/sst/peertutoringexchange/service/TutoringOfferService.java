package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TutoringOfferService {

    private final TutoringOfferRepository offerRepository;
    private final TutorProfileRepository profileRepository;

    public TutoringOfferService(TutoringOfferRepository offerRepository, TutorProfileRepository profileRepository) {
        this.offerRepository = offerRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutoringOffer offer = new TutoringOffer();
        offer.setOwner(getOwner(request.ownerId()));
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.setTags(TagCleaner.clean(request.tags()));
        return toResponse(offerRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return toResponseList(offerRepository.findAll(Sort.by("id")));
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(getOffer(id));
    }

    // PUT: every editable field is overwritten, the id stays the same
    @Transactional
    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = getOffer(id);
        offer.setOwner(getOwner(request.ownerId()));
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.setTags(TagCleaner.clean(request.tags()));
        return toResponse(offerRepository.save(offer));
    }

    // PATCH: only the fields that are not null are changed
    @Transactional
    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = getOffer(id);

        if (request.ownerId() != null) {
            offer.setOwner(getOwner(request.ownerId()));
        }
        if (request.title() != null) {
            offer.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            offer.setDescription(request.description().trim());
        }
        if (request.tags() != null) {
            offer.setTags(TagCleaner.clean(request.tags()));
        }
        return toResponse(offerRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        if (tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag must not be blank");
        }
        return toResponseList(offerRepository.findDistinctByTag(tag.trim()));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        getOwner(ownerId); // gives 404 if the profile does not exist
        return toResponseList(offerRepository.findByOwner_Id(ownerId));
    }

    private TutoringOffer getOffer(Long id) {
        Optional<TutoringOffer> offer = offerRepository.findById(id);
        if (offer.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutoring offer " + id + " not found");
        }
        return offer.get();
    }

    private TutorProfile getOwner(Long ownerId) {
        Optional<TutorProfile> owner = profileRepository.findById(ownerId);
        if (owner.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile " + ownerId + " not found");
        }
        return owner.get();
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        return new TutoringOfferResponse(
                offer.getId(),
                offer.getTitle(),
                offer.getDescription(),
                new ArrayList<>(offer.getTags()),
                offer.getOwner().getId());
    }

    private List<TutoringOfferResponse> toResponseList(List<TutoringOffer> offers) {
        List<TutoringOfferResponse> responses = new ArrayList<>();
        for (TutoringOffer offer : offers) {
            responses.add(toResponse(offer));
        }
        return responses;
    }
}
