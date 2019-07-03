package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.CopyObjectRequest;

public class BucketObjectOps04 {

	public static void main(String[] args) {
		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		String bucket = "jcgarcia-sdktest";
		String source = "aFileObject.jpg";
		String destination = "aFileObjectCopy.jpg";

		try {
			// For Amazon S3 objects smaller than 5 GB, use the single-operation copy
			System.out.println("Attempting to copy an object within the bucket '" + bucket + "' in a single operation...");
			CopyObjectRequest request = new CopyObjectRequest(bucket, source, bucket, destination);
			client.copyObject(request);
			System.out.println("Success.");
		} catch (Exception e) {
			System.err.println("Unable to copy objects within the bucket:");
			System.err.println(e.getMessage());
		}
	}
}
