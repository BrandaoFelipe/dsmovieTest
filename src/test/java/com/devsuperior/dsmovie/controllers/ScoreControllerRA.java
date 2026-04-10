package com.devsuperior.dsmovie.controllers;

import com.devsuperior.dsmovie.tests.TokenUtil;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.baseURI;
import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public class ScoreControllerRA {

	private String adminUsername, adminPassword;
	private String adminToken;
	private Map<String, Object> postScoreInstance;

	@BeforeEach
	void setUp() throws Exception{
		baseURI = "http://localhost:8080";

		adminUsername = "maria@gmail.com";
		adminPassword = "123456";

		adminToken = TokenUtil.obtainAccessToken(adminUsername, adminPassword);

		postScoreInstance = new HashMap<>();
		postScoreInstance.put("movieId", 9999);
		postScoreInstance.put("score", 5.0F);
	}
	
	@Test
	public void saveScoreShouldReturnNotFoundWhenMovieIdDoesNotExist() throws Exception {
		JSONObject newMovieJson = new JSONObject(postScoreInstance);

		given()
				.log().all()
				.header("Authorization", "Bearer " + adminToken)
				.body(newMovieJson.toString())
				.contentType(JSON)
				.accept(JSON)
				.when()
				.put("/scores")
				.then()
				.log().all()
				.statusCode(404);
	}
	
	@Test
	public void saveScoreShouldReturnUnprocessableEntityWhenMissingMovieId() throws Exception {
		postScoreInstance.put("movieId", null);
		JSONObject newMovieJson = new JSONObject(postScoreInstance);

		given()
				.log().all()
				.header("Authorization", "Bearer " + adminToken)
				.body(newMovieJson.toString())
				.contentType(JSON)
				.accept(JSON)
				.when()
				.put("/scores")
				.then()
				.log().all()
				.statusCode(422);
	}
	
	@Test
	public void saveScoreShouldReturnUnprocessableEntityWhenScoreIsLessThanZero() throws Exception {
		postScoreInstance.put("score", -1.0);
		JSONObject newMovieJson = new JSONObject(postScoreInstance);

		given()
				.log().all()
				.header("Authorization", "Bearer " + adminToken)
				.body(newMovieJson.toString())
				.contentType(JSON)
				.accept(JSON)
				.when()
				.put("/scores")
				.then()
				.log().all()
				.statusCode(422);
	}
}
