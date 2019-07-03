package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.*;

import java.util.ArrayList;
import java.util.List;

public class BucketObjectOps05 {

	public static void main(String[] args) {
		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		String bucket = "jcgarcia-sdktest";
		String source = "aFileObject.jpg";
		String destination = "aBigFileObjectCopy.jpg";

		try {
			System.out.println("Attempting to copy an object within the bucket '" + bucket + "' using Multipart Upload...");
			// Initiate the multipart upload.
			InitiateMultipartUploadRequest initRequest = new InitiateMultipartUploadRequest(bucket, destination);
			InitiateMultipartUploadResult initResult = client.initiateMultipartUpload(initRequest);

			// Get the object size to track the end of the copy operation.
			GetObjectMetadataRequest metaRequest = new GetObjectMetadataRequest(bucket, source);
			ObjectMetadata metadata = client.getObjectMetadata(metaRequest);
			long objectSize = metadata.getContentLength();

			// Copy the object using 5 MB parts.
			long partSize = 5 * 1024 * 1024;
			long bytePosition = 0;
			int partNum = 1;
			long lastByte;
			List<CopyPartResult> copyResponses = new ArrayList<>();

			while (bytePosition < objectSize) {
				// The last part might be smaller than partSize, so check to make sure that lastByte isn't beyond the end of the object.
				lastByte = Math.min(bytePosition + partSize - 1, objectSize - 1);

				CopyPartRequest copyRequest = new CopyPartRequest()
						.withSourceBucketName(bucket)
						.withSourceKey(source)
						.withDestinationBucketName(bucket)
						.withDestinationKey(destination)
						.withUploadId(initResult.getUploadId())
						.withFirstByte(bytePosition)
						.withLastByte(lastByte)
						.withPartNumber(partNum++);

				copyResponses.add(client.copyPart(copyRequest));
				bytePosition += partSize;
			}

			CompleteMultipartUploadRequest request = new CompleteMultipartUploadRequest(bucket, destination, initResult.getUploadId(), getEtags(copyResponses));
			client.completeMultipartUpload(request);
			System.out.println("Multipart copy complete.");
		} catch (Exception e) {
			System.err.println("Unable to copy objects within the bucket:");
			System.err.println(e.getMessage());
		}
	}

	private static List<PartETag> getEtags(List<CopyPartResult> responses) {
		List<PartETag> etags = new ArrayList<>();

		for (CopyPartResult response: responses) {
			etags.add(new PartETag(response.getPartNumber(), response.getETag()));
		}
		return etags;
	}
}
