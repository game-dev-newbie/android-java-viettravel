package com.example.projectviettravel.data.remote;

import static org.junit.Assert.*;

import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.remote.dto.PaginatedResponse;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.junit.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import okhttp3.HttpUrl;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class PlaceApiContractTest {
    @Test
    public void actualBackendSampleDeserializesIntoUnchangedModels() throws Exception {
        // Snapshot fetched from the configured HTTPS backend on 2026-12-15.
        try (InputStream stream = getClass().getResourceAsStream("/fixtures/home_nature.json")) {
            assertNotNull(stream);
            PaginatedResponse<Place> response = new Gson().fromJson(
                    new InputStreamReader(stream, StandardCharsets.UTF_8),
                    new TypeToken<PaginatedResponse<Place>>() {}.getType());

            assertTrue(response.isSuccess());
            assertEquals(4, response.getData().size());
            Place first = response.getData().get(0);
            assertEquals("place_001", first.getId());
            assertEquals("Vịnh Hạ Long", first.getName());
            assertEquals("Quảng Ninh", first.getProvince());
            assertTrue(first.getCategoryIds().contains("nature"));
            assertNotNull(first.getThumbnailUrl());
            assertNotNull(first.getShortDescription());
            assertNotNull(first.getLatitude());
            assertEquals(1, response.getPagination().getPage());
            assertEquals(4, response.getPagination().getLimit());
            assertEquals(17, response.getPagination().getTotalItems());
            assertEquals(5, response.getPagination().getTotalPages());
            assertTrue(response.getPagination().isHasNextPage());
        }
    }

    @Test
    public void homeRequestOmitsUnusedFilters() {
        TravelApiService service = new Retrofit.Builder()
                .baseUrl("https://example.test/api/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(TravelApiService.class);
        HttpUrl url = service.getPlaces("nature", null, null, null, 1, 4).request().url();
        assertEquals("/api/v1/places", url.encodedPath());
        assertEquals("nature", url.queryParameter("category"));
        assertEquals("1", url.queryParameter("page"));
        assertEquals("4", url.queryParameter("limit"));
        assertEquals(3, url.querySize());
        assertNull(url.queryParameter("featured"));
        assertNull(url.queryParameter("province"));
        assertNull(url.queryParameter("search"));
    }
}
