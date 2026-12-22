package edu.sst.peertutoringexchange;

import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PeerTutoringExchangeApplicationTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TutorProfileRepository profileRepository;
    @Autowired
    private TutoringOfferRepository offerRepository;

    private Long ashaId;
    private Long offerId;

    // every test starts with only the sample data from the lab sheet
    @BeforeEach
    void addSampleData() throws Exception {
        offerRepository.deleteAll();
        profileRepository.deleteAll();

        sendPost("/api/profiles", """
                {"name": "Asha Rao", "email": "asha@example.test",
                 "bio": "Teaches Java to beginners", "tags": ["java"]}""")
                .andExpect(status().isCreated());
        ashaId = profileRepository.findByEmailIgnoreCase("asha@example.test").get().getId();

        sendPost("/api/listings", offerJson("Java collections practice", ashaId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(ashaId));
        offerId = offerRepository.findAll().get(0).getId();
    }

    // ---------- profiles ----------

    @Test
    void createdProfileCanBeListedAndRead() throws Exception {
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/profiles/" + ashaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$.id").value(ashaId))
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andExpect(jsonPath("$.bio").value("Teaches Java to beginners"))
                .andExpect(jsonPath("$.tags[0]").value("java"));
    }

    @Test
    void putReplacesTheWholeProfileAndKeepsTheId() throws Exception {
        sendPut("/api/profiles/" + ashaId, """
                {"id": 999, "name": "Asha R", "email": "asha.new@example.test",
                 "bio": "Teaches Spring", "tags": ["spring", "java"]}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ashaId))
                .andExpect(jsonPath("$.name").value("Asha R"))
                .andExpect(jsonPath("$.email").value("asha.new@example.test"))
                .andExpect(jsonPath("$.bio").value("Teaches Spring"))
                .andExpect(jsonPath("$.tags.length()").value(2));
    }

    @Test
    void putWithAMissingFieldIsRejected() throws Exception {
        sendPut("/api/profiles/" + ashaId, "{\"name\": \"Only name\"}")
                .andExpect(status().isBadRequest());
        sendPut("/api/listings/" + offerId, "{\"title\": \"Only title\"}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchChangesOneProfileFieldAndNullMeansNoChange() throws Exception {
        sendPatch("/api/profiles/" + ashaId, "{\"bio\": \"New bio\", \"name\": null, \"tags\": null}")
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/profiles/" + ashaId))
                .andExpect(jsonPath("$.bio").value("New bio"))
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andExpect(jsonPath("$.tags[0]").value("java"));
    }

    @Test
    void duplicateEmailGives409() throws Exception {
        // same email in different letter case
        sendPost("/api/profiles", profileJson("Copy", "ASHA@Example.test"))
                .andExpect(status().isConflict());

        sendPost("/api/profiles", profileJson("Ravi", "ravi@example.test"))
                .andExpect(status().isCreated());
        Long raviId = profileRepository.findByEmailIgnoreCase("ravi@example.test").get().getId();

        sendPut("/api/profiles/" + raviId, profileJson("Ravi", "asha@example.test"))
                .andExpect(status().isConflict());
        sendPatch("/api/profiles/" + raviId, "{\"email\": \"asha@example.test\"}")
                .andExpect(status().isConflict());

        // keeping your own email is not a conflict
        sendPut("/api/profiles/" + raviId, profileJson("Ravi K", "ravi@example.test"))
                .andExpect(status().isOk());
    }

    @Test
    void profileTagSearchIgnoresCaseAndMatchesTheCompleteTag() throws Exception {
        sendPost("/api/profiles", """
                {"name": "Ravi", "email": "ravi@example.test", "bio": "Web tutor",
                 "tags": ["JavaScript", "javascript"]}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tags.length()").value(1));

        mockMvc.perform(get("/api/profiles/search").param("tag", "JaVa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(ashaId));
        mockMvc.perform(get("/api/profiles/search").param("tag", "python"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ---------- listings ----------

    @Test
    void offerCanBeListedReadAndFoundThroughItsOwner() throws Exception {
        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/listings/" + offerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$.title").value("Java collections practice"))
                .andExpect(jsonPath("$.description").value("Beginner exercises on lists and maps"))
                .andExpect(jsonPath("$.ownerId").value(ashaId));

        mockMvc.perform(get("/api/listings/by-owner/" + ashaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(offerId));
    }

    @Test
    void ownerWithNoOffersGivesEmptyListAndUnknownOwnerGives404() throws Exception {
        sendPost("/api/profiles", profileJson("Ravi", "ravi@example.test"));
        Long raviId = profileRepository.findByEmailIgnoreCase("ravi@example.test").get().getId();

        mockMvc.perform(get("/api/listings/by-owner/" + raviId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/listings/by-owner/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void putAndPatchUpdateAnOffer() throws Exception {
        sendPut("/api/listings/" + offerId, offerJson("Collections part 2", ashaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(offerId))
                .andExpect(jsonPath("$.title").value("Collections part 2"));

        sendPatch("/api/listings/" + offerId, "{\"title\": \"Maps only\", \"ownerId\": null}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Maps only"))
                .andExpect(jsonPath("$.description").value("Beginner exercises on lists and maps"))
                .andExpect(jsonPath("$.tags[0]").value("collections"))
                .andExpect(jsonPath("$.ownerId").value(ashaId));
    }

    @Test
    void offerWithUnknownOwnerGives404() throws Exception {
        sendPost("/api/listings", offerJson("No owner", 999999L)).andExpect(status().isNotFound());
        sendPut("/api/listings/" + offerId, offerJson("No owner", 999999L)).andExpect(status().isNotFound());
        sendPatch("/api/listings/" + offerId, "{\"ownerId\": 999999}").andExpect(status().isNotFound());
    }

    @Test
    void offerTagSearchIgnoresCase() throws Exception {
        mockMvc.perform(get("/api/listings/search").param("tag", "COLLECTIONS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/listings/search").param("tag", "collection"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ---------- errors for both modules ----------

    @Test
    void invalidInputGives400() throws Exception {
        sendPost("/api/profiles", "{}").andExpect(status().isBadRequest());
        sendPost("/api/profiles", "not json").andExpect(status().isBadRequest());
        sendPost("/api/profiles", profileJson("Bad", "not-an-email")).andExpect(status().isBadRequest());
        sendPost("/api/listings", "{}").andExpect(status().isBadRequest());
        sendPatch("/api/profiles/" + ashaId, "{\"name\": \"  \"}").andExpect(status().isBadRequest());
        sendPatch("/api/profiles/" + ashaId, "{\"tags\": []}").andExpect(status().isBadRequest());
        sendPatch("/api/listings/" + offerId, "{\"title\": \"\"}").andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/abc")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/search")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/listings/search").param("tag", " ")).andExpect(status().isBadRequest());
    }

    @Test
    void missingRecordGives404() throws Exception {
        mockMvc.perform(get("/api/profiles/999999")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/999999")).andExpect(status().isNotFound());
        sendPut("/api/profiles/999999", profileJson("X", "x@example.test")).andExpect(status().isNotFound());
        sendPatch("/api/profiles/999999", "{}").andExpect(status().isNotFound());
        sendPut("/api/listings/999999", offerJson("X", ashaId)).andExpect(status().isNotFound());
        sendPatch("/api/listings/999999", "{}").andExpect(status().isNotFound());
    }

    // ---------- helpers ----------

    private String profileJson(String name, String email) {
        return "{\"name\": \"" + name + "\", \"email\": \"" + email + "\", "
                + "\"bio\": \"Some bio\", \"tags\": [\"maths\"]}";
    }

    private String offerJson(String title, Long ownerId) {
        return "{\"title\": \"" + title + "\", \"description\": \"Beginner exercises on lists and maps\", "
                + "\"tags\": [\"collections\"], \"ownerId\": " + ownerId + "}";
    }

    private ResultActions sendPost(String url, String json) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions sendPut(String url, String json) throws Exception {
        return mockMvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions sendPatch(String url, String json) throws Exception {
        return mockMvc.perform(patch(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
