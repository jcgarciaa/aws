package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.ItemCollection;
import com.amazonaws.services.dynamodbv2.document.QueryOutcome;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.document.spec.QuerySpec;

import java.util.HashMap;

public class MoviesQuery {

	public static void main(String[] args) {
		AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		DynamoDB dynamoDB = new DynamoDB(client);
		Table table = dynamoDB.getTable("Movies");
		ItemCollection<QueryOutcome> items;

		HashMap<String, String> nameMap = new HashMap<>();
		nameMap.put("#yr", "year");

		HashMap<String, Object> valueMap = new HashMap<>();
		valueMap.put(":yyyy", 1985);

		QuerySpec querySpec = new QuerySpec().withKeyConditionExpression("#yr = :yyyy")
				.withNameMap(nameMap)
				.withValueMap(valueMap);

		try {
			System.out.println("Movies from 1985");
			items = table.query(querySpec);
			items.forEach(item -> System.out.println(item.getNumber("year") + ": " + item.getString("title")));
		} catch (Exception e) {
			System.err.println("Unable to query movies from 1985");
			System.err.println(e.getMessage());
		}

		valueMap.put(":yyyy", 1992);
		valueMap.put(":letter1", "A");
		valueMap.put(":letter2", "L");

		querySpec.withProjectionExpression("#yr, title, info.genres, info.actors[0]")
				.withKeyConditionExpression("#yr = :yyyy and title between :letter1 and :letter2")
				.withNameMap(nameMap)
				.withValueMap(valueMap);

		try {
			System.out.println("Movies from 1992 - titles A-L, with genres and lead actor");
			items = table.query(querySpec);
			items.forEach(item -> System.out.println(item.getNumber("year") + ": " + item.getString("title") + " " + item.getMap("info")));
		} catch (Exception e) {
			System.err.println("Unable to query movies from 1992:");
			System.err.println(e.getMessage());
		}
	}
}