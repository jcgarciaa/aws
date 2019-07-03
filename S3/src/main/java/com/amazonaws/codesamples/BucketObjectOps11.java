package com.amazonaws.codesamples;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.*;
import com.amazonaws.util.IOUtils;

import java.io.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class BucketObjectOps11 {
	private static final String bucket = "jcgarcia-sdktest";
	private static final String source = "credentials.csv";
	private static final String query = "select s._1 from S3Object s";
	private static final String output = "./S3/src/main/resources/results.txt";

	public static void main(String[] args) throws Exception {
		System.out.println("Attempting to query data from an object and write it to a file...");

		AmazonS3 client = AmazonS3ClientBuilder.standard().withRegion(Regions.US_EAST_2).build();
		SelectObjectContentRequest request = generateBaseCSVRequest();
		AtomicBoolean isResultComplete = new AtomicBoolean(false);

		try (OutputStream fileOutputStream = new FileOutputStream(new File(output)); SelectObjectContentResult result = client.selectObjectContent(request)) {
			InputStream resultInputStream = result.getPayload().getRecordsInputStream(new SelectObjectContentEventVisitor() {
				@Override
				public void visit(SelectObjectContentEvent.StatsEvent event) {
					System.out.println("Received Stats, Bytes scanned: " + event.getDetails().getBytesScanned() + " | Bytes processed: " + event.getDetails().getBytesProcessed());
				}

				@Override
				public void visit(SelectObjectContentEvent.EndEvent event) {
					isResultComplete.set(true);
					System.out.println("Received End event. Result is complete.");
				}
			});
			IOUtils.copy(resultInputStream, fileOutputStream);
		}

		// The End Event indicates all matching records have been transmitted.
		// If the End Event is not received, the results may be incomplete.
		if (!isResultComplete.get()) {
			throw new Exception("S3 Select request was incomplete as End Event was not received.");
		}

		System.out.println("Success.");
	}

	private static SelectObjectContentRequest generateBaseCSVRequest() {
		SelectObjectContentRequest request = new SelectObjectContentRequest();
		request.setBucketName(bucket);
		request.setKey(source);
		request.setExpression(query);
		request.setExpressionType(ExpressionType.SQL);

		InputSerialization input = new InputSerialization();
		input.setCsv(new CSVInput());
		input.setCompressionType(CompressionType.NONE);
		request.setInputSerialization(input);

		OutputSerialization output = new OutputSerialization();
		output.setCsv(new CSVOutput());
		request.setOutputSerialization(output);

		return request;
	}
}
