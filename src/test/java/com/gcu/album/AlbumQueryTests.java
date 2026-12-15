package com.gcu.album;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gcu.user.User;
import com.gcu.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

// 25 albums: 22 fillers by Black Sabbath, plus Back in Black (3 tracks) and Let There Be Rock (2 tracks)
// by AC/DC, and Empty Album (no tracks) by Black Sabbath
@SpringBootTest
@AutoConfigureMockMvc
class AlbumQueryTests
{
    @Autowired MockMvc mvc;
    @Autowired AlbumRepository albums;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired JdbcTemplate jdbc;

    private int nextTrackId;

    @BeforeEach
    void seed()
    {
        users.deleteAll();
        saveUser("admin", "password", "ADMIN");
        saveUser("bob", "bobpass", "USER");

        jdbc.update("delete from \"Track\"");
        jdbc.update("delete from \"Artist\"");
        albums.deleteAll();

        jdbc.update("insert into \"Artist\" (\"ArtistId\", \"Name\") values (1, 'AC/DC')");
        jdbc.update("insert into \"Artist\" (\"ArtistId\", \"Name\") values (2, 'Black Sabbath')");

        for (int i = 1; i <= 22; i++)
        {
            saveAlbum(String.format("Filler %02d", i), 2);
        }
        addTracks(saveAlbum("Back in Black", 1), 3);
        addTracks(saveAlbum("Let There Be Rock", 1), 2);
        saveAlbum("Empty Album", 2);
        nextTrackId = 0;
    }

    private void saveUser(String name, String pw, String role)
    {
        User u = new User();
        u.setUsername(name);
        u.setPassword(encoder.encode(pw));
        u.setRole(role);
        u.setEnabled(true);
        u.setPasswordChangeRequired(false);
        users.save(u);
    }

    private Album saveAlbum(String title, int artistId)
    {
        Album album = new Album();
        album.setTitle(title);
        album.setArtistId(artistId);
        return albums.save(album);
    }

    private void addTracks(Album album, int count)
    {
        for (int i = 0; i < count; i++)
        {
            jdbc.update("insert into \"Track\" (\"TrackId\", \"AlbumId\") values (?, ?)", ++nextTrackId, album.getAlbumId());
        }
    }

    private MockHttpServletRequestBuilder asUser(String url)
    {
        return get(url).with(httpBasic("bob", "bobpass"));
    }

    // paging

    @Test
    void albumListIsOnePageWithTheFullTotal() throws Exception
    {
        mvc.perform(asUser("/api/albums?page=0&size=10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(10))
            .andExpect(jsonPath("$.totalElements").value(25))
            .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void albumListDefaultsToTwenty() throws Exception
    {
        mvc.perform(asUser("/api/albums"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(20))
            .andExpect(jsonPath("$.totalElements").value(25));
    }

    @Test
    void lastPageHoldsTheRemainder() throws Exception
    {
        mvc.perform(asUser("/api/albums?page=2&size=10"))
            .andExpect(jsonPath("$.number").value(2))
            .andExpect(jsonPath("$.content.length()").value(5));
    }

    @Test
    void sortChangesTheOrder() throws Exception
    {
        mvc.perform(asUser("/api/albums?size=5&sort=title"))
            .andExpect(jsonPath("$.content[0].title").value("Back in Black"));
        mvc.perform(asUser("/api/albums?size=5&sort=title,desc"))
            .andExpect(jsonPath("$.content[0].title").value("Let There Be Rock"));
    }

    @Test
    void albumListStillUsesTheCrudShape() throws Exception
    {
        mvc.perform(asUser("/api/albums?size=1"))
            .andExpect(jsonPath("$.content[0].artistId").exists())
            .andExpect(jsonPath("$.content[0].artistName").doesNotExist());
    }

    // title filter

    @Test
    void titleFilterKeepsMatchesIgnoringCase() throws Exception
    {
        mvc.perform(asUser("/api/albums?title=IN BLACK"))
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].title").value("Back in Black"));
    }

    @Test
    void titleFilterTotalIsTheMatchCount() throws Exception
    {
        mvc.perform(asUser("/api/albums?title=filler&size=10"))
            .andExpect(jsonPath("$.content.length()").value(10))
            .andExpect(jsonPath("$.totalElements").value(22));
    }

    @Test
    void titleFilterWithNoMatchIsAnEmptyPage() throws Exception
    {
        mvc.perform(asUser("/api/albums?title=zzzz"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(0))
            .andExpect(jsonPath("$.totalElements").value(0));
    }

    // summaries, the join and the aggregate

    @Test
    void summariesShowArtistNameAndTrackCount() throws Exception
    {
        mvc.perform(asUser("/api/albums/summaries?artistName=ac/dc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(2))
            .andExpect(jsonPath("$.content[0].title").value("Back in Black"))
            .andExpect(jsonPath("$.content[0].artistName").value("AC/DC"))
            .andExpect(jsonPath("$.content[0].trackCount").value(3))
            .andExpect(jsonPath("$.content[1].title").value("Let There Be Rock"))
            .andExpect(jsonPath("$.content[1].trackCount").value(2))
            .andExpect(jsonPath("$.content[0].artistId").doesNotExist());
    }

    @Test
    void summariesAreOneRowPerAlbumNotPerTrack() throws Exception
    {
        // five tracks across two albums, the total is still two
        mvc.perform(asUser("/api/albums/summaries?artistName=ac/dc"))
            .andExpect(jsonPath("$.content.length()").value(2))
            .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void albumWithNoTracksStillAppearsWithZero() throws Exception
    {
        mvc.perform(asUser("/api/albums/summaries?title=empty album"))
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].artistName").value("Black Sabbath"))
            .andExpect(jsonPath("$.content[0].trackCount").value(0));
    }

    @Test
    void summariesArePaged() throws Exception
    {
        mvc.perform(asUser("/api/albums/summaries?page=0&size=10"))
            .andExpect(jsonPath("$.content.length()").value(10))
            .andExpect(jsonPath("$.totalElements").value(25));
        mvc.perform(asUser("/api/albums/summaries"))
            .andExpect(jsonPath("$.content.length()").value(20));
    }

    @Test
    void summariesWithNoArtistMatchAreAnEmptyPage() throws Exception
    {
        mvc.perform(asUser("/api/albums/summaries?artistName=nobody"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(0))
            .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void artistAndTitleFiltersCombine() throws Exception
    {
        mvc.perform(asUser("/api/albums/summaries?artistName=ac/dc&title=rock"))
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].title").value("Let There Be Rock"));
    }

    // security

    @Test
    void anonymousCannotGetSummaries() throws Exception
    {
        mvc.perform(get("/api/albums/summaries")).andExpect(status().isUnauthorized());
    }

    @Test
    void userCanGetSummaries() throws Exception
    {
        mvc.perform(asUser("/api/albums/summaries")).andExpect(status().isOk());
    }

    @Test
    void userStillCannotCreateAnAlbum() throws Exception
    {
        mvc.perform(post("/api/albums").with(httpBasic("bob", "bobpass"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Nope\",\"artistId\":1}"))
            .andExpect(status().isForbidden());
        assertEquals(25, albums.count());
    }

    @Test
    void adminCanStillCreateAnAlbumWithTheCrudDto() throws Exception
    {
        mvc.perform(post("/api/albums").with(httpBasic("admin", "password"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"New One\",\"artistId\":1}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.artistId").value(1));
        assertEquals(26, albums.count());
    }

    @Test
    void thereIsNoArtistOrTrackApi() throws Exception
    {
        mvc.perform(get("/api/artists").with(httpBasic("admin", "password"))).andExpect(status().isNotFound());
        mvc.perform(get("/api/tracks").with(httpBasic("admin", "password"))).andExpect(status().isNotFound());
    }
}
