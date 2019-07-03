package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.ListVersionsRequest;
import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.VersionListing;

public class EmptyBucket {

	public static void main(String[] args) {
		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		String bucket = "jcgarcia-sdktest";

		try {
			// Delete all objects from the bucket. This is sufficient for unversioned buckets.
			// For versioned buckets, when you attempt to delete objects, Amazon S3 inserts delete markers for all objects, but doesn't delete the object versions.
			// To delete objects from versioned buckets, delete all of the object versions before deleting the bucket.
			System.out.println("Attempting to empty bucket '" + bucket + "'...");
			System.out.println("Deleting all objects from the bucket...");
			ObjectListing objects = client.listObjects(bucket);

			while (true) {
				objects.getObjectSummaries().forEach(item -> client.deleteObject(bucket, item.getKey()));

				// If the bucket contains many objects, the listObjects() call might not return all of the objects in the first listing.
				// Check to see whether the listing was truncated. If so, retrieve the next page of objects and delete them.
				if (objects.isTruncated()) {
					objects = client.listNextBatchOfObjects(objects);
				} else {
					break;
				}
			}

			// Delete all object versions (required for versioned buckets).
			System.out.println("Deleting all object versions from the bucket...");
			VersionListing versions = client.listVersions(new ListVersionsRequest().withBucketName(bucket));

			while (true) {
				versions.getVersionSummaries().forEach(version -> client.deleteVersion(bucket, version.getKey(), version.getVersionId()));
				if (versions.isTruncated()) {
					versions = client.listNextBatchOfVersions(versions);
				} else {
					break;
				}
			}
			System.out.println("Success.");
		} catch (Exception e) {
			System.err.println("Unable to empty the bucket:");
			System.err.println(e.getMessage());
		}
	}
}
