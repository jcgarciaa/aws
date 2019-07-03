package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.BucketVersioningConfiguration;
import com.amazonaws.services.s3.model.DeleteObjectsRequest;
import com.amazonaws.services.s3.model.DeleteObjectsRequest.KeyVersion;
import com.amazonaws.services.s3.model.DeleteObjectsResult;
import com.amazonaws.services.s3.model.DeleteObjectsResult.DeletedObject;
import com.amazonaws.services.s3.model.PutObjectResult;

import java.util.ArrayList;
import java.util.List;

public class BucketObjectOps10 {
	private static AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
	private static String bucket = "jcgarcia-sdktest";

	public static void main(String[] args) {
		try {
			System.out.println("Attempting to delete multiple objects from a versioned bucket...");

			// Check to ensure that the bucket is versioning-enabled.
			String status = client.getBucketVersioningConfiguration(bucket).getStatus();
			if (!status.equals(BucketVersioningConfiguration.ENABLED)) {
				System.out.printf("Bucket '%s' is not versioning-enabled. Aborting operation...\n", bucket);
			} else {
				// Upload and delete sample objects using specific object versions.
				uploadAndDeleteObjectsWithVersions();

				// Upload and delete sample objects without specifying version IDs.
				// Amazon S3 creates a delete marker for each object rather than deleting specific versions.
				DeleteObjectsResult result = uploadAndDeleteObjectsWithoutVersions();

				// Remove the delete markers placed on objects in the non-versioned create/delete method.
				removeDeleteMarkers(result);
				System.out.println("Success.");
			}
		} catch (Exception e) {
			System.err.println("Unable to delete the objects:");
			System.err.println(e.getMessage());
		}
	}

	private static void uploadAndDeleteObjectsWithVersions() {
		List<KeyVersion> keys = new ArrayList<>();
		PutObjectResult result;
		String key;

		System.out.println("\nUploading and deleting objects with versions specified:");
		System.out.println("Uploading three sample objects...");
		for (int i = 0; i < 3; i++) {
			key = "tempVersionedObject" + i;
			result = client.putObject(bucket, key, "Object number " + i + " to be deleted.");
			keys.add(new KeyVersion(key, result.getVersionId()));
		}

		System.out.println("Deleting objects previously created...");
		DeleteObjectsRequest deleteRequest = new DeleteObjectsRequest(bucket).withKeys(keys).withQuiet(false);
		DeleteObjectsResult deleteResult = client.deleteObjects(deleteRequest);
		System.out.println("Objects deleted:");
		System.out.println("Key\t\t\t\t\t\tVersion ID");
		System.out.println("--------------------------------------------------------------");
		deleteResult.getDeletedObjects().forEach(obj -> System.out.println(String.format("%1$-24s", obj.getKey()) + obj.getVersionId()));
	}

	private static DeleteObjectsResult uploadAndDeleteObjectsWithoutVersions() {
		List<KeyVersion> keys = new ArrayList<>();
		String key;

		System.out.println("\nUploading and deleting objects without versions specified:");
		System.out.println("Uploading three sample objects...");
		for (int i = 0; i < 3; i++) {
			key = "tempObject" + i;
			client.putObject(bucket, key, "Object number " + i + " to be deleted.");
			keys.add(new KeyVersion(key));
		}

		System.out.println("Deleting objects previously created...");
		DeleteObjectsRequest request = new DeleteObjectsRequest(bucket).withKeys(keys).withQuiet(false);
		DeleteObjectsResult result = client.deleteObjects(request);
		System.out.println("Objects marked for deletion: " + result.getDeletedObjects().size());
		result.getDeletedObjects().forEach(obj -> System.out.println("- " + obj.getKey()));

		return result;
	}

	private static void removeDeleteMarkers(DeleteObjectsResult result) {
		List<KeyVersion> keys = new ArrayList<>();
		String key;

		System.out.println("\nRemoving delete markers from objects deleted without versions specified...");
		for (DeletedObject obj : result.getDeletedObjects()) {
			keys.add(new KeyVersion(obj.getKey(), obj.getDeleteMarkerVersionId()));
		}
		DeleteObjectsRequest deleteRequest = new DeleteObjectsRequest(bucket).withKeys(keys).withQuiet(false);
		DeleteObjectsResult deleteResult = client.deleteObjects(deleteRequest);
		System.out.println(deleteResult.getDeletedObjects().size() + " delete markers successfully deleted.\n");
	}
}
