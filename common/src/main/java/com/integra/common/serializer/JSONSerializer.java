package com.integra.common.serializer;

/**
 * Serializer
 */
public interface JSONSerializer {

	public String serialize(Object anObjectToSerialized);

	public <T> T deserialize(String aSerializedObject, Class<T> aTargetClass);

}
