package com.devsuperior.dsmovie.controllers;

import com.devsuperior.dsmovie.tests.TokenUtil;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.*;
import static io.restassured.matcher.RestAssuredMatchers.*;
import static org.hamcrest.Matchers.*;
import static io.restassured.http.ContentType.*;

public class MovieControllerRA {

	private String clientUsername, clientPassword, adminUsername, adminPassword;
	private String clientToken, adminToken, invalidToken;
	private Map<String, Object> postMovieInstance;

	@BeforeEach
	void setUp() throws Exception{
		baseURI = "http://localhost:8080";

		adminUsername = "maria@gmail.com";
		adminPassword = "123456";
		clientUsername = "alex@gmail.com";
		clientPassword = "123456";

		clientToken = TokenUtil.obtainAccessToken(clientUsername, clientPassword);
		adminToken = TokenUtil.obtainAccessToken(adminUsername, adminPassword);
		invalidToken = adminToken + "xpto";

		postMovieInstance = new HashMap<>();
		postMovieInstance.put("score", 5.0F);
		postMovieInstance.put("count", 3598);
		postMovieInstance.put("title", "Batman Begins");
		postMovieInstance.put("image", "https://www.themoviedb.org/t/p/w533_and_h300_bestv2/jBJWaqoSCiARWtfV0GlqHrcdidd.jpg");

	}

	@Test
	public void findAllShouldReturnOkWhenMovieNoArgumentsGiven() {

		given()
				.get("/movies")
				.then()
				.statusCode(200)
				.body("content[0].id", is(1))
				.body("content[0].score", is(4.5F))
				.body("content[0].count", is(2))
				.body("content[0].title", equalTo("The Witcher"))
				.body("content.[0].image", equalTo("https://www.themoviedb.org/t/p/w533_and_h300_bestv2/jBJWaqoSCiARWtfV0GlqHrcdidd.jpg"));

	}
	
	@Test
	public void findAllShouldReturnPagedMoviesWhenMovieTitleParamIsNotEmpty() {		
		String titleParam = "Venom: Tempo de Carnificina";

		given()
				.queryParam("title", titleParam)
			.when()
				.get("/movies")
			.then()
				.statusCode(200)
				.body("content[0].id", is(2))
				.body("content[0].score", is(3.3F))
				.body("content[0].count", is(3))
				.body("content[0].title", equalTo("Venom: Tempo de Carnificina"))
				.body("content.[0].image", equalTo("https://www.themoviedb.org/t/p/w533_and_h300_bestv2/vIgyYkXkg6NC2whRbYjBD7eb3Er.jpg"));

	}
	
	@Test
	public void findByIdShouldReturnMovieWhenIdExists() {
		Long existingId = 1L;

		given()
				.get("/movies/{id}", existingId)
				.then()
				.statusCode(200)
				.body("id", is(1))
				.body("score", is(4.5F))
				.body("count", is(2))
				.body("title", equalTo("The Witcher"))
				.body("image", equalTo("https://www.themoviedb.org/t/p/w533_and_h300_bestv2/jBJWaqoSCiARWtfV0GlqHrcdidd.jpg"));


	}
	
	@Test
	public void findByIdShouldReturnNotFoundWhenIdDoesNotExist() {	

		Long inexistentId = -1L;

		given()
				.get("/movies/{id}", inexistentId)
				.then()
				.statusCode(404);
	}
	
	@Test
	public void insertShouldReturnUnprocessableEntityWhenAdminLoggedAndBlankTitle() throws JSONException {

		postMovieInstance.put("title", "");
		JSONObject newMovieJson = new JSONObject(postMovieInstance);

		given()
				.log().all()
				.header("Authorization", "Bearer " + adminToken)
				.body(newMovieJson.toString())
				.contentType(JSON)
				.accept(JSON)
				.when()
				.post("/movies")
				.then()
				.log().all()
				.statusCode(422);
	}

	
	@Test
	public void insertShouldReturnForbiddenWhenClientLogged() throws Exception {

		JSONObject newMovieJson = new JSONObject(postMovieInstance);

		given()
				.log().all()
				.header("Authorization", "Bearer " + clientToken)
				.body(newMovieJson.toString())
				.contentType(JSON)
				.accept(JSON)
				.when()
				.post("/movies")
				.then()
				.log().all()
				.statusCode(403);

	}
	
	@Test
	public void insertShouldReturnUnauthorizedWhenInvalidToken() throws Exception {

		JSONObject newMovieJson = new JSONObject(postMovieInstance);

		given()
				.log().all()
				.header("Authorization", "Bearer " + invalidToken)
				.body(newMovieJson.toString())
				.contentType(JSON)
				.accept(JSON)
				.when()
				.post("/movies")
				.then()
				.log().all()
				.statusCode(401);
	}
}
