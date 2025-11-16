package testcases;
import pojo.Product;
import routes.Routes;
import utils.ConfigReader;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import payloads.Payload;

import org.testng.annotations.Test;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.*;


import java.util.List;



public class ProductTests extends BaseClass{

	
	// 1). test to retrieve all products.
	@Test
	public void testGetAllProducts() {
		
		given()
		.when()
			.get(Routes.GET_ALL_PRODUCTS)
		.then()
			.statusCode(200)
			.body("size()",greaterThan(0));
			
		
	}
	
	
	// 2). Get a singel Product by id.
	
	@Test
	public void testGetSingelProductById() {
		
		int productId=configReader.getIntProperty("productId");
		
		given()
			.pathParam("id", productId)
		.when()
			.get(Routes.GET_PRODUCT_BY_ID)
		.then()
			.statusCode(200)
			.log().body();
		
	}
	
	
	// 3) Test to retrive a limites number of product
	
	@Test
	public void testGatLimitedProducts() {
		
		
		given()
			.pathParam("limit", 3)
		.when()
			.get(Routes.GET_PRODUCTS_WITH_LIMIT)
		.then()
			.statusCode(200)
			.log().body()
			.body("size()", equalTo(3));
	}
	
	
	
	// 4). Get Products in sorted in descending order
	
	@Test
	public void testgetSortedDescendingProducts() {
		
		Response response=given()
			.pathParam("order", "desc")
		.when()
			.get(Routes.GET_PRODUCTS_SORTED)
		.then()
			.statusCode(200)
			.extract().response();
		
		
		List<Integer> productId=response.jsonPath().getList("id",Integer.class);
		assertThat(isSortedDescending(productId),is(true));
	}
	
	// 5). Get Products in sorted in ascending order
	
	@Test
	public void testgetSortedAsendingProducts() {
		
		Response response=given()
			.pathParam("order", "asec")
		.when()
			.get(Routes.GET_PRODUCTS_SORTED)
		.then()
			.statusCode(200)
			.extract().response();
		
		
		List<Integer> productId=response.jsonPath().getList("id",Integer.class);
		assertThat(isSortedAsending(productId),is(true));
	}
	
	
	//6). Get All Categories
	@Test
	public void testGetAllCategoriesProduct() {
		
		
		given()
		.when()
			.get(Routes.GET_ALL_CATEGORIES)
		.then()
			.statusCode(200)
			.body("size()",greaterThan(0));
		
	}
	
	//7). Get Product for particluar Categoris
	
	@Test
	public void testGetProductsBycategories() {
		
		given()
			.pathParam("category", "electronics")
		.when()
			.get(Routes.GET_PRODUCT_BY_CATEGORIE)
		.then()
			.statusCode(200)
			.body("size()", greaterThan(0))
			.body("category", everyItem(notNullValue()))
			.body("category", everyItem(equalTo("electronics")))
			.log().body();
	}
	
	// 8). Add New Product
	
	@Test
	public void testAddNewProduct() {
		
	 Product newProduct=Payload.productPayload();
		 
		int productId=given()
			.contentType(ContentType.JSON)
			.body(newProduct)
		.when()
			.post(Routes.CREATE_PRODUCT)
		.then()
			.statusCode(201)
			.body("id", notNullValue())
			.body("title", equalTo(newProduct.getTitle()))
			.log().body()
			.extract().response().jsonPath().getInt("id");
	}
	
	
	// 9). Update the product
	
	@Test
	public void testUpdateProduct() {
		
	int productId=configReader.getIntProperty("productId");
	Product updatedProduct=Payload.productPayload();

		
		given()
			.contentType(ContentType.JSON)
			.body(updatedProduct)
			.pathParam("id", productId)
		.when()
			.put(Routes.UPDATE_PRODUCT)
		.then()
			.statusCode(200)
			.body("title",equalTo(updatedProduct.getTitle()))
			.log().body();
		
	}
	
	
	// 10). Delete Product
	
	@Test
	public void testDeleteProduct() {
		
		int productId=configReader.getIntProperty("productId");

			
			given()
				.pathParam("id", productId)
			.when()
				.delete(Routes.DELETE_PRODUCT)
			.then()
				.statusCode(200)
				.log().body();
			
		}
	
}
