package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.*;

import java.text.DateFormat;
import java.util.List;

public class BucketObjectOps03 {

	public static void main(String[] args) {
		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		DateFormat formatter = DateFormat.getDateTimeInstance();
		String bucket = "jcgarcia-sdktest";

		try {
			System.out.println("Attempting to list objects into the bucket '" + bucket + "'...");

			// maxKeys is set to 2 to demonstrate the use of ListObjectsV2Result.getNextContinuationToken()
			ListObjectsV2Request request = new ListObjectsV2Request().withBucketName(bucket).withMaxKeys(2);
			ListObjectsV2Result result;
			List<S3ObjectSummary> items;

			do {
				System.out.println("\nKey\t\t\t\t\t\tLast Modified\t\t\tSize\t\tStorage Class");
				System.out.println("---------------------------------------------------------------------------");
				result = client.listObjectsV2(request);
				items = result.getObjectSummaries();
				items.forEach(i -> System.out.println(
						String.format("%1$-24s", i.getKey()) +
						String.format("%1$-24s", formatter.format(i.getLastModified())) +
						String.format("%1$-12s", i.getSize()) +
						i.getStorageClass()));

				// If there are more than maxKeys keys in the bucket, get a continuation token and list the next objects.
				request.setContinuationToken(result.getNextContinuationToken());
			} while (result.isTruncated());
		} catch (Exception e) {
			System.err.println("Unable to list objects in the bucket:");
			System.err.println(e.getMessage());
		}
	}
}
