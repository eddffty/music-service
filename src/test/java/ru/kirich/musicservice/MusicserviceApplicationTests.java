package ru.kirich.musicservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ru.kirich.musicservice.repositories.ArtistRepository;
import ru.kirich.musicservice.support.TestContainersConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ru.kirich.musicservice.support.ArtistFixtures.json;

@SpringBootTest(properties = "app.bootstrap.admin.enabled=false")
@AutoConfigureMockMvc
@Import(TestContainersConfiguration.class)
@Transactional
class MusicserviceApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired ArtistRepository artists;

    @Test
    void apiWriteIsVisibleInHtmlAndDatabase() throws Exception {
        mvc.perform(post("/api/artists").with(user("admin").roles("ADMIN")).with(csrf())
                        .contentType("application/json").content(json()))
                .andExpect(status().isCreated());

        assertThat(artists.findByNickname("Acme")).isPresent();

        mvc.perform(get("/artists"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Acme")));
    }
}
