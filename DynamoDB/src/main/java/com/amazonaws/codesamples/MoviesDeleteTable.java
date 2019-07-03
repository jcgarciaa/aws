package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Table;

public class MoviesDeleteTable {

	public static void main(String[] args) {
		AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		DynamoDB dynamoDB = new DynamoDB(client);
		Table table = dynamoDB.getTable("Movies");

		try {
			System.out.println("Attempting to delete table; please wait...");
			table.delete();
			table.waitForDelete();
			System.out.print("Success.");
		} catch (Exception e) {
			System.err.println("Unable to delete table: ");
			System.err.println(e.getMessage());
		}
	}
}