package com.integra.common.infrastrure.requestValidator.config;

import java.io.IOException;
import java.util.Properties;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.stereotype.Component;

@Component
public class LexicalPropertiesLoader {

	public Properties loadProperties(String propertiesFilePath) throws IOException {
		Resource resource = new ClassPathResource(propertiesFilePath);
		return PropertiesLoaderUtils.loadProperties(resource);
	}
}

