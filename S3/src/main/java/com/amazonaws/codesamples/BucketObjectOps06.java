package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;

import java.io.*;

public class BucketObjectOps06 {

	public static void main(String[] args) throws IOException {
		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		String bucket = "jcgarcia-sdktest";
		GetObjectRequest request;
		S3Object fullObject = null;

		try {
			System.out.println("Attempting to get an object and printing its contents...");
			request = new GetObjectRequest(bucket, "aStringObject.txt");
			fullObject = client.getObject(request);
			System.out.println("Content type: " + fullObject.getObjectMetadata().getContentType());
			System.out.print("Content: ");
			displayTextInputStream(fullObject.getObjectContent());
			System.out.println("Done.");

			System.out.println("Attempting to get an object and saving it to a file...");
			request = new GetObjectRequest(bucket, "aFileObject.jpg");
			ObjectMetadata metadata = client.getObject(request, new File("./S3/src/main/resources/prokarma-copy.jpg"));
			System.out.println("Bytes transferred: " + metadata.getContentLength());
			System.out.println("Done.");
		} catch (Exception e) {
			System.err.println("Unable to download object:");
			System.err.println(e.getMessage());
		} finally {
			// To ensure that the network connection doesn't remain open, close any open input streams.
			if (fullObject != null) {
				fullObject.close();
			}
		}
	}

	private static void displayTextInputStream(InputStream input) throws IOException {
		BufferedReader reader = new BufferedReader(new InputStreamReader(input));
		String line;
		while ((line = reader.readLine()) != null) {
			System.out.println(line);
		}
	}
}