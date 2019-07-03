package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.DeleteObjectRequest;

public class BucketObjectOps07 {

	public static void main(String[] args) {
		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		String bucket = "jcgarcia-sdktest";
		String destination = "aBigFileObjectCopy.jpg";

		try {
			System.out.println("Attempting to delete a single object from a non-versioned bucket...");
			DeleteObjectRequest request = new DeleteObjectRequest(bucket, destination);
			client.deleteObject(request);
			System.out.println("Success.");
		} catch (Exception e) {
			System.err.println("Unable to delete the object:");
			System.err.println(e.getMessage());
		}
	}
}
