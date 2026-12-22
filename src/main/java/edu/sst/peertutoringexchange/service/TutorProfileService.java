package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class TutorProfileService {

    private final TutorProfileRepository profileRepository;

    public TutorProfileService(TutorProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = cleanEmail(request.email());
        checkEmailIsFree(email, null);

        TutorProfile profile = new TutorProfile();
        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(request.bio().trim());
        profile.setTags(TagCleaner.clean(request.tags()));
        return save(profile);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return toResponseList(profileRepository.findAll(Sort.by("id")));
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    // PUT: every editable field is overwritten, the id stays the same
    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = getProfile(id);
        String email = cleanEmail(request.email());
        checkEmailIsFree(email, id);

        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(request.bio().trim());
        profile.setTags(TagCleaner.clean(request.tags()));
        return save(profile);
    }

    // PATCH: only the fields that are not null are changed
    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = getProfile(id);

        if (request.email() != null) {
            String email = cleanEmail(request.email());
            checkEmailIsFree(email, id);
            profile.setEmail(email);
        }
        if (request.name() != null) {
            profile.setName(request.name().trim());
        }
        if (request.bio() != null) {
            profile.setBio(request.bio().trim());
        }
        if (request.tags() != null) {
            profile.setTags(TagCleaner.clean(request.tags()));
        }
        return save(profile);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        if (tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag must not be blank");
        }
        return toResponseList(profileRepository.findDistinctByTag(tag.trim()));
    }

    private TutorProfile getProfile(Long id) {
        Optional<TutorProfile> profile = profileRepository.findById(id);
        if (profile.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile " + id + " not found");
        }
        return profile.get();
    }

    private String cleanEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    // ownId is the profile being updated (it may keep its own email), or null when creating
    private void checkEmailIsFree(String email, Long ownId) {
        Optional<TutorProfile> existing = profileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(ownId)) {
            throw emailConflict();
        }
    }

    private TutorProfileResponse save(TutorProfile profile) {
        try {
            TutorProfile saved = profileRepository.save(profile);
            profileRepository.flush();
            return toResponse(saved);
        } catch (DataIntegrityViolationException e) {
            // two requests used the same email at the same moment, the unique constraint stopped one
            throw emailConflict();
        }
    }

    private ResponseStatusException emailConflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "This contact email is already used");
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                new ArrayList<>(profile.getTags()));
    }

    private List<TutorProfileResponse> toResponseList(List<TutorProfile> profiles) {
        List<TutorProfileResponse> responses = new ArrayList<>();
        for (TutorProfile profile : profiles) {
            responses.add(toResponse(profile));
        }
        return responses;
    }
}
