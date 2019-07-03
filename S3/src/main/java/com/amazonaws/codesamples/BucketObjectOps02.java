package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.transfer.TransferManager;
import com.amazonaws.services.s3.transfer.TransferManagerBuilder;
import com.amazonaws.services.s3.transfer.Upload;

import java.io.File;

public class BucketObjectOps02 {

	public static void main(String[] args) {
		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		TransferManager tm = TransferManagerBuilder.standard().withS3Client(client).build();
		String bucket = "jcgarcia-sdktest";

		try {
			System.out.println("Attempting to upload an object into the bucket '" + bucket + "' using Transfer Manager...");

			// TransferManager processes all transfers asynchronously, so this call returns immediately.
			Upload upload = tm.upload(bucket, "anotherFileObject.jpg", new File("./S3/src/main/resources/prokarma.jpg"));
			System.out.println("Object upload started.");

			// Optionally, wait for the upload to finish before continuing.
			upload.waitForCompletion();
			System.out.println("Object upload complete.");
		} catch (Exception e) {
			System.err.println("Unable to upload objects in the bucket:");
			System.err.println(e.getMessage());
		}
	}
}
