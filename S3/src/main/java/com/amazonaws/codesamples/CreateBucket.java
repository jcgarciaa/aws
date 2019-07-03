package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.CannedAccessControlList;
import com.amazonaws.services.s3.model.CreateBucketRequest;

public class CreateBucket {

	public static void main(String[] args) {
		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		String bucket = "jcgarcia-sdktest";

		try {
			System.out.println("Attempting to create bucket '" + bucket + "'...");
			if (client.doesBucketExistV2(bucket)) {
				System.out.println("Bucket already exists.");
			} else {
				CreateBucketRequest request = new CreateBucketRequest(bucket).withCannedAcl(CannedAccessControlList.Private);
				client.createBucket(request);
				System.out.println("Success.");
			}
		} catch (Exception e) {
			System.err.println("Unable to create the bucket:");
			System.err.println(e.getMessage());
		}
	}
}
