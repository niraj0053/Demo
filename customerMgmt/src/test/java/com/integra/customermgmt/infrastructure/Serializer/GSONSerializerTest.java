package com.integra.customermgmt.infrastructure.Serializer;

import com.integra.common.serializer.GSONSerializer;
import com.integra.common.serializer.JSONSerializer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * GSONSerializer
 */
public class GSONSerializerTest {

    class Person {

        private String name;
        private Number age;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Number getAge() {
            return age;
        }

        public void setAge(Number age) {
            this.age = age;
        }
    }

    private static JSONSerializer aJsonSerializer;
    private Person aPerson;

    @BeforeAll
    public static void init() {
        aJsonSerializer = new GSONSerializer();
    }

    @BeforeEach
    public void generateTestInput() {
        aPerson = new Person();
        aPerson.setName("Ashutosh");
        aPerson.setAge(31);
    }

    @Test
    public void serializeTest() {
        String serializedObject = aJsonSerializer.serialize(aPerson);
    }

    @Test
    public void deserializeTest() {
        String aSerializedObject = aJsonSerializer.serialize(aPerson);
        Person aPerson = aJsonSerializer.deserialize(
            aSerializedObject,
            Person.class
        );
    }
}
