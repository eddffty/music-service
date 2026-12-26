package ru.kirich.musicservice.web;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.kirich.musicservice.config.SecurityConfiguration;
import ru.kirich.musicservice.config.SecurityErrorHandler;
import ru.kirich.musicservice.service.ArtistService;
import ru.kirich.musicservice.service.exceptions.ArtistNotFoundException;
import ru.kirich.musicservice.web.api.ArtistRestController;
import ru.kirich.musicservice.web.api.CsrfController;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static ru.kirich.musicservice.support.ArtistFixtures.*;

@WebMvcTest({ArtistController.class, ArtistRestController.class, CsrfController.class})
@Import({SecurityConfiguration.class, SecurityErrorHandler.class})
class ArtistWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean ArtistService service;

    @Test
    void htmlUsesExpectedModelAndTemplate() throws Exception {
        when(service.allArtists()).thenReturn(List.of(artist()));
        mvc.perform(get("/artists"))
                .andExpect(status().isOk())
                .andExpect(view().name("artist-all"))
                .andExpect(model().attributeExists("artistInfos"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Acme")));
    }

    @Test
    void artistWithSlashInNicknameCanBeOpenedAndEdited() throws Exception {
        var artist = artist();
        artist.setNickname("AC/DC");
        var url = "/artists/" + artist.getId();
        when(service.allArtists()).thenReturn(List.of(artist));
        when(service.findArtist(artist.getId())).thenReturn(artist);

        mvc.perform(get("/artists"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("href=\"" + url + "\"")));
        mvc.perform(get(url).with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("AC/DC")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("href=\"" + url + "/edit\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("action=\"" + url + "/delete\"")));
        mvc.perform(get(url + "/edit").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("action=\"" + url + "\"")));
        mvc.perform(post(url).with(user("admin").roles("ADMIN")).with(csrf())
                        .param("nickname", "AC/DC").param("country", "Australia")
                        .param("listenersQuantity", "100").param("genre", "Rock"))
                .andExpect(redirectedUrl(url));
        verify(service).updateArtistById(eq(artist.getId()), any());
        mvc.perform(post(url + "/delete").with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/artists"));
        verify(service).deleteArtist(artist.getId());
    }

    @Test
    void apiUsesPageContractAndStableSort() throws Exception {
        when(service.allArtistsPaginated(any(Pageable.class)))
                .thenAnswer(call -> new PageImpl<>(List.of(response()), call.getArgument(0), 1));
        mvc.perform(get("/api/artists").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nickname").value("Acme"))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
        verify(service).allArtistsPaginated(argThat(page ->
                page.getPageSize() == 1 && page.getSort().equals(Sort.by("nickname", "id"))));
    }

    @Test
    void invalidPageStopsBeforeService() throws Exception {
        mvc.perform(get("/api/artists").param("size", "101"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void missingArtistHasJson404() throws Exception {
        when(service.artistDetailsById(response().id())).thenThrow(new ArtistNotFoundException("absent"));
        mvc.perform(get("/api/artists/{id}", response().id()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ARTIST_NOT_FOUND"));
    }

    @Test
    void negativeListenersQuantityIsRejected() throws Exception {
        mvc.perform(post("/api/artists/{id}/listeners-quantity", response().id())
                        .with(user("admin").roles("ADMIN")).with(csrf())
                        .contentType("application/json").content("-5"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void adminCreatesResourceWithLocation() throws Exception {
        when(service.addArtist(any())).thenReturn(artist());
        mvc.perform(post("/api/artists").with(user("admin").roles("ADMIN")).with(csrf())
                        .contentType("application/json").content(json()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/artists/" + response().id()))
                .andExpect(jsonPath("$.id").value(response().id().toString()));
    }

    @Test
    void invalidListenersQuantityHasFieldErrorAndDoesNotWrite() throws Exception {
        mvc.perform(post("/api/artists").with(user("admin").roles("ADMIN")).with(csrf())
                        .contentType("application/json").content(json().replace("1200", "-1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.listenersQuantity").value("Количество слушателей не может быть отрицательным"));
        verify(service, never()).addArtist(any());
    }

    @Test
    void anonymousWithCsrfStillNeedsAuthentication() throws Exception {
        mvc.perform(post("/api/artists").with(csrf())
                        .contentType("application/json").content(json()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        verifyNoInteractions(service);
    }

    @Test
    void userWithCsrfStillNeedsAdminRole() throws Exception {
        mvc.perform(post("/api/artists").with(user("reader").roles("USER")).with(csrf())
                        .contentType("application/json").content(json()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        verifyNoInteractions(service);
    }

    @Test
    void adminWithoutCsrfIsRejected() throws Exception {
        mvc.perform(post("/api/artists").with(user("admin").roles("ADMIN"))
                        .contentType("application/json").content(json()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_REJECTED"));
        verifyNoInteractions(service);
    }

    @Test
    void deleteHasNoResponseBody() throws Exception {
        mvc.perform(delete("/api/artists/{id}", response().id())
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().isNoContent()).andExpect(content().string(""));
        verify(service).deleteArtist(response().id());
    }
}
