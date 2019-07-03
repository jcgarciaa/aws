package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.DeleteBucketRequest;

public class DeleteBucket {

	public static void main(String[] args) {
		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		String bucket = "jcgarcia-sdktest";

		try {
			System.out.println("Attempting to delete bucket '" + bucket + "'...");
			if (!client.listObjects(bucket).getObjectSummaries().isEmpty()) {
				System.err.println("The bucket is not empty. Aborting operation...");
			} else {
				DeleteBucketRequest request = new DeleteBucketRequest(bucket);
				client.deleteBucket(request);
				System.out.println("Success.");
			}
		} catch (Exception e) {
			System.err.println("Unable to delete bucket:");
			System.err.println(e.getMessage());
		}
	}
}
