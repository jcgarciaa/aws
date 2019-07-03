package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;

import java.io.File;

public class BucketObjectOps01 {

	public static void main(String[] args) {
		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		String bucket = "jcgarcia-sdktest";

		try {
			System.out.println("Attempting to upload objects into the bucket '" + bucket + "' in a single operation...");

			System.out.println("Uploading a text string as a new object...");
			client.putObject(bucket, "aStringObject.txt", "Uploaded String Object");

			System.out.println("Uploading a file as a new object with ContentType and title specified...");
			PutObjectRequest request = new PutObjectRequest(bucket, "aFileObject.jpg", new File("./S3/src/main/resources/prokarma.jpg"));
			ObjectMetadata metadata = new ObjectMetadata();
			metadata.setContentType("image/jpg");
			metadata.addUserMetadata("x-amz-meta-title", "ProKarma logo"); // When you upload objects using the REST API, the optional user-defined metadata names must begin with "x-amz-meta-" to distinguish them from other HTTP headers
			request.setMetadata(metadata);

			client.putObject(request);
			System.out.println("Success.");
		} catch (Exception e) {
			System.err.println("Unable to upload objects in the bucket:");
			System.err.println(e.getMessage());
		}
	}
}
