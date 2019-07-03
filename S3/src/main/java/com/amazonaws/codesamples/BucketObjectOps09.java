package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.*;
import com.amazonaws.services.s3.model.DeleteObjectsRequest.KeyVersion;

import java.util.ArrayList;
import java.util.List;

public class BucketObjectOps09 {

	public static void main(String[] args) {
		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		String bucket = "jcgarcia-sdktest";

		try {
			System.out.println("Attempting to delete multiple objects from a non-versioned bucket...");
			List<KeyVersion> keys = new ArrayList<>();
			String key;

			System.out.println("Uploading three sample objects...");
			for (int i = 0; i < 3; i++) {
				key = "tempObject" + i;
				client.putObject(bucket, key, "Object number " + i + " to be deleted.");
				keys.add(new KeyVersion(key));
			}

			System.out.println("Deleting objects previously created...");
			DeleteObjectsRequest request = new DeleteObjectsRequest(bucket).withKeys(keys).withQuiet(false);
			DeleteObjectsResult result = client.deleteObjects(request);
			System.out.println("Objects deleted:");
			result.getDeletedObjects().forEach(obj -> System.out.println("- " + obj.getKey()));
			System.out.println("Success.");
		} catch (Exception e) {
			System.err.println("Unable to delete the objects:");
			System.err.println(e.getMessage());
		}
	}
}
