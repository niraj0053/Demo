package com.integra.common.infrastrure.service.transactionId.snowflake;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.integra.common.AssertionConcern;
import com.integra.common.infrastrure.service.transactionId.TransactionIdGenerator;

import jakarta.annotation.PostConstruct;

@Service
public class SnowflakeSequenceIdGenerator extends AssertionConcern implements TransactionIdGenerator {

	@Autowired
	private int generatingNodeId;

	private final int maxSequence = (int) Math.pow(2, 12);
	private final int maxNodeVal = (int) Math.pow(2, 10);
	private final long EPOCH_START = Instant.EPOCH.toEpochMilli();

	private volatile long currentSequence = -1L;
	private final Object lock = new Object();
	private volatile long lastTimeStamp = -1L;

	@PostConstruct
	private void checkNodeIdBounds() {
		try {
			if (generatingNodeId < 0 || generatingNodeId > maxNodeVal) {
				throw new IndexOutOfBoundsException("Node id is < 0 or > " + maxNodeVal);
			}
		} catch (Exception e) {
			this.assertStateTrue(false, "Index is out of bound.");
		} finally {
			
        }
	}

	@Override
	public String generateId() {
		checkNodeIdBounds();

		synchronized (lock) {
			long currentTimeStamp = getTimeStamp();

			while (currentTimeStamp == lastTimeStamp && currentSequence == maxSequence - 1) {
				currentTimeStamp = waitNextMillis(currentTimeStamp);
			}

			if (currentTimeStamp == lastTimeStamp) {
				currentSequence = (currentSequence + 1) % maxSequence;

			} else {
				currentSequence = 0;
			}

			lastTimeStamp = currentTimeStamp;

			long id = (currentTimeStamp << (10 + 12)) | (generatingNodeId << 12) | currentSequence;
			return id + "";
		}
	}

	private long getTimeStamp() {
		return Instant.now().toEpochMilli() - EPOCH_START;
	}

	private long waitNextMillis(long currentTimeStamp) {
		while (currentTimeStamp == lastTimeStamp) {
			currentTimeStamp = getTimeStamp();
		}
		return currentTimeStamp;
	}

}
