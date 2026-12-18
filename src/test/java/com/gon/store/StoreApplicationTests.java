package com.gon.store;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;

import com.gon.store.dto.AuthResponseDTO;
import com.gon.store.dto.LoginRequestDTO;
import com.gon.store.dto.VideoGameRequestDTO;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class StoreApplicationTests {

	@Autowired
	private RestTestClient client;

	private String obtainAdminToken() {
		AuthResponseDTO auth = client.post()
				.uri("/api/auth/login")
				.body(new LoginRequestDTO("admin", "admin123"))
				.exchange()
				.expectStatus().isOk()
				.expectBody(AuthResponseDTO.class)
				.returnResult()
				.getResponseBody();

		return auth.token();
	}

	@Test
	@DirtiesContext
	void shouldSaveANewVideoGame() {
		String token = obtainAdminToken();
		VideoGameRequestDTO newVideoGame = new VideoGameRequestDTO(
				"Hades II",
				"PC",
				"Roguelike",
				new BigDecimal("29.99"),
				15,
				LocalDate.parse("2024-05-06"),
				12L
		);

		URI locationOfNewVideoGame = client.post()
				.uri("/api/videogame")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.body(newVideoGame)
				.exchange()
				.expectStatus().isCreated()
				.expectHeader().exists(HttpHeaders.LOCATION)
				.expectBody()
				.returnResult()
				.getResponseHeaders()
				.getLocation();

		client.get()
				.uri(locationOfNewVideoGame)
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.title").isEqualTo("Hades II")
				.jsonPath("$.platform").isEqualTo("PC");
	}

	@Test
	void shouldRejectCreateWithoutToken() {
		VideoGameRequestDTO newVideoGame = new VideoGameRequestDTO(
				"Hades II",
				"PC",
				"Roguelike",
				new BigDecimal("29.99"),
				15,
				LocalDate.parse("2024-05-06"),
				12L
		);

		client.post()
				.uri("/api/videogame")
				.body(newVideoGame)
				.exchange()
				.expectStatus().isForbidden();
	}

	@Test
	void shouldSaveAWrongVideoGame() {
		String token = obtainAdminToken();

		VideoGameRequestDTO missingPriceGame = new VideoGameRequestDTO(
				"Albion Online",
				"PC",
				"MMORPG",
				null,
				0,
				LocalDate.parse("2012-08-12"),
				1L
		);

		client.post()
				.uri("/api/videogame")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.body(missingPriceGame)
				.exchange()
				.expectStatus().isBadRequest()
				.expectHeader().doesNotExist(HttpHeaders.LOCATION);

		VideoGameRequestDTO negativeStockGame = new VideoGameRequestDTO(
				"Albion Online",
				"PC",
				"MMORPG",
				new BigDecimal("19.99"),
				-1,
				LocalDate.parse("2012-08-12"),
				1L
		);

		client.post()
				.uri("/api/videogame")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.body(negativeStockGame)
				.exchange()
				.expectStatus().isBadRequest()
				.expectHeader().doesNotExist(HttpHeaders.LOCATION);
	}

	@Test
	void shouldReturnAVideoGame() {
		client.get()
				.uri("/api/videogame/{id}", 1)
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.title").isEqualTo("The Legend of Zelda: Tears of the Kingdom")
				.jsonPath("$.platform").isEqualTo("Nintendo Switch");
	}

	@Test
	void shouldReturnAVideoGameWhenIsNotSaved() {
		client.get()
				.uri("/api/videogame/{id}", 999)
				.exchange()
				.expectStatus().isNotFound();
	}

	@Test
	void shouldReturnAllVideoGames() {
		client.get()
				.uri("/api/videogame")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.content.length()").isEqualTo(50)
				.jsonPath("$.page.totalElements").isEqualTo(60);
	}

	@Test
	void shouldReturnVideoGamesByPlatform() {
		client.get()
				.uri("/api/videogame/platform/{platform}", "PC")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.page.totalElements").isEqualTo(19);
	}

	@Test
	@DirtiesContext
	void shouldUpdateAnExistingVideoGame() {
		String token = obtainAdminToken();
		VideoGameRequestDTO updatedGame = new VideoGameRequestDTO(
				"Hollow Knight",
				"PC",
				"Metroidvania",
				new BigDecimal("5.00"),
				50,
				LocalDate.parse("2017-02-24"),
				4L
		);

		client.put()
				.uri("/api/videogame/{id}", 10)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.body(updatedGame)
				.exchange()
				.expectStatus().isNoContent();

		client.get()
				.uri("/api/videogame/{id}", 10)
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.price").isEqualTo(5.0);
	}

	@Test
	@DirtiesContext
	void shouldDeleteAnExistingVideoGame() {
		String token = obtainAdminToken();

		client.delete()
				.uri("/api/videogame/{id}", 9)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.exchange()
				.expectStatus().isNoContent();

		client.get()
				.uri("/api/videogame/{id}", 9)
				.exchange()
				.expectStatus().isNotFound();
	}

	@Test
	void shouldReturnAListPriceBetween() {
		client.get()
				.uri(uriBuilder -> uriBuilder
						.path("/api/videogame/price")
						.queryParam("minPrice", "9.00")
						.queryParam("maxPrice", "10.00")
						.build())
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.page.totalElements").isEqualTo(3);
	}

	@Test
	void shouldReturnOutOfStockVideoGames() {
		client.get()
				.uri("/api/videogame/out-of-stock")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.page.totalElements").isEqualTo(6);
	}
}
