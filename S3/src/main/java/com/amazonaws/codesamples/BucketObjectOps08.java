package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.BucketVersioningConfiguration;
import com.amazonaws.services.s3.model.DeleteVersionRequest;
import com.amazonaws.services.s3.model.PutObjectResult;

public class BucketObjectOps08 {

	public static void main(String[] args) {
		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		String bucket = "jcgarcia-sdktest";
		String key = "aVersionedObject";

		try {
			System.out.println("Attempting to delete a single object from a versioned bucket...");

			// Check to ensure that the bucket is versioning-enabled.
			String status = client.getBucketVersioningConfiguration(bucket).getStatus();
			if (!status.equals(BucketVersioningConfiguration.ENABLED)) {
				System.out.printf("Bucket '%s' is not versioning-enabled. Aborting operation...\n", bucket);
			} else {
				PutObjectResult result = client.putObject(bucket, key, "Sample content for deletion example.");
				System.out.printf("Object '%s' added to the bucket '%s'.\n", key, bucket);

				System.out.println("Deleting versioned object previously created...");
				client.deleteVersion(new DeleteVersionRequest(bucket, key, result.getVersionId()));
				System.out.printf("Object '%s', version '%s' deleted.\n", key, result.getVersionId());
				System.out.println("Success.");
			}
		} catch (Exception e) {
			System.err.println("Unable to delete the object:");
			System.err.println(e.getMessage());
		}
	}
}
