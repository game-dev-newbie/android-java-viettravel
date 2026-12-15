package com.example.projectviettravel.data.repository;

import static org.junit.Assert.*;

import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.remote.dto.PaginatedResponse;
import com.example.projectviettravel.data.remote.dto.Pagination;
import com.example.projectviettravel.support.ControllablePlacesService;
import com.google.gson.JsonSyntaxException;

import org.junit.Before;
import org.junit.Test;

import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class PlaceRepositoryTest {
    private ControllablePlacesService service;
    private PlaceRepository repository;
    private RecordingCallback callback;

    @Before
    public void setUp() {
        service = new ControllablePlacesService();
        repository = new PlaceRepository(service);
        callback = new RecordingCallback();
    }

    @Test
    public void successfulPlacesAndPaginationAreDelivered() {
        request(null);
        Place place = new Place();
        Pagination pagination = new Pagination();
        pagination.setPage(1);
        pagination.setTotalPages(5);
        PaginatedResponse<Place> response = body(Collections.singletonList(place));
        response.setPagination(pagination);

        service.calls.get(0).respond(Response.success(response));

        assertEquals(1, callback.successes);
        assertEquals(0, callback.errors);
        assertSame(place, callback.places.get(0));
        assertSame(pagination, callback.pagination);
    }

    @Test
    public void emptyListIsSuccessAndNotError() {
        request(null);
        service.calls.get(0).respond(Response.success(body(Collections.emptyList())));
        assertEquals(1, callback.successes);
        assertTrue(callback.places.isEmpty());
        assertEquals(0, callback.errors);
    }

    @Test
    public void nullBodyIsError() {
        request(null);
        service.calls.get(0).respond(Response.success(null));
        assertErrorContains("không trả về nội dung");
    }

    @Test
    public void nullDataIsError() {
        request(null);
        service.calls.get(0).respond(Response.success(body(null)));
        assertErrorContains("không hợp lệ");
    }

    @Test
    public void nullPlaceCannotReachAdapter() {
        request(null);
        service.calls.get(0).respond(Response.success(
                body(Arrays.asList(new Place(), null))));
        assertErrorContains("không hợp lệ");
    }

    @Test
    public void rejectedEnvelopeKeepsUsefulServerMessage() {
        request(null);
        PaginatedResponse<Place> body = body(Collections.emptyList());
        body.setSuccess(false);
        body.setMessage("  Danh mục không tồn tại  ");
        service.calls.get(0).respond(Response.success(body));
        assertEquals("Danh mục không tồn tại", callback.message);
        assertEquals(0, callback.successes);
    }

    @Test
    public void rejectedEnvelopeHasFallbackWhenMessageIsBlank() {
        request(null);
        PaginatedResponse<Place> body = body(Collections.emptyList());
        body.setSuccess(false);
        body.setMessage(" ");
        service.calls.get(0).respond(Response.success(body));
        assertErrorContains("chưa thể xử lý");
    }

    @Test
    public void httpClientErrorIsNotEmpty() {
        request(null);
        service.calls.get(0).respond(httpError(404));
        assertErrorContains("HTTP 404");
    }

    @Test
    public void httpServerErrorIsNotEmpty() {
        request(null);
        service.calls.get(0).respond(httpError(503));
        assertErrorContains("Máy chủ đang gặp sự cố");
        assertTrue(callback.message.contains("HTTP 503"));
    }

    @Test
    public void connectionFailureIsActionableAndDoesNotExposeRawException() {
        request(null);
        service.calls.get(0).fail(new UnknownHostException("internal DNS details"));
        assertErrorContains("kiểm tra Internet");
        assertFalse(callback.message.contains("internal DNS"));
    }

    @Test
    public void timeoutHasItsOwnMessage() {
        request(null);
        service.calls.get(0).fail(new SocketTimeoutException("read timed out"));
        assertErrorContains("phản hồi quá lâu");
    }

    @Test
    public void malformedJsonIsNotAnEmptyResult() {
        request(null);
        service.calls.get(0).fail(new JsonSyntaxException("bad json"));
        assertErrorContains("Không thể đọc dữ liệu");
    }

    @Test
    public void canceledFailureIsSilent() {
        Call<PaginatedResponse<Place>> call = request(null);
        call.cancel();
        service.calls.get(0).fail(new java.io.IOException("Canceled"));
        assertEquals(0, callback.errors);
        assertEquals(0, callback.successes);
    }

    @Test
    public void canceledResponseIsSilent() {
        Call<PaginatedResponse<Place>> call = request(null);
        call.cancel();
        service.calls.get(0).respond(Response.success(body(Collections.emptyList())));
        assertEquals(0, callback.errors);
        assertEquals(0, callback.successes);
    }

    @Test
    public void featuredOffIsOmittedAndTrueIsPreserved() {
        request(false);
        request(true);
        assertNull(service.calls.get(0).featured);
        assertEquals(Boolean.TRUE, service.calls.get(1).featured);
        assertNull(service.calls.get(0).province);
        assertNull(service.calls.get(0).search);
        assertEquals(Integer.valueOf(1), service.calls.get(0).page);
        assertEquals(Integer.valueOf(4), service.calls.get(0).limit);
    }

    private Call<PaginatedResponse<Place>> request(Boolean featured) {
        return repository.getPlaces("nature", null, null, featured, 1, 4, callback);
    }

    private void assertErrorContains(String part) {
        assertEquals(0, callback.successes);
        assertEquals(1, callback.errors);
        assertNotNull(callback.message);
        assertTrue(callback.message, callback.message.contains(part));
    }

    private static PaginatedResponse<Place> body(List<Place> places) {
        PaginatedResponse<Place> body = new PaginatedResponse<>();
        body.setSuccess(true);
        body.setData(places);
        return body;
    }

    private static Response<PaginatedResponse<Place>> httpError(int code) {
        return Response.error(code, ResponseBody.create(
                MediaType.parse("application/json"), "{\"message\":\"failure\"}"));
    }

    private static final class RecordingCallback implements PlaceRepository.PlacesCallback {
        int successes;
        int errors;
        List<Place> places;
        Pagination pagination;
        String message;

        @Override
        public void onSuccess(List<Place> places, Pagination pagination) {
            successes++;
            this.places = places;
            this.pagination = pagination;
        }

        @Override
        public void onError(String message) {
            errors++;
            this.message = message;
        }
    }
}
