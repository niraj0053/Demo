package com.integra.common.infrastrure.service.transactionId.snowflake;

import java.net.NetworkInterface;
import java.util.Enumeration;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import com.integra.common.infrastrure.service.transactionId.snowflake.exception.NodeIdGeneratorException;

@Component
public class NodeIdGenerator {

	@Bean
	@Cacheable(value = "nodeId")
	public Integer generateingNodeId() {
		int maxNodeValue = (int) Math.pow(2, 10);
		int nodeId;

		try {
			StringBuilder sb = new StringBuilder();
			Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
			while (networkInterfaces.hasMoreElements()) {
				NetworkInterface networkInterface = networkInterfaces.nextElement();
				byte[] mac = networkInterface.getHardwareAddress();
				if (mac != null) {
					for (int i = 0; i < mac.length; i++) {
						sb.append(String.format("%02X", mac[i]));
					}
				}
			}
			int hashCode = Math.abs(sb.toString().hashCode());
			nodeId = hashCode % (maxNodeValue + 1);
		} catch (Exception e) {
			throw new NodeIdGeneratorException(e.getMessage());
		}
		return nodeId;
	}
}
