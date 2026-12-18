package com.integra.common.serializer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.time.LocalDateTime;

/**
 * GSONSerializer
 */
public class GSONSerializer implements JSONSerializer {

	private Gson aGson;

	public GSONSerializer() {
		super();

		GsonBuilder builder = new GsonBuilder();
		builder.setPrettyPrinting();
		// Register the LocalDateTimeAdapter to handle LocalDateTime serialization/deserialization
		builder.registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter());
		this.aGson = builder.create();
	}

	@Override
	public String serialize(Object anObjectToSerialized) {
		return aGson.toJson(anObjectToSerialized);
	}

	@Override
	public <T> T deserialize(String aSerializedObject, Class<T> aTargetClass) {
		return aGson.fromJson(aSerializedObject, aTargetClass);
	}

}
